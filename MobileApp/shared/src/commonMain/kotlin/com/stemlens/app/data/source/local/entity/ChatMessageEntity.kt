package com.stemlens.app.data.source.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.ChatSender
import com.stemlens.app.domain.model.ExplanationDepth

@Entity(
    tableName = "stem_chat_messages",
    indices = [Index(value = ["session_id"])],
)
data class ChatMessageEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "session_id")
    val sessionId: String,
    @ColumnInfo(name = "sender")
    val sender: String,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "spoken_script")
    val spokenScript: String? = null,
    @ColumnInfo(name = "depth")
    val depth: String,
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long,
)

fun ChatMessageEntity.toModel(): ChatMessage = ChatMessage(
    id = id,
    sessionId = sessionId,
    sender = ChatSender.entries.firstOrNull { it.name == sender } ?: ChatSender.CHARACTER,
    text = text,
    spokenScript = spokenScript,
    depth = ExplanationDepth.entries.firstOrNull { it.name == depth } ?: ExplanationDepth.STANDARD,
    timestampMillis = timestampMillis,
)

fun ChatMessage.toEntity(): ChatMessageEntity = ChatMessageEntity(
    id = id,
    sessionId = sessionId,
    sender = sender.name,
    text = text,
    spokenScript = spokenScript,
    depth = depth.name,
    timestampMillis = timestampMillis,
)
