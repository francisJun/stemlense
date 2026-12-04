package com.stemlens.app.data.source.ai

import com.stemlens.app.data.source.speech.VoiceSynthesisSpec
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.EducationalContent
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.SubjectIdentification
import com.stemlens.app.root.AppConfiguration
import com.stemlens.app.util.IosStemAiBridge
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * iOS implementation of [StemAiService] delegating to Firebase AI Logic via [IosStemAiBridge].
 * Shares 100% of prompt building and JSON parsing with Android in `commonMain`.
 */
class IosStemAiService(
    private val bridge: IosStemAiBridge,
) : StemAiService {

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun analyzeImageAndBuildProfile(
        imageBytes: ByteArray,
        mimeType: String,
        learnerLevel: LearnerLevel,
        optionalUserHint: String?,
        forceIncludeProfile: Boolean,
    ): Result<CombinedScanAnalysis> = callBridge(
        modelName = AppConfiguration.GEMINI_VISION_MODEL,
        prompt = StemPromptBuilder.buildCombinedAnalysisPrompt(
            learnerLevel = learnerLevel,
            optionalUserHint = optionalUserHint,
            forceIncludeProfile = forceIncludeProfile,
        ),
        systemInstruction = null,
        responseMimeType = "application/json",
        imageBase64 = Base64.encode(imageBytes),
    ).mapCatching { raw ->
        StemAiResponseParser.parseCombinedAnalysis(raw).getOrThrow()
    }

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun identifySubject(
        imageBytes: ByteArray,
        mimeType: String,
        optionalUserHint: String?,
    ): Result<SubjectIdentification> = callBridge(
        modelName = AppConfiguration.GEMINI_VISION_MODEL,
        prompt = StemPromptBuilder.buildIdentificationPrompt(optionalUserHint),
        systemInstruction = null,
        responseMimeType = "application/json",
        imageBase64 = Base64.encode(imageBytes),
    ).mapCatching { raw ->
        StemAiResponseParser.parseIdentification(raw).getOrThrow()
    }

    override suspend fun generateEducationalProfile(
        identification: SubjectIdentification,
        learnerLevel: LearnerLevel,
    ): Result<Pair<StemPersona, EducationalContent>> = callBridge(
        modelName = AppConfiguration.GEMINI_CHAT_MODEL,
        prompt = StemPromptBuilder.buildEducationalProfilePrompt(identification, learnerLevel),
        systemInstruction = null,
        responseMimeType = "application/json",
        imageBase64 = null,
    ).mapCatching { raw ->
        StemAiResponseParser.parseEducationalProfile(raw, identification.subjectName).getOrThrow()
    }

    override suspend fun sendChatMessage(
        session: StemSession,
        history: List<ChatMessage>,
        userMessage: String,
        mode: InteractionMode,
        depth: ExplanationDepth,
    ): Result<String> = callBridge(
        modelName = AppConfiguration.GEMINI_CHAT_MODEL,
        prompt = StemPromptBuilder.buildChatPrompt(history, userMessage),
        systemInstruction = StemPromptBuilder.buildChatSystemInstruction(session, mode, depth),
        responseMimeType = null,
        imageBase64 = null,
    )

    override suspend fun generateQuiz(
        session: StemSession,
        questionCount: Int,
    ): Result<List<QuizQuestion>> = callBridge(
        modelName = AppConfiguration.GEMINI_CHAT_MODEL,
        prompt = StemPromptBuilder.buildQuizPrompt(session, questionCount),
        systemInstruction = null,
        responseMimeType = "application/json",
        imageBase64 = null,
    ).mapCatching { raw ->
        StemAiResponseParser.parseQuiz(raw).getOrThrow()
    }

    override suspend fun synthesizeSpeech(
        text: String,
        voiceSpec: VoiceSynthesisSpec,
    ): Result<ByteArray> = Result.failure(UnsupportedOperationException("Using native AVSpeechSynthesizer on iOS"))

    private suspend fun callBridge(
        modelName: String,
        prompt: String,
        systemInstruction: String?,
        responseMimeType: String?,
        imageBase64: String?,
    ): Result<String> = suspendCancellableCoroutine { continuation ->
        bridge.generateContent(
            modelName = modelName,
            prompt = prompt,
            systemInstruction = systemInstruction,
            responseMimeType = responseMimeType,
            imageBase64 = imageBase64,
        ) { responseText, errorMessage ->
            if (!continuation.isActive) return@generateContent
            when {
                !responseText.isNullOrBlank() -> continuation.resume(Result.success(responseText))

                else -> continuation.resume(
                    Result.failure(Exception(errorMessage ?: "Firebase AI Logic returned an empty response.")),
                )
            }
        }
    }
}
