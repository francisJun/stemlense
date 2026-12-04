package com.stemlens.app.presentation.screens.explore

import com.stemlens.app.data.source.local.PreScannedStemCatalog
import com.stemlens.app.data.source.local.PreScannedSubject
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemSession

data class ExploreUiState(
    val selectedCategory: StemCategory? = null,
    val searchQuery: String = "",
    val savedSessions: List<StemSession> = emptyList(),
    val preScannedSubjects: List<PreScannedSubject> = PreScannedStemCatalog.all,
    val pendingOpenSessionId: String? = null,
) {
    val filteredPreScanned: List<PreScannedSubject>
        get() = preScannedSubjects.filter { subject ->
            val matchesCat = selectedCategory == null || subject.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                subject.subjectName.contains(searchQuery, ignoreCase = true) ||
                subject.subtitle.contains(searchQuery, ignoreCase = true) ||
                subject.persona.characterName.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }

    val filteredUserScans: List<StemSession>
        get() {
            val presetIds = preScannedSubjects.map { it.id }.toSet()
            return savedSessions.filter { session ->
                session.id !in presetIds &&
                    (selectedCategory == null || session.category == selectedCategory) &&
                    (
                        searchQuery.isBlank() ||
                            session.subjectName.contains(searchQuery, ignoreCase = true) ||
                            session.educationalContent.overview.contains(searchQuery, ignoreCase = true)
                        )
            }
        }
}

sealed interface ExploreUiEvent {
    data class OnSelectCategory(val category: StemCategory?) : ExploreUiEvent
    data class OnSearchChanged(val query: String) : ExploreUiEvent
    data class OnClickPreScanned(val presetId: String) : ExploreUiEvent
    data class OnClickSavedSession(val sessionId: String) : ExploreUiEvent
    data object OnClickOpenScanner : ExploreUiEvent
}
