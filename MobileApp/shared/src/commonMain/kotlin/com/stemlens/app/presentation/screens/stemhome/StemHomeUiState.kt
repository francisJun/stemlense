package com.stemlens.app.presentation.screens.stemhome

import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemSession

data class StemHomeUiState(
    val recentSessions: List<StemSession> = emptyList(),
    val learnerLevel: LearnerLevel = LearnerLevel.MIDDLE_SCHOOL,
    val totalExploredCount: Int = 0,
    val totalQuizzesCompleted: Int = 0,
)

sealed interface StemHomeUiEvent {
    data object OnClickScan : StemHomeUiEvent
    data class OnClickSession(val sessionId: String) : StemHomeUiEvent
    data class OnClickCategory(val category: StemCategory) : StemHomeUiEvent
    data object OnClickViewHistory : StemHomeUiEvent
}
