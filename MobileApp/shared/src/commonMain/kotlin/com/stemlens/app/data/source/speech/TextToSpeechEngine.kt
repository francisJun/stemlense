package com.stemlens.app.data.source.speech

import com.stemlens.app.domain.model.GeminiPrebuiltVoice
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.VoiceAccent
import kotlinx.coroutines.flow.StateFlow

enum class TtsPlaybackState {
    IDLE,
    SYNTHESIZING,
    SPEAKING,
}

/**
 * Full character voice identity passed to TTS so every utterance keeps the same voice,
 * regional accent, personality delivery, and offline fallback pitch/cadence.
 */
data class VoiceSynthesisSpec(
    val voiceName: String = GeminiPrebuiltVoice.PUCK.voiceName,
    val accent: VoiceAccent = VoiceAccent.GHANAIAN_ENGLISH,
    val speakingStyle: String = "warm and clear",
    val personalityTraits: List<String> = emptyList(),
    val fallbackPitch: Float = 1.0f,
    val fallbackCadence: Float = 1.0f,
) {
    companion object {
        fun fromPersona(
            persona: StemPersona,
            accentOverride: VoiceAccent = VoiceAccent.AUTO,
        ): VoiceSynthesisSpec {
            val effectiveAccent = if (accentOverride != VoiceAccent.AUTO) {
                accentOverride
            } else {
                persona.accent
            }
            return VoiceSynthesisSpec(
                voiceName = persona.voiceName,
                accent = effectiveAccent,
                speakingStyle = persona.speakingStyle,
                personalityTraits = persona.personalityTraits,
                fallbackPitch = persona.voicePitch,
                fallbackCadence = persona.voiceCadence,
            )
        }
    }
}

/**
 * Cross-platform text-to-speech engine.
 * Supports Gemini Flash-Lite TTS with local disk caching and automatic fallback to
 * character-matched native OS TTS (Android TextToSpeech / iOS AVSpeechSynthesizer).
 */
interface TextToSpeechEngine {
    val playbackState: StateFlow<TtsPlaybackState>
    val activeMessageId: StateFlow<String?>

    /** Real-time normalized voice energy (0f = silence/pause, 1f = peak syllable) synced to spoken audio. */
    val speechLevel: StateFlow<Float>

    fun speak(
        text: String,
        messageId: String? = null,
        speechRate: Float = 1.0f,
        preferAiVoice: Boolean = true,
        voiceSpec: VoiceSynthesisSpec = VoiceSynthesisSpec(),
    )

    fun stop()
}
