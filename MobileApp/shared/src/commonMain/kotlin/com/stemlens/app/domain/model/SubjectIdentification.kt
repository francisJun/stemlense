package com.stemlens.app.domain.model

/**
 * Result of Stage 1 AI vision identification.
 * Captures confidence and ambiguity explicitly so the app never guesses silently.
 */
data class SubjectIdentification(
    val isStemSubject: Boolean = false,
    val confidence: Float = 0f,
    val subjectName: String = "",
    val category: StemCategory = StemCategory.GENERAL_SCIENCE,
    val shortDescription: String = "",
    val uncertaintyNote: String? = null,
    val alternativeCandidates: List<String> = emptyList(),
) {
    val isReliable: Boolean
        get() = isStemSubject && subjectName.isNotBlank() && confidence >= MIN_CONFIDENCE

    val isLowConfidence: Boolean
        get() = isStemSubject && subjectName.isNotBlank() && confidence in LOW_CONFIDENCE_FLOOR..<MIN_CONFIDENCE

    companion object {
        const val MIN_CONFIDENCE = 0.6f
        const val LOW_CONFIDENCE_FLOOR = 0.3f
    }
}
