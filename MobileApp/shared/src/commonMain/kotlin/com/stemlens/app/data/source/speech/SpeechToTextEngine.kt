package com.stemlens.app.data.source.speech

import kotlinx.coroutines.flow.StateFlow

sealed interface SttState {
    data object Idle : SttState
    data object Listening : SttState
    data class PartialResult(val text: String) : SttState
    data class FinalResult(val text: String) : SttState
    data class Error(val message: String) : SttState
}

/**
 * Cross-platform speech-to-text engine.
 * - Android: Google Speech Recognition (`android.speech.SpeechRecognizer`)
 * - iOS: Apple Speech Framework (`SFSpeechRecognizer` + `AVAudioEngine`)
 */
interface SpeechToTextEngine {
    val state: StateFlow<SttState>
    val isAvailable: Boolean

    fun startListening()
    fun stopListening()
    fun clearState()
}
