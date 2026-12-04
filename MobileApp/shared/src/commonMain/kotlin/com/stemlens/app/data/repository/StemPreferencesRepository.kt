package com.stemlens.app.data.repository

import com.stemlens.app.data.source.preferences.UserPreferences
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.VoiceAccent
import com.stemlens.app.util.ApplicationScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StemUserSettings(
    val learnerLevel: LearnerLevel = LearnerLevel.MIDDLE_SCHOOL,
    val autoSpeakResponses: Boolean = true,
    val useGeminiTts: Boolean = true,
    val preferredAccent: VoiceAccent = VoiceAccent.AUTO,
    val speechRate: Float = 1.0f,
    val reducedMotion: Boolean = false,
)

/**
 * Reactive wrapper over DataStore [UserPreferences] for STEMLens learner & accessibility settings.
 */
class StemPreferencesRepository(
    private val userPreferences: UserPreferences,
    private val applicationScope: ApplicationScope,
) {
    private val _settings = MutableStateFlow(StemUserSettings())
    val settings: StateFlow<StemUserSettings> = _settings.asStateFlow()

    init {
        applicationScope.launch { refresh() }
    }

    suspend fun refresh(): StemUserSettings {
        val level = LearnerLevel.fromName(userPreferences.getString(UserPreferences.KEY_LEARNER_LEVEL))
        val autoSpeak = userPreferences.getBoolean(UserPreferences.KEY_AUTO_SPEAK_TTS, defaultValue = true)
        val useGeminiTts = userPreferences.getBoolean(UserPreferences.KEY_USE_GEMINI_TTS, defaultValue = true)
        val preferredAccent = VoiceAccent.fromPreference(userPreferences.getString(UserPreferences.KEY_PREFERRED_ACCENT))
        val ratePercent = userPreferences.getInt(UserPreferences.KEY_SPEECH_RATE_PERCENT, 100) ?: 100
        val reducedMotion = userPreferences.getBoolean(UserPreferences.KEY_REDUCED_MOTION, defaultValue = false)
        val loaded = StemUserSettings(
            learnerLevel = level,
            autoSpeakResponses = autoSpeak,
            useGeminiTts = useGeminiTts,
            preferredAccent = preferredAccent,
            speechRate = (ratePercent / 100f).coerceIn(0.6f, 1.5f),
            reducedMotion = reducedMotion,
        )
        _settings.value = loaded
        return loaded
    }

    suspend fun setLearnerLevel(level: LearnerLevel) {
        userPreferences.putString(UserPreferences.KEY_LEARNER_LEVEL, level.name)
        _settings.value = _settings.value.copy(learnerLevel = level)
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        userPreferences.putBoolean(UserPreferences.KEY_AUTO_SPEAK_TTS, enabled)
        _settings.value = _settings.value.copy(autoSpeakResponses = enabled)
    }

    suspend fun setUseGeminiTts(enabled: Boolean) {
        userPreferences.putBoolean(UserPreferences.KEY_USE_GEMINI_TTS, enabled)
        _settings.value = _settings.value.copy(useGeminiTts = enabled)
    }

    suspend fun setPreferredAccent(accent: VoiceAccent) {
        userPreferences.putString(UserPreferences.KEY_PREFERRED_ACCENT, accent.code)
        _settings.value = _settings.value.copy(preferredAccent = accent)
    }

    suspend fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.6f, 1.5f)
        userPreferences.putInt(UserPreferences.KEY_SPEECH_RATE_PERCENT, (clamped * 100).toInt())
        _settings.value = _settings.value.copy(speechRate = clamped)
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        userPreferences.putBoolean(UserPreferences.KEY_REDUCED_MOTION, enabled)
        _settings.value = _settings.value.copy(reducedMotion = enabled)
    }
}
