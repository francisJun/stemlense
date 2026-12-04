package com.stemlens.app.data.source.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Android voice input engine using Google Speech Recognition.
 * All SpeechRecognizer calls are dispatched to the main thread as required by Android.
 */
class AndroidSpeechToTextEngine(
    private val context: Context,
) : SpeechToTextEngine {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<SttState>(SttState.Idle)
    override val state: StateFlow<SttState> = _state.asStateFlow()

    override val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    override fun startListening() {
        if (!isAvailable) {
            _state.value = SttState.Error("Speech recognition is not available on this device.")
            return
        }
        mainHandler.post {
            runCatching {
                recognizer?.destroy()
                val instance = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                instance.setRecognitionListener(listener)
                recognizer = instance

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }
                _state.value = SttState.Listening
                instance.startListening(intent)
            }.onFailure { err ->
                _state.value = SttState.Error(err.message ?: "Unable to start microphone.")
            }
        }
    }

    override fun stopListening() {
        mainHandler.post {
            runCatching { recognizer?.stopListening() }
            if (_state.value is SttState.Listening) {
                _state.value = SttState.Idle
            }
        }
    }

    override fun clearState() {
        _state.value = SttState.Idle
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.value = SttState.Listening
        }

        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit

        override fun onError(error: Int) {
            val friendly = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue. Please try again."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice questions."
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network unavailable for speech recognition."
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Didn't catch that. Try speaking again or type your question."
                else -> "Voice input paused. You can try again or type your question."
            }
            _state.value = SttState.Error(friendly)
        }

        override fun onResults(results: Bundle?) {
            val transcript = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
            if (transcript.isNullOrEmpty()) {
                _state.value = SttState.Idle
            } else {
                _state.value = SttState.FinalResult(transcript)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
            if (!partial.isNullOrEmpty()) {
                _state.value = SttState.PartialResult(partial)
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }
}
