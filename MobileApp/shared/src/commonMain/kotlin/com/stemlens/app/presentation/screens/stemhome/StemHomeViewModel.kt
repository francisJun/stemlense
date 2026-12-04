package com.stemlens.app.presentation.screens.stemhome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemSessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class StemHomeViewModel(
    sessionRepository: StemSessionRepository,
    preferencesRepository: StemPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<StemHomeUiState> = combine(
        sessionRepository.observeAllSessions(),
        preferencesRepository.settings,
    ) { sessions, settings ->
        StemHomeUiState(
            recentSessions = sessions.take(6),
            learnerLevel = settings.learnerLevel,
            totalExploredCount = sessions.size,
            totalQuizzesCompleted = sessions.count { it.bestQuizScore != null },
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StemHomeUiState())
}
