package com.stemlens.app.data.source.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.stemlens.app.domain.model.QuizAttempt
import kotlinx.serialization.json.Json

@Entity(
    tableName = "stem_quiz_attempts",
    indices = [Index(value = ["session_id"])],
)
data class QuizAttemptEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "session_id")
    val sessionId: String,
    @ColumnInfo(name = "score")
    val score: Int,
    @ColumnInfo(name = "total_questions")
    val totalQuestions: Int,
    @ColumnInfo(name = "concepts_to_revisit_json")
    val conceptsToRevisitJson: String,
    @ColumnInfo(name = "completed_at_millis")
    val completedAtMillis: Long,
)

private val quizJson = Json { ignoreUnknownKeys = true }

fun QuizAttemptEntity.toModel(): QuizAttempt = QuizAttempt(
    id = id,
    sessionId = sessionId,
    score = score,
    totalQuestions = totalQuestions,
    conceptsToRevisit = runCatching {
        quizJson.decodeFromString<List<String>>(conceptsToRevisitJson)
    }.getOrDefault(emptyList()),
    completedAtMillis = completedAtMillis,
)

fun QuizAttempt.toEntity(): QuizAttemptEntity = QuizAttemptEntity(
    id = id,
    sessionId = sessionId,
    score = score,
    totalQuestions = totalQuestions,
    conceptsToRevisitJson = quizJson.encodeToString(conceptsToRevisit),
    completedAtMillis = completedAtMillis,
)
