package com.stemlens.app.data.source.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.stemlens.app.data.source.local.entity.StemSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StemSessionDao {
    @Query("SELECT * FROM stem_sessions ORDER BY last_accessed_at_millis DESC")
    fun observeAll(): Flow<List<StemSessionEntity>>

    @Query("SELECT * FROM stem_sessions WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<StemSessionEntity?>

    @Query("SELECT * FROM stem_sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): StemSessionEntity?

    @Upsert
    suspend fun upsert(entity: StemSessionEntity)

    @Query("UPDATE stem_sessions SET last_accessed_at_millis = :timestampMillis WHERE id = :id")
    suspend fun updateLastAccessed(id: String, timestampMillis: Long)

    @Query("UPDATE stem_sessions SET best_quiz_score = :score, best_quiz_total = :total WHERE id = :id")
    suspend fun updateBestQuizScore(id: String, score: Int, total: Int)

    @Query("DELETE FROM stem_sessions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM stem_sessions")
    suspend fun deleteAll()
}
