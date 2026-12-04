package com.stemlens.app.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.StemSessionRepository
import com.stemlens.app.domain.model.StemCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val sessionRepository: StemSessionRepository,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<StemCategory?>(null)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HistoryUiState> = combine(
        sessionRepository.observeAllSessions(),
        selectedCategory,
        searchQuery,
    ) { sessions, category, query ->
        HistoryUiState(
            sessions = sessions,
            selectedCategory = category,
            searchQuery = query,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HistoryUiState())

    fun onUiEvent(event: HistoryUiEvent) {
        when (event) {
            is HistoryUiEvent.OnSelectCategory -> {
                selectedCategory.value = if (selectedCategory.value == event.category) null else event.category
            }

            is HistoryUiEvent.OnSearchChanged -> searchQuery.value = event.query

            is HistoryUiEvent.OnDeleteSession -> {
                viewModelScope.launch { sessionRepository.deleteSession(event.sessionId) }
            }

            is HistoryUiEvent.OnClickSession -> Unit

            HistoryUiEvent.OnClickScanNew -> Unit
        }
    }
}
