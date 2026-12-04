package com.stemlens.app.data.source.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.stemlens.app.data.source.local.entity.QuizAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM stem_quiz_attempts WHERE session_id = :sessionId ORDER BY completed_at_millis DESC")
    fun observeForSession(sessionId: String): Flow<List<QuizAttemptEntity>>

    @Upsert
    suspend fun upsert(entity: QuizAttemptEntity)

    @Query("DELETE FROM stem_quiz_attempts WHERE session_id = :sessionId")
    suspend fun deleteForSession(sessionId: String)

    @Query("DELETE FROM stem_quiz_attempts")
    suspend fun deleteAll()
}
