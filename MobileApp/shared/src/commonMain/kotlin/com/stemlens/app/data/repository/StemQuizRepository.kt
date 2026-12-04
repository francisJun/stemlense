@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package com.stemlens.app.data.repository

import com.stemlens.app.data.BackgroundExecutor
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.data.source.local.PreScannedStemCatalog
import com.stemlens.app.data.source.local.dao.QuizAttemptDao
import com.stemlens.app.data.source.local.dao.StemSessionDao
import com.stemlens.app.data.source.local.entity.toEntity
import com.stemlens.app.data.source.local.entity.toModel
import com.stemlens.app.domain.model.QuizAttempt
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Generates conceptual STEM quizzes via [StemAiService] and records learner scores and
 * concepts to revisit in Room 3.
 */
class StemQuizRepository(
    private val stemAiService: StemAiService,
    private val quizAttemptDao: QuizAttemptDao,
    private val stemSessionDao: StemSessionDao,
    private val backgroundExecutor: BackgroundExecutor = BackgroundExecutor.IO,
) {
    fun observeAttempts(sessionId: String): Flow<List<QuizAttempt>> = quizAttemptDao.observeForSession(sessionId).map { list -> list.map { it.toModel() } }

    /**
     * Serves built-in verified quiz questions locally (0 API calls) for pre-scanned subjects unless
     * [forceFreshAiQuiz] is requested. Always falls back to built-in questions if AI is rate-limited
     * or offline.
     */
    suspend fun generateQuiz(
        session: StemSession,
        questionCount: Int = 4,
        forceFreshAiQuiz: Boolean = false,
    ): Result<List<QuizQuestion>> = backgroundExecutor.execute {
        val bundledQuiz = PreScannedStemCatalog.getOfflineQuiz(session.id)
        if (!forceFreshAiQuiz && bundledQuiz != null) {
            return@execute Result.success(bundledQuiz)
        }
        val aiResult = stemAiService.generateQuiz(session = session, questionCount = questionCount)
        if (aiResult.isSuccess) {
            aiResult
        } else if (bundledQuiz != null) {
            Result.success(bundledQuiz)
        } else {
            aiResult
        }
    }

    suspend fun recordAttempt(
        sessionId: String,
        score: Int,
        totalQuestions: Int,
        conceptsToRevisit: List<String>,
    ): Result<QuizAttempt> = backgroundExecutor.execute {
        val attempt = QuizAttempt(
            id = Uuid.random().toString(),
            sessionId = sessionId,
            score = score,
            totalQuestions = totalQuestions,
            conceptsToRevisit = conceptsToRevisit.distinct(),
            completedAtMillis = Clock.System.now().toEpochMilliseconds(),
        )
        quizAttemptDao.upsert(attempt.toEntity())

        val existing = stemSessionDao.getById(sessionId)
        val previousBest = existing?.bestQuizScore ?: -1
        if (score >= previousBest) {
            stemSessionDao.updateBestQuizScore(sessionId, score, totalQuestions)
        }
        Result.success(attempt)
    }
}
