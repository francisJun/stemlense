package com.stemlens.app.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: StemPreferencesRepository,
    private val sessionRepository: StemSessionRepository,
) : ViewModel() {

    private val showClearConfirmation = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.settings,
        sessionRepository.observeAllSessions(),
        showClearConfirmation,
    ) { settings, sessions, confirmClear ->
        SettingsUiState(
            settings = settings,
            cachedSessionCount = sessions.size,
            showClearCacheConfirmation = confirmClear,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    fun onUiEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.OnSelectLearnerLevel -> viewModelScope.launch {
                preferencesRepository.setLearnerLevel(event.level)
            }

            is SettingsUiEvent.OnToggleAutoSpeak -> viewModelScope.launch {
                preferencesRepository.setAutoSpeak(event.enabled)
            }

            is SettingsUiEvent.OnToggleUseGeminiTts -> viewModelScope.launch {
                preferencesRepository.setUseGeminiTts(event.enabled)
            }

            is SettingsUiEvent.OnSelectPreferredAccent -> viewModelScope.launch {
                preferencesRepository.setPreferredAccent(event.accent)
            }

            is SettingsUiEvent.OnChangeSpeechRate -> viewModelScope.launch {
                preferencesRepository.setSpeechRate(event.rate)
            }

            is SettingsUiEvent.OnToggleReducedMotion -> viewModelScope.launch {
                preferencesRepository.setReducedMotion(event.enabled)
            }

            SettingsUiEvent.OnRequestClearCache -> showClearConfirmation.value = true

            SettingsUiEvent.OnDismissClearCache -> showClearConfirmation.value = false

            SettingsUiEvent.OnConfirmClearCache -> {
                showClearConfirmation.value = false
                viewModelScope.launch { sessionRepository.clearAllHistory() }
            }
        }
    }
}
