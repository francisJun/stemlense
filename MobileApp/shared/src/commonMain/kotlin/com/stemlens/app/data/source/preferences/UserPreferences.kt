package com.stemlens.app.data.source.preferences

/**
 * Simple key/value local storage (backed by DataStore Preferences). For small primitive flags
 * and counters — not for structured data, which belongs in Room. Keys live in [Keys].
 */
interface UserPreferences {

    companion object Keys {
        const val KEY_IS_ONBOARD_SHOWN = "KEY_IS_ONBOARD_SHOWN"
        const val KEY_FIRST_TIME_USER = "KEY_FIRST_TIME_USER"
        const val KEY_NB_PAYWALL_DISMISSED = "KEY_NB_PAYWALL_DISMISSED"
        const val KEY_LEARNER_LEVEL = "KEY_LEARNER_LEVEL"
        const val KEY_AUTO_SPEAK_TTS = "KEY_AUTO_SPEAK_TTS"
        const val KEY_SPEECH_RATE_PERCENT = "KEY_SPEECH_RATE_PERCENT"
        const val KEY_REDUCED_MOTION = "KEY_REDUCED_MOTION"
        const val KEY_USE_GEMINI_TTS = "KEY_USE_GEMINI_TTS"
        const val KEY_PREFERRED_ACCENT = "KEY_PREFERRED_ACCENT"
    }

    suspend fun getString(key: String, defaultValue: String? = null): String?
    suspend fun getInt(key: String, defaultValue: Int? = null): Int?
    suspend fun getLong(key: String, defaultValue: Long? = null): Long?
    suspend fun getBoolean(key: String, defaultValue: Boolean = false): Boolean

    suspend fun putString(key: String, value: String)
    suspend fun putInt(key: String, value: Int)
    suspend fun putLong(key: String, value: Long)
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun remove(key: String)

    suspend fun clear()
}
