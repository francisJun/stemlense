package com.stemlens.app.domain.model

/**
 * First-person persona layered on top of verified educational content, including a persistent
 * voice identity and regional accent that stay locked throughout the conversation.
 */
data class StemPersona(
    val characterName: String = "",
    val greeting: String = "",
    val speakingStyle: String = "",
    val personalityTraits: List<String> = emptyList(),
    val voiceName: String = GeminiPrebuiltVoice.PUCK.voiceName,
    val accentCode: String = VoiceAccent.GHANAIAN_ENGLISH.code,
    val voicePitch: Float = 1.0f,
    val voiceCadence: Float = 1.0f,
) {
    val accent: VoiceAccent
        get() = VoiceAccent.fromCode(accentCode)
}

/**
 * A real, verifiable structural component of a STEM subject (e.g., Left Ventricle, Objective Lens).
 * Empty when a subject does not have distinct verifiable sub-components.
 */
data class StemComponent(
    val name: String,
    val role: String,
    val explanation: String,
    val funFact: String? = null,
)

/**
 * Structured educational knowledge separated from character personality so facts remain reliable.
 */
data class EducationalContent(
    val overview: String = "",
    val purposeAndImportance: String = "",
    val howItWorks: String = "",
    val components: List<StemComponent> = emptyList(),
    val scientificFacts: List<String> = emptyList(),
    val analogies: List<String> = emptyList(),
    val keyConcepts: List<String> = emptyList(),
    val suggestedQuestions: List<String> = emptyList(),
)

/**
 * A complete explored STEMLens learning session, persisted offline in Room 3.
 */
data class StemSession(
    val id: String,
    val subjectName: String,
    val category: StemCategory,
    val confidence: Float,
    val uncertaintyNote: String? = null,
    val originalImagePath: String,
    val cutoutImagePath: String? = null,
    val hasSegmentationCutout: Boolean = false,
    val persona: StemPersona,
    val educationalContent: EducationalContent,
    val learnerLevel: LearnerLevel = LearnerLevel.MIDDLE_SCHOOL,
    val createdAtMillis: Long = 0L,
    val lastAccessedAtMillis: Long = 0L,
    val bestQuizScore: Int? = null,
    val bestQuizTotal: Int? = null,
)
