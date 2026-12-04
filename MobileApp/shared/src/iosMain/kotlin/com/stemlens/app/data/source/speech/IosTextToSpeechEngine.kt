package com.stemlens.app.data.source.speech

import com.stemlens.app.domain.model.ExpressiveSpeechSanitizer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.Foundation.NSRange
import platform.darwin.NSObject

/**
 * iOS text-to-speech engine powered by Apple AVSpeechSynthesizer, emitting real-time
 * word-synced [speechLevel] updates via `willSpeakRangeOfSpeechString`.
 */
@OptIn(ExperimentalForeignApi::class)
class IosTextToSpeechEngine : TextToSpeechEngine {

    private val _playbackState = MutableStateFlow(TtsPlaybackState.IDLE)
    override val playbackState: StateFlow<TtsPlaybackState> = _playbackState.asStateFlow()

    private val _activeMessageId = MutableStateFlow<String?>(null)
    override val activeMessageId: StateFlow<String?> = _activeMessageId.asStateFlow()

    private val _speechLevel = MutableStateFlow(0f)
    override val speechLevel: StateFlow<Float> = _speechLevel.asStateFlow()

    private var toggleBeat = false

    private val delegate = object : NSObject(), AVSpeechSynthesizerDelegateProtocol {
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didStartSpeechUtterance: AVSpeechUtterance,
        ) {
            _playbackState.value = TtsPlaybackState.SPEAKING
            _speechLevel.value = 0.65f
        }

        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            willSpeakRangeOfSpeechString: kotlinx.cinterop.CValue<NSRange>,
            utterance: AVSpeechUtterance,
        ) {
            val length = willSpeakRangeOfSpeechString.useContents { length.toInt() }
            toggleBeat = !toggleBeat
            _speechLevel.value = when {
                length <= 2 -> 0.42f
                toggleBeat -> 0.90f
                else -> 0.68f
            }
        }

        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didFinishSpeechUtterance: AVSpeechUtterance,
        ) {
            _speechLevel.value = 0f
            _playbackState.value = TtsPlaybackState.IDLE
            _activeMessageId.value = null
        }

        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didCancelSpeechUtterance: AVSpeechUtterance,
        ) {
            _speechLevel.value = 0f
            _playbackState.value = TtsPlaybackState.IDLE
            _activeMessageId.value = null
        }
    }

    private val synthesizer = AVSpeechSynthesizer().apply {
        this.delegate = this@IosTextToSpeechEngine.delegate
    }

    override fun speak(
        text: String,
        messageId: String?,
        speechRate: Float,
        preferAiVoice: Boolean,
        voiceSpec: VoiceSynthesisSpec,
    ) {
        val cleanText = ExpressiveSpeechSanitizer.stripDeliveryTags(text).trim()
        if (cleanText.isEmpty()) return

        stop()
        _activeMessageId.value = messageId
        _playbackState.value = TtsPlaybackState.SPEAKING

        val utterance = AVSpeechUtterance.speechUtteranceWithString(cleanText).apply {
            voice = AVSpeechSynthesisVoice.voiceWithLanguage(voiceSpec.accent.code)
                ?: AVSpeechSynthesisVoice.voiceWithLanguage("en-GB")
                ?: AVSpeechSynthesisVoice.voiceWithLanguage("en-US")
            pitchMultiplier = voiceSpec.fallbackPitch.coerceIn(0.82f, 1.18f)
            rate = (AVSpeechUtteranceDefaultSpeechRate * speechRate * voiceSpec.fallbackCadence).coerceIn(0.3f, 0.7f)
        }
        synthesizer.speakUtterance(utterance)
    }

    override fun stop() {
        if (synthesizer.isSpeaking()) {
            synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        }
        _speechLevel.value = 0f
        _playbackState.value = TtsPlaybackState.IDLE
        _activeMessageId.value = null
    }
}
