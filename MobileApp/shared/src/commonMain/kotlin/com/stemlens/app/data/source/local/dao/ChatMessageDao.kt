package com.stemlens.app.data.source.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.stemlens.app.data.source.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM stem_chat_messages WHERE session_id = :sessionId ORDER BY timestamp_millis ASC")
    fun observeForSession(sessionId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM stem_chat_messages WHERE session_id = :sessionId ORDER BY timestamp_millis ASC")
    suspend fun getForSession(sessionId: String): List<ChatMessageEntity>

    @Upsert
    suspend fun upsert(entity: ChatMessageEntity)

    @Query("DELETE FROM stem_chat_messages WHERE session_id = :sessionId")
    suspend fun deleteForSession(sessionId: String)

    @Query("DELETE FROM stem_chat_messages")
    suspend fun deleteAll()
}
