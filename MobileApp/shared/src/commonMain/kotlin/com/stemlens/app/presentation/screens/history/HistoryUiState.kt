package com.stemlens.app.presentation.screens.history

import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemSession

data class HistoryUiState(
    val sessions: List<StemSession> = emptyList(),
    val selectedCategory: StemCategory? = null,
    val searchQuery: String = "",
) {
    val filteredSessions: List<StemSession>
        get() = sessions.filter { session ->
            val matchesCategory = selectedCategory == null || session.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                session.subjectName.contains(searchQuery, ignoreCase = true) ||
                session.persona.characterName.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
}

sealed interface HistoryUiEvent {
    data class OnSelectCategory(val category: StemCategory?) : HistoryUiEvent
    data class OnSearchChanged(val query: String) : HistoryUiEvent
    data class OnClickSession(val sessionId: String) : HistoryUiEvent
    data class OnDeleteSession(val sessionId: String) : HistoryUiEvent
    data object OnClickScanNew : HistoryUiEvent
}
