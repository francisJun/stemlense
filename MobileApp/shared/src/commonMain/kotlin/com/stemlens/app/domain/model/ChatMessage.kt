package com.stemlens.app.domain.model

enum class InteractionMode(val label: String) {
    CHARACTER("Character"),
    TUTOR("AI Tutor"),
}

enum class ExplanationDepth(val label: String) {
    SIMPLE("Simple"),
    STANDARD("Standard"),
    ADVANCED("Advanced"),
}

enum class ChatSender {
    USER,
    CHARACTER,
    TUTOR,
}

data class ChatMessage(
    val id: String,
    val sessionId: String,
    val sender: ChatSender,
    val text: String,
    /** Raw script with expressive cues (e.g. `[chuckles]`, `[whispers]`) for Gemini TTS playback. */
    val spokenScript: String? = null,
    val depth: ExplanationDepth = ExplanationDepth.STANDARD,
    val timestampMillis: Long = 0L,
) {
    val displayText: String
        get() = ExpressiveSpeechSanitizer.stripDeliveryTags(text)

    val ttsScript: String
        get() = spokenScript?.takeIf { it.isNotBlank() } ?: text
}
