package com.stemlens.app.presentation.screens.scan

import com.stemlens.app.data.repository.AnalysisStage
import com.stemlens.app.domain.model.SubjectIdentification

sealed interface ScanStep {
    data object Camera : ScanStep
    data class Preview(val imagePath: String) : ScanStep
    data class Analyzing(val imagePath: String, val stage: AnalysisStage) : ScanStep
    data class NeedsClarification(
        val imagePath: String,
        val identification: SubjectIdentification,
    ) : ScanStep
    data class Failed(
        val imagePath: String?,
        val title: String,
        val message: String,
    ) : ScanStep
}

data class CameraScanUiState(
    val step: ScanStep = ScanStep.Camera,
    val isFlashEnabled: Boolean = false,
    val userHint: String = "",
    val completedSessionId: String? = null,
)

sealed interface CameraScanUiEvent {
    data class OnPhotoCaptured(val filePath: String) : CameraScanUiEvent
    data class OnCameraError(val message: String) : CameraScanUiEvent
    data object OnToggleFlash : CameraScanUiEvent
    data class OnHintChanged(val hint: String) : CameraScanUiEvent
    data object OnRetake : CameraScanUiEvent
    data object OnAnalyze : CameraScanUiEvent
    data object OnProceedLowConfidence : CameraScanUiEvent
    data class OnSelectAlternativeCandidate(val candidate: String) : CameraScanUiEvent
}
