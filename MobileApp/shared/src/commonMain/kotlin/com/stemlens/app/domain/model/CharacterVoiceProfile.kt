package com.stemlens.app.domain.model

/**
 * Regional accents supported by STEMLens characters and learner preferences.
 * [AUTO] lets each scanned subject retain its curated/AI-assigned regional accent.
 */
enum class VoiceAccent(
    val code: String,
    val displayName: String,
    val ttsDirection: String,
) {
    AUTO(
        code = "auto",
        displayName = "Auto (Varied by Character)",
        ttsDirection = "natural, expressive conversational English",
    ),
    GHANAIAN_ENGLISH(
        code = "en-GH",
        displayName = "Ghanaian English",
        ttsDirection = "warm, authentic Ghanaian English accent with natural West African rhythm and clear pronunciation",
    ),
    BRITISH_ENGLISH(
        code = "en-GB",
        displayName = "British English",
        ttsDirection = "crisp, articulate modern British English accent",
    ),
    AMERICAN_ENGLISH(
        code = "en-US",
        displayName = "American English",
        ttsDirection = "friendly, clear conversational American English accent",
    ),
    NIGERIAN_ENGLISH(
        code = "en-NG",
        displayName = "Nigerian English",
        ttsDirection = "confident, expressive Nigerian English accent with natural West African cadence",
    ),
    KENYAN_ENGLISH(
        code = "en-KE",
        displayName = "Kenyan English",
        ttsDirection = "clear, warm Kenyan English accent with natural East African cadence",
    ),
    INDIAN_ENGLISH(
        code = "en-IN",
        displayName = "Indian English",
        ttsDirection = "articulate, expressive Indian English accent with clear scientific pronunciation",
    ),
    AUSTRALIAN_ENGLISH(
        code = "en-AU",
        displayName = "Australian English",
        ttsDirection = "relaxed, upbeat Australian English accent",
    ),
    ;

    companion object {
        val selectableAccents: List<VoiceAccent> = entries.filter { it != AUTO }

        fun fromCode(code: String?): VoiceAccent {
            if (code.isNullOrBlank()) return GHANAIAN_ENGLISH
            val normalized = code.trim()
            return entries.firstOrNull {
                it.code.equals(normalized, ignoreCase = true) ||
                    it.name.equals(normalized, ignoreCase = true) ||
                    it.displayName.equals(normalized, ignoreCase = true)
            } ?: GHANAIAN_ENGLISH
        }

        fun fromPreference(code: String?): VoiceAccent {
            if (code.isNullOrBlank()) return AUTO
            return entries.firstOrNull {
                it.code.equals(code.trim(), ignoreCase = true) ||
                    it.name.equals(code.trim(), ignoreCase = true)
            } ?: AUTO
        }

        fun pickForSubject(subjectName: String): VoiceAccent {
            val idx = kotlin.math.abs(subjectName.lowercase().hashCode()) % selectableAccents.size
            return selectableAccents[idx]
        }
    }
}

/**
 * Curated catalog of distinct Gemini Flash TTS prebuilt voices with complementary offline
 * pitch/cadence fallbacks so every character keeps a recognizable voice identity.
 */
enum class GeminiPrebuiltVoice(
    val voiceName: String,
    val vocalArchetype: String,
    val fallbackPitch: Float,
    val fallbackCadence: Float,
) {
    PUCK("Puck", "energetic, bright, and enthusiastic", 1.08f, 1.04f),
    KORE("Kore", "curious, crisp, and observant", 1.04f, 0.98f),
    FENRIR("Fenrir", "confident, bold, and practical", 0.90f, 1.02f),
    AOEDE("Aoede", "warm, friendly, and thoughtful", 1.06f, 0.96f),
    ZEPHYR("Zephyr", "calm, articulate, and luminous", 1.00f, 0.95f),
    CHARON("Charon", "grounded, steady, and hands-on", 0.88f, 0.94f),
    LEDA("Leda", "playful, expressive, and inquisitive", 1.12f, 1.03f),
    ORUS("Orus", "resonant, reassuring, and wise", 0.92f, 0.93f),
    ;

    companion object {
        fun fromName(name: String?): GeminiPrebuiltVoice? {
            if (name.isNullOrBlank()) return null
            return entries.firstOrNull { it.voiceName.equals(name.trim(), ignoreCase = true) }
        }

        fun pickForSubject(subjectName: String): GeminiPrebuiltVoice {
            val idx = kotlin.math.abs(subjectName.lowercase().hashCode()) % entries.size
            return entries[idx]
        }
    }
}

/**
 * Strips any bracketed or angled stage directions (e.g. `[thought]`, `[chuckles]`, `<pause>`)
 * so they never leak into chat bubbles or get spoken literally by TTS, while also inferring
 * natural emotional delivery cues for AI voice synthesis.
 */
object ExpressiveSpeechSanitizer {
    private val anyBracketTagRegex = Regex("""\[[^\]]{1,40}\]""")
    private val anyAngleTagRegex = Regex("""<[^>]{1,30}>""")
    private val multiSpaceRegex = Regex("""\s{2,}""")

    fun stripDeliveryTags(raw: String): String = raw
        .replace(anyBracketTagRegex, "")
        .replace(anyAngleTagRegex, "")
        .replace(multiSpaceRegex, " ")
        .replace(" ,", ",")
        .replace(" .", ".")
        .replace(" !", "!")
        .replace(" ?", "?")
        .trim()

    /**
     * Derives a rich vocal-acting mood from the message's phrasing, punctuation, or any
     * model-emitted cue so the AI TTS performs genuine emotion through prosody rather than
     * reading stage directions aloud.
     */
    fun inferEmotionalDirection(
        rawText: String,
        speakingStyle: String,
        traits: List<String>,
    ): String {
        val lower = rawText.lowercase()
        val mood = when {
            lower.contains("[whisper") || lower.contains("secret") || lower.contains("shh") ->
                "conspiratorial and gently hushed, leaning in warmly as if sharing a fascinating secret"

            lower.contains("[laugh") || lower.contains("[chuckle") || lower.contains("haha") || lower.contains("hehe") ->
                "warmly amused with a light, friendly chuckle in your voice and upbeat rhythm"

            lower.contains("[surpris") || lower.contains("believe it or not") || lower.contains("wild") || lower.contains("amazing") ->
                "delighted and pleasantly surprised, with lively pitch lift and expressive emphasis"

            lower.contains("[thought") || lower.contains("hmm") || lower.contains("well,") || lower.contains("because") ->
                "thoughtful, warm, and genuinely intrigued, pausing naturally before key explanations"

            lower.contains("[excite") || rawText.count { it == '!' } >= 2 ->
                "enthusiastic, animated, and joyful, with energetic pacing and clear emphasis"

            rawText.contains("?") ->
                "curious, inviting, and conversational, with natural upward inflection on questions"

            else ->
                "warm, expressive, and naturally conversational with lively rhythm and clear emphasis"
        }
        val personaFlavor = traits.joinToString(", ").ifBlank { speakingStyle }
        return "$mood. Embody a $personaFlavor personality"
    }
}
