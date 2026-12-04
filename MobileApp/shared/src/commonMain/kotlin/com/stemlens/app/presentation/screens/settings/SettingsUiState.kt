package com.stemlens.app.presentation.screens.settings

import com.stemlens.app.data.repository.StemUserSettings
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.VoiceAccent

data class SettingsUiState(
    val settings: StemUserSettings = StemUserSettings(),
    val cachedSessionCount: Int = 0,
    val showClearCacheConfirmation: Boolean = false,
)

sealed interface SettingsUiEvent {
    data class OnSelectLearnerLevel(val level: LearnerLevel) : SettingsUiEvent
    data class OnToggleAutoSpeak(val enabled: Boolean) : SettingsUiEvent
    data class OnToggleUseGeminiTts(val enabled: Boolean) : SettingsUiEvent
    data class OnSelectPreferredAccent(val accent: VoiceAccent) : SettingsUiEvent
    data class OnChangeSpeechRate(val rate: Float) : SettingsUiEvent
    data class OnToggleReducedMotion(val enabled: Boolean) : SettingsUiEvent
    data object OnRequestClearCache : SettingsUiEvent
    data object OnConfirmClearCache : SettingsUiEvent
    data object OnDismissClearCache : SettingsUiEvent
}
