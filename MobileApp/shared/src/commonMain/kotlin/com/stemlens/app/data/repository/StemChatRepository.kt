@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package com.stemlens.app.data.repository

import com.stemlens.app.data.BackgroundExecutor
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.data.source.local.dao.ChatMessageDao
import com.stemlens.app.data.source.local.entity.toEntity
import com.stemlens.app.data.source.local.entity.toModel
import com.stemlens.app.domain.model.ChatMessage
import com.stemlens.app.domain.model.ChatSender
import com.stemlens.app.domain.model.ExplanationDepth
import com.stemlens.app.domain.model.ExpressiveSpeechSanitizer
import com.stemlens.app.domain.model.InteractionMode
import com.stemlens.app.domain.model.StemSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Manages per-session STEM conversations persisted in Room 3.
 * Supports switching between first-person Character mode and General AI Tutor mode,
 * as well as Simple / Standard / Advanced explanation depth.
 */
class StemChatRepository(
    private val chatMessageDao: ChatMessageDao,
    private val stemAiService: StemAiService,
    private val backgroundExecutor: BackgroundExecutor = BackgroundExecutor.IO,
) {
    private val responseCache = mutableMapOf<String, String>()

    fun observeMessages(sessionId: String): Flow<List<ChatMessage>> = chatMessageDao.observeForSession(sessionId).map { list -> list.map { it.toModel() } }

    suspend fun saveGreetingIfEmpty(session: StemSession) {
        val existing = chatMessageDao.getForSession(session.id)
        if (existing.isEmpty() && session.persona.greeting.isNotBlank()) {
            val rawGreeting = session.persona.greeting
            val greeting = ChatMessage(
                id = Uuid.random().toString(),
                sessionId = session.id,
                sender = ChatSender.CHARACTER,
                text = ExpressiveSpeechSanitizer.stripDeliveryTags(rawGreeting),
                spokenScript = rawGreeting,
                depth = ExplanationDepth.STANDARD,
                timestampMillis = Clock.System.now().toEpochMilliseconds(),
            )
            chatMessageDao.upsert(greeting.toEntity())
        }
    }

    suspend fun sendMessage(
        session: StemSession,
        userText: String,
        mode: InteractionMode,
        depth: ExplanationDepth,
    ): Result<ChatMessage> = backgroundExecutor.execute {
        val trimmed = userText.trim()
        require(trimmed.isNotEmpty()) { "Question cannot be empty." }

        val history = chatMessageDao.getForSession(session.id).map { it.toModel() }
        val now = Clock.System.now().toEpochMilliseconds()

        val userMessage = ChatMessage(
            id = Uuid.random().toString(),
            sessionId = session.id,
            sender = ChatSender.USER,
            text = trimmed,
            depth = depth,
            timestampMillis = now,
        )
        chatMessageDao.upsert(userMessage.toEntity())

        val cacheKey = "${session.id}|${mode.name}|${depth.name}|${trimmed.lowercase()}"
        val replyText = responseCache[cacheKey] ?: stemAiService.sendChatMessage(
            session = session,
            history = history,
            userMessage = trimmed,
            mode = mode,
            depth = depth,
        ).getOrThrow().also { answer ->
            responseCache[cacheKey] = answer
        }

        val replyMessage = ChatMessage(
            id = Uuid.random().toString(),
            sessionId = session.id,
            sender = if (mode == InteractionMode.CHARACTER) ChatSender.CHARACTER else ChatSender.TUTOR,
            text = ExpressiveSpeechSanitizer.stripDeliveryTags(replyText),
            spokenScript = replyText,
            depth = depth,
            timestampMillis = Clock.System.now().toEpochMilliseconds(),
        )
        chatMessageDao.upsert(replyMessage.toEntity())
        Result.success(replyMessage)
    }

    suspend fun clearConversation(sessionId: String) {
        chatMessageDao.deleteForSession(sessionId)
    }
}
