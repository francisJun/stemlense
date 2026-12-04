package com.stemlens.app.presentation.screens.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.stemlens.app.data.repository.AnalysisStage
import com.stemlens.app.data.repository.ScanAnalysisOutcome
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CameraScanViewModel(
    initialHint: String?,
    private val sessionRepository: StemSessionRepository,
    private val preferencesRepository: StemPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CameraScanUiState(userHint = initialHint.orEmpty()),
    )
    val uiState: StateFlow<CameraScanUiState> = _uiState.asStateFlow()

    fun onUiEvent(event: CameraScanUiEvent) {
        when (event) {
            is CameraScanUiEvent.OnPhotoCaptured -> {
                _uiState.update { it.copy(step = ScanStep.Preview(event.filePath)) }
            }

            is CameraScanUiEvent.OnCameraError -> {
                _uiState.update {
                    it.copy(
                        step = ScanStep.Failed(
                            imagePath = null,
                            title = "Camera unavailable",
                            message = "${event.message} You can still import any photo or textbook diagram from your gallery.",
                        ),
                    )
                }
            }

            CameraScanUiEvent.OnToggleFlash -> {
                _uiState.update { it.copy(isFlashEnabled = !it.isFlashEnabled) }
            }

            is CameraScanUiEvent.OnHintChanged -> {
                _uiState.update { it.copy(userHint = event.hint) }
            }

            CameraScanUiEvent.OnRetake -> {
                _uiState.update { it.copy(step = ScanStep.Camera) }
            }

            CameraScanUiEvent.OnAnalyze -> {
                val imagePath = currentImagePath() ?: return
                runAnalysis(imagePath = imagePath, acceptLowConfidence = false)
            }

            CameraScanUiEvent.OnProceedLowConfidence -> {
                val imagePath = currentImagePath() ?: return
                runAnalysis(imagePath = imagePath, acceptLowConfidence = true)
            }

            is CameraScanUiEvent.OnSelectAlternativeCandidate -> {
                val imagePath = currentImagePath() ?: return
                _uiState.update { it.copy(userHint = event.candidate) }
                runAnalysis(imagePath = imagePath, acceptLowConfidence = true, hintOverride = event.candidate)
            }
        }
    }

    fun onNavigationHandled() {
        _uiState.update { it.copy(completedSessionId = null) }
    }

    private fun currentImagePath(): String? = when (val s = _uiState.value.step) {
        is ScanStep.Preview -> s.imagePath
        is ScanStep.NeedsClarification -> s.imagePath
        is ScanStep.Failed -> s.imagePath
        is ScanStep.Analyzing -> s.imagePath
        ScanStep.Camera -> null
    }

    private fun runAnalysis(
        imagePath: String,
        acceptLowConfidence: Boolean,
        hintOverride: String? = null,
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(step = ScanStep.Analyzing(imagePath, AnalysisStage.PREPARING_IMAGE))
            }
            val learnerLevel = preferencesRepository.settings.value.learnerLevel
            val hint = (hintOverride ?: _uiState.value.userHint).trim().takeIf { it.isNotEmpty() }

            sessionRepository.analyzeCapturedImage(
                sourceImagePath = imagePath,
                learnerLevel = learnerLevel,
                optionalUserHint = hint,
                acceptLowConfidence = acceptLowConfidence,
                onStageChanged = { stage ->
                    _uiState.update {
                        it.copy(step = ScanStep.Analyzing(imagePath, stage))
                    }
                },
            ).onSuccess { outcome ->
                when (outcome) {
                    is ScanAnalysisOutcome.Success -> {
                        _uiState.update { it.copy(completedSessionId = outcome.session.id) }
                    }

                    is ScanAnalysisOutcome.NeedsClarification -> {
                        _uiState.update {
                            it.copy(
                                step = ScanStep.NeedsClarification(
                                    imagePath = outcome.capturedImagePath,
                                    identification = outcome.identification,
                                ),
                            )
                        }
                    }

                    is ScanAnalysisOutcome.NotRecognized -> {
                        _uiState.update {
                            it.copy(
                                step = ScanStep.Failed(
                                    imagePath = outcome.capturedImagePath,
                                    title = "Couldn't spot a clear STEM subject",
                                    message = outcome.reason,
                                ),
                            )
                        }
                    }
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        step = ScanStep.Failed(
                            imagePath = imagePath,
                            title = "AI analysis unavailable",
                            message = error.message
                                ?: "Please check your internet connection and try again.",
                        ),
                    )
                }
            }
        }
    }
}
