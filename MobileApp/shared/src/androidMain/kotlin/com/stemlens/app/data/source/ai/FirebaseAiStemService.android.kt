package com.stemlens.app.data.source.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.stemlens.app.data.source.speech.VoiceSynthesisSpec
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.EducationalContent
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.ExpressiveSpeechSanitizer
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.SubjectIdentification
import com.stemlens.app.root.AppConfiguration
import com.stemlens.app.util.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Android implementation of [StemAiService] backed by Firebase AI Logic (Gemini).
 * Uses structured JSON output for vision identification, educational extraction, and quizzes,
 * and system-grounded prompts for conversational STEM learning.
 */
class FirebaseAiStemService : StemAiService {

    private val aiClient by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
    }

    override suspend fun analyzeImageAndBuildProfile(
        imageBytes: ByteArray,
        mimeType: String,
        learnerLevel: LearnerLevel,
        optionalUserHint: String?,
        forceIncludeProfile: Boolean,
    ): Result<CombinedScanAnalysis> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeOptimizedBitmap(imageBytes, maxDimension = 512)
                ?: error("Unable to decode captured image for AI analysis.")

            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_VISION_MODEL,
                generationConfig = generationConfig {
                    temperature = 0.25f
                    maxOutputTokens = 1000
                    responseMimeType = "application/json"
                },
            )

            val prompt = content {
                image(bitmap)
                text(
                    StemPromptBuilder.buildCombinedAnalysisPrompt(
                        learnerLevel = learnerLevel,
                        optionalUserHint = optionalUserHint,
                        forceIncludeProfile = forceIncludeProfile,
                    ),
                )
            }

            val rawText = model.generateContent(prompt).text
                ?: error("Gemini returned an empty analysis response.")

            StemAiResponseParser.parseCombinedAnalysis(rawText).getOrThrow()
        }.onFailure { error ->
            AppLogger.e("Firebase AI Logic analyzeImageAndBuildProfile failed: ${error.message}", error)
        }
    }

    override suspend fun identifySubject(
        imageBytes: ByteArray,
        mimeType: String,
        optionalUserHint: String?,
    ): Result<SubjectIdentification> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeOptimizedBitmap(imageBytes, maxDimension = 512)
                ?: error("Unable to decode captured image for AI analysis.")

            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_VISION_MODEL,
                generationConfig = generationConfig {
                    temperature = 0.2f
                    responseMimeType = "application/json"
                },
            )

            val prompt = content {
                image(bitmap)
                text(StemPromptBuilder.buildIdentificationPrompt(optionalUserHint))
            }

            val rawText = model.generateContent(prompt).text
                ?: error("Gemini returned an empty identification response.")

            StemAiResponseParser.parseIdentification(rawText).getOrThrow()
        }.onFailure { error ->
            AppLogger.e("Firebase AI Logic identifySubject failed: ${error.message}", error)
        }
    }

    override suspend fun generateEducationalProfile(
        identification: SubjectIdentification,
        learnerLevel: LearnerLevel,
    ): Result<Pair<StemPersona, EducationalContent>> = withContext(Dispatchers.IO) {
        runCatching {
            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_CHAT_MODEL,
                generationConfig = generationConfig {
                    temperature = 0.35f
                    responseMimeType = "application/json"
                },
            )

            val rawText = model.generateContent(
                StemPromptBuilder.buildEducationalProfilePrompt(identification, learnerLevel),
            ).text ?: error("Gemini returned an empty educational profile.")

            StemAiResponseParser.parseEducationalProfile(
                raw = rawText,
                fallbackSubjectName = identification.subjectName,
            ).getOrThrow()
        }.onFailure { error ->
            AppLogger.e("Firebase AI Logic generateEducationalProfile failed: ${error.message}", error)
        }
    }

    override suspend fun sendChatMessage(
        session: StemSession,
        history: List<ChatMessage>,
        userMessage: String,
        mode: InteractionMode,
        depth: ExplanationDepth,
    ): Result<String> = withContext(Dispatchers.IO) {
        val systemInstruction = content {
            text(StemPromptBuilder.buildChatSystemInstruction(session, mode, depth))
        }
        val prompt = StemPromptBuilder.buildChatPrompt(history, userMessage)
        val temp = if (mode == InteractionMode.CHARACTER) 0.45f else 0.3f
        val maxTokens = when (depth) {
            ExplanationDepth.SIMPLE -> 180
            ExplanationDepth.STANDARD -> 280
            ExplanationDepth.ADVANCED -> 450
        }

        runCatching {
            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_CHAT_MODEL,
                generationConfig = generationConfig {
                    temperature = temp
                    maxOutputTokens = maxTokens
                },
                systemInstruction = systemInstruction,
            )
            model.generateContent(prompt).text?.trim() ?: error("Gemini returned an empty reply.")
        }.recoverCatching { error ->
            val msg = error.message.orEmpty()
            if (msg.contains("quota", ignoreCase = true) || msg.contains("429") || msg.contains("RESOURCE_EXHAUSTED", ignoreCase = true)) {
                throw Exception("AI rate limit reached. Please wait a moment, or explore the offline Learn and Quiz tabs.")
            }
            if (msg.contains("overload", ignoreCase = true) || msg.contains("503")) {
                delay(700L)
                val retryModel = aiClient.generativeModel(
                    modelName = AppConfiguration.GEMINI_CHAT_MODEL,
                    generationConfig = generationConfig {
                        temperature = temp
                        maxOutputTokens = maxTokens
                    },
                    systemInstruction = systemInstruction,
                )
                return@recoverCatching retryModel.generateContent(prompt).text?.trim()
                    ?: error("Gemini returned an empty reply.")
            }
            throw error
        }.onFailure { error ->
            AppLogger.e("Firebase AI Logic sendChatMessage failed: ${error.message}", error)
        }
    }

    override suspend fun generateQuiz(
        session: StemSession,
        questionCount: Int,
    ): Result<List<QuizQuestion>> = withContext(Dispatchers.IO) {
        runCatching {
            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_CHAT_MODEL,
                generationConfig = generationConfig {
                    temperature = 0.3f
                    maxOutputTokens = 900
                    responseMimeType = "application/json"
                },
            )

            val rawText = model.generateContent(
                StemPromptBuilder.buildQuizPrompt(session, questionCount),
            ).text ?: error("Gemini returned an empty quiz response.")

            StemAiResponseParser.parseQuiz(rawText).getOrThrow()
        }.onFailure { error ->
            AppLogger.e("Firebase AI Logic generateQuiz failed: ${error.message}", error)
        }
    }

    @OptIn(PublicPreviewAPI::class)
    override suspend fun synthesizeSpeech(
        text: String,
        voiceSpec: VoiceSynthesisSpec,
    ): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTranscript = ExpressiveSpeechSanitizer.stripDeliveryTags(text)
            if (cleanTranscript.isBlank()) error("Empty transcript after sanitization.")

            val emotionDirection = ExpressiveSpeechSanitizer.inferEmotionalDirection(
                rawText = text,
                speakingStyle = voiceSpec.speakingStyle,
                traits = voiceSpec.personalityTraits,
            )
            val directorInstruction = content {
                text(
                    "Voice performance direction (do NOT speak these instructions aloud): " +
                        "Speak with a ${voiceSpec.accent.ttsDirection}. " +
                        "Emotional delivery: $emotionDirection. " +
                        "Use natural human pacing, subtle pauses, and expressive pitch variation so you sound like a lively living character, never a flat narrator. " +
                        "Speak ONLY the user's transcript verbatim.",
                )
            }
            val model = aiClient.generativeModel(
                modelName = AppConfiguration.GEMINI_TTS_MODEL,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(
                        voice = Voice(voiceSpec.voiceName),
                        languageCode = voiceSpec.accent.code,
                    )
                },
                systemInstruction = directorInstruction,
            )
            val response = model.generateContent(cleanTranscript)
            val audioPart = response.candidates.firstOrNull()?.content?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull { it.mimeType.startsWith("audio/") }
                ?: error("Gemini TTS did not return an audio part.")
            audioPart.inlineData
        }.onFailure { error ->
            AppLogger.d("Gemini Flash-Lite TTS unavailable (${error.message}); falling back to character-matched native TTS.")
        }
    }

    private fun decodeOptimizedBitmap(bytes: ByteArray, maxDimension: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        ) ?: return null

        val maxSide = maxOf(decoded.width, decoded.height)
        if (maxSide <= maxDimension) return decoded
        val scale = maxDimension.toFloat() / maxSide.toFloat()
        return Bitmap.createBitmap(
            decoded,
            0,
            0,
            decoded.width,
            decoded.height,
            Matrix().apply { postScale(scale, scale) },
            true,
        )
    }
}
