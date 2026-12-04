package com.stemlens.app.presentation.screens.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemSessionRepository
import com.stemlens.app.domain.model.StemCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val sessionRepository: StemSessionRepository,
    private val preferencesRepository: StemPreferencesRepository,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<StemCategory?>(null)
    private val searchQuery = MutableStateFlow("")
    private val pendingOpenSessionId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        selectedCategory,
        searchQuery,
        sessionRepository.observeAllSessions(),
        pendingOpenSessionId,
    ) { category, query, sessions, pendingId ->
        ExploreUiState(
            selectedCategory = category,
            searchQuery = query,
            savedSessions = sessions,
            pendingOpenSessionId = pendingId,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ExploreUiState())

    fun onUiEvent(event: ExploreUiEvent) {
        when (event) {
            is ExploreUiEvent.OnSelectCategory -> {
                selectedCategory.value = if (selectedCategory.value == event.category) null else event.category
            }

            is ExploreUiEvent.OnSearchChanged -> searchQuery.value = event.query

            is ExploreUiEvent.OnClickPreScanned -> {
                viewModelScope.launch {
                    val level = preferencesRepository.settings.value.learnerLevel
                    sessionRepository.openPreScannedSubject(
                        presetId = event.presetId,
                        learnerLevel = level,
                    ).onSuccess { sessionId ->
                        pendingOpenSessionId.value = sessionId
                    }
                }
            }

            is ExploreUiEvent.OnClickSavedSession -> Unit

            ExploreUiEvent.OnClickOpenScanner -> Unit
        }
    }

    fun onNavigationHandled() {
        pendingOpenSessionId.value = null
    }
}
