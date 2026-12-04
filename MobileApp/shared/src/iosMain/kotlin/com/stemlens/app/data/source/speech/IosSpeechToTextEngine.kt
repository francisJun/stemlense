package com.stemlens.app.data.source.speech

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.setActive
import platform.Foundation.NSLocale
import platform.Speech.SFSpeechAudioBufferRecognitionRequest
import platform.Speech.SFSpeechRecognitionTask
import platform.Speech.SFSpeechRecognizer
import platform.Speech.SFSpeechRecognizerAuthorizationStatus

/**
 * iOS speech-to-text engine backed by Apple's Speech framework (`SFSpeechRecognizer` + `AVAudioEngine`).
 */
@OptIn(ExperimentalForeignApi::class)
class IosSpeechToTextEngine : SpeechToTextEngine {

    private val _state = MutableStateFlow<SttState>(SttState.Idle)
    override val state: StateFlow<SttState> = _state.asStateFlow()

    private val recognizer = SFSpeechRecognizer(locale = NSLocale(localeIdentifier = "en-US"))
    private val audioEngine = AVAudioEngine()
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest? = null
    private var recognitionTask: SFSpeechRecognitionTask? = null

    override val isAvailable: Boolean
        get() = recognizer?.isAvailable() == true

    override fun startListening() {
        val currentRecognizer = recognizer
        if (currentRecognizer == null || !currentRecognizer.isAvailable()) {
            _state.value = SttState.Error("Speech recognition is not available on this device.")
            return
        }

        SFSpeechRecognizer.requestAuthorization { status ->
            if (status != SFSpeechRecognizerAuthorizationStatus.SFSpeechRecognizerAuthorizationStatusAuthorized) {
                _state.value = SttState.Error("Speech recognition permission is required for voice questions.")
                return@requestAuthorization
            }
            beginRecording(currentRecognizer)
        }
    }

    private fun beginRecording(currentRecognizer: SFSpeechRecognizer) {
        stopListening()
        runCatching {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayAndRecord, error = null)
            session.setActive(true, error = null)

            val request = SFSpeechAudioBufferRecognitionRequest().apply {
                shouldReportPartialResults = true
            }
            recognitionRequest = request

            val inputNode = audioEngine.inputNode
            val recordingFormat = inputNode.outputFormatForBus(0u)
            inputNode.removeTapOnBus(0u)
            inputNode.installTapOnBus(0u, bufferSize = 1024u, format = recordingFormat) { buffer, _ ->
                if (buffer != null) {
                    request.appendAudioPCMBuffer(buffer)
                }
            }

            audioEngine.prepare()
            audioEngine.startAndReturnError(null)
            _state.value = SttState.Listening

            recognitionTask = currentRecognizer.recognitionTaskWithRequest(request) { result, error ->
                val text = result?.bestTranscription?.formattedString?.trim()
                if (!text.isNullOrEmpty()) {
                    _state.value = if (result.isFinal()) {
                        SttState.FinalResult(text)
                    } else {
                        SttState.PartialResult(text)
                    }
                }
                if (error != null || result?.isFinal() == true) {
                    stopListening()
                }
            }
        }.onFailure { err ->
            _state.value = SttState.Error(err.message ?: "Unable to start speech recognition.")
        }
    }

    override fun stopListening() {
        runCatching {
            if (audioEngine.isRunning()) {
                audioEngine.stop()
                audioEngine.inputNode.removeTapOnBus(0u)
            }
            recognitionRequest?.endAudio()
            recognitionTask?.cancel()
        }
        recognitionRequest = null
        recognitionTask = null
        if (_state.value is SttState.Listening) {
            _state.value = SttState.Idle
        }
    }

    override fun clearState() {
        _state.value = SttState.Idle
    }
}
