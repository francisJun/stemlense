package com.stemlens.app.domain.model

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val conceptTag: String,
)

data class QuizAttempt(
    val id: String,
    val sessionId: String,
    val score: Int,
    val totalQuestions: Int,
    val conceptsToRevisit: List<String>,
    val completedAtMillis: Long,
)
