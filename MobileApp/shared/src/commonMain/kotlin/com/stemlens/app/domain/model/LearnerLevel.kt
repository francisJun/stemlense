package com.stemlens.app.domain.model

enum class LearnerLevel(
    val displayName: String,
    val description: String,
    val promptGuidance: String,
) {
    ELEMENTARY(
        displayName = "Elementary (Ages 7–10)",
        description = "Simple, playful everyday language and concrete examples",
        promptGuidance = "Use simple words, short sentences, and relatable everyday analogies suitable for ages 7 to 10.",
    ),
    MIDDLE_SCHOOL(
        displayName = "Middle School (Ages 11–14)",
        description = "Clear explanations with foundational scientific terms",
        promptGuidance = "Explain clearly with foundational scientific vocabulary and real-world examples suitable for ages 11 to 14.",
    ),
    HIGH_SCHOOL(
        displayName = "High School (Ages 15–18)",
        description = "Accurate scientific mechanisms, processes, and formulas",
        promptGuidance = "Use accurate high-school level STEM terminology, underlying mechanisms, and quantitative intuition where helpful.",
    ),
    UNIVERSITY(
        displayName = "University / Advanced",
        description = "Rigorous technical depth and precise scientific terminology",
        promptGuidance = "Provide rigorous, precise STEM explanations with technical terminology and mechanistic detail.",
    ),
    ;

    companion object {
        fun fromName(name: String?): LearnerLevel = entries.firstOrNull { it.name == name } ?: MIDDLE_SCHOOL
    }
}
