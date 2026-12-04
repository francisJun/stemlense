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

data class CombinedScanAnalysis(
    val identification: SubjectIdentification,
    val persona: StemPersona? = null,
    val educationalContent: EducationalContent? = null,
)

/**
 * Provider-agnostic AI interface for STEMLens.
 *
 * Implemented via Firebase AI Logic (Gemini) on Android and iOS so the model or backend can be
 * swapped without rewriting repositories or UI.
 */
interface StemAiService {
    /**
     * Fast single-pass multimodal call: identifies the STEM subject AND (when confident) returns
     * its structured educational profile + first-person persona in one round-trip.
     */
    suspend fun analyzeImageAndBuildProfile(
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg",
        learnerLevel: LearnerLevel,
        optionalUserHint: String? = null,
        forceIncludeProfile: Boolean = false,
    ): Result<CombinedScanAnalysis>

    /** Stage 1: Identify the primary STEM subject from a captured image. */
    suspend fun identifySubject(
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg",
        optionalUserHint: String? = null,
    ): Result<SubjectIdentification>

    /** Stage 2: Generate verified educational knowledge and a grounded first-person persona. */
    suspend fun generateEducationalProfile(
        identification: SubjectIdentification,
        learnerLevel: LearnerLevel,
    ): Result<Pair<StemPersona, EducationalContent>>

    /** Stage 3: Context-aware reply in either First-Person Character mode or General AI Tutor mode. */
    suspend fun sendChatMessage(
        session: StemSession,
        history: List<ChatMessage>,
        userMessage: String,
        mode: InteractionMode,
        depth: ExplanationDepth,
    ): Result<String>

    /** Generate conceptual multiple-choice learning-check questions for the explored subject. */
    suspend fun generateQuiz(
        session: StemSession,
        questionCount: Int = 4,
    ): Result<List<QuizQuestion>>

    /**
     * Synthesize natural expressive speech audio bytes (WAV/PCM) using Gemini Flash-Lite TTS
     * with the character's assigned voice, regional accent, and speaking style.
     */
    suspend fun synthesizeSpeech(
        text: String,
        voiceSpec: VoiceSynthesisSpec = VoiceSynthesisSpec(),
    ): Result<ByteArray>
}
