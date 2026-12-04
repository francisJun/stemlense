package com.stemlens.app.data.source.speech

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.domain.model.ExpressiveSpeechSanitizer
import com.stemlens.app.root.AppConfiguration
import com.stemlens.app.util.ApplicationScope
import com.stemlens.app.util.logging.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Android TTS engine with:
 * 1. Gemini Flash-Lite TTS (`gemini-3.8-flash-lite-tts`) with distinct voices, regional accents,
 *    and expressive cues (`[chuckles]`, `[whispers]`, `[sighs]`).
 * 2. Local disk WAV caching (`cacheDir/stemlens_voice_cache/`) so replaying any utterance costs 0 API calls.
 * 3. Character-matched native Android [TextToSpeech] fallback (matching regional locale, distinct
 *    OS voice selection, and character pitch/cadence, with delivery tags cleanly stripped).
 * 4. Real-time audio-synced [speechLevel] emission for the 2.5D floating subject.
 */
class AndroidTextToSpeechEngine(
    private val context: Context,
    private val stemAiService: StemAiService,
    private val applicationScope: ApplicationScope,
) : TextToSpeechEngine {

    private val _playbackState = MutableStateFlow(TtsPlaybackState.IDLE)
    override val playbackState: StateFlow<TtsPlaybackState> = _playbackState.asStateFlow()

    private val _activeMessageId = MutableStateFlow<String?>(null)
    override val activeMessageId: StateFlow<String?> = _activeMessageId.asStateFlow()

    private val _speechLevel = MutableStateFlow(0f)
    override val speechLevel: StateFlow<Float> = _speechLevel.asStateFlow()

    private val voiceCacheDir: File by lazy {
        File(context.cacheDir, "stemlens_voice_cache").apply { mkdirs() }
    }

    private var nativeTts: TextToSpeech? = null
    private var isNativeReady = false
    private var mediaPlayer: MediaPlayer? = null
    private var activeJob: Job? = null
    private var amplitudeJob: Job? = null
    private var currentUtteranceText: String = ""
    private var currentSpeechRate: Float = 1.0f

    init {
        nativeTts = TextToSpeech(context.applicationContext) { status ->
            isNativeReady = status == TextToSpeech.SUCCESS
            if (isNativeReady) {
                nativeTts?.language = Locale.US
                nativeTts?.setOnUtteranceProgressListener(
                    object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _playbackState.value = TtsPlaybackState.SPEAKING
                        }

                        override fun onRangeStart(
                            utteranceId: String?,
                            start: Int,
                            end: Int,
                            frame: Int,
                        ) {
                            val text = currentUtteranceText
                            if (start in text.indices && end in (start + 1)..text.length) {
                                val word = text.substring(start, end)
                                triggerWordEnvelope(word, currentSpeechRate)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            finishSpeaking()
                        }

                        @Deprecated("Deprecated in Android API")
                        override fun onError(utteranceId: String?) {
                            finishSpeaking()
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            finishSpeaking()
                        }
                    },
                )
            }
        }
    }

    override fun speak(
        text: String,
        messageId: String?,
        speechRate: Float,
        preferAiVoice: Boolean,
        voiceSpec: VoiceSynthesisSpec,
    ) {
        val rawScript = text.trim()
        if (rawScript.isEmpty()) return

        stop()
        _activeMessageId.value = messageId
        val cleanTextForNative = ExpressiveSpeechSanitizer.stripDeliveryTags(rawScript)
        currentUtteranceText = cleanTextForNative
        currentSpeechRate = (speechRate * voiceSpec.fallbackCadence).coerceIn(0.6f, 1.5f)

        activeJob = applicationScope.launch {
            if (preferAiVoice) {
                val cachedFile = resolveCachedWavFile(rawScript, voiceSpec)
                if (cachedFile.exists() && cachedFile.length() > 44L) {
                    val played = playWavFileWithRmsSync(cachedFile)
                    if (played) return@launch
                }

                _playbackState.value = TtsPlaybackState.SYNTHESIZING
                val aiAudio = stemAiService.synthesizeSpeech(rawScript, voiceSpec).getOrNull()
                if (aiAudio != null && aiAudio.isNotEmpty()) {
                    withContext(Dispatchers.IO) {
                        runCatching { cachedFile.writeBytes(aiAudio) }
                    }
                    val played = playWavFileWithRmsSync(cachedFile)
                    if (played) return@launch
                }
            }
            speakWithCharacterNativeTts(cleanTextForNative, currentSpeechRate, voiceSpec)
        }
    }

    private fun resolveCachedWavFile(script: String, spec: VoiceSynthesisSpec): File {
        val cleanScript = ExpressiveSpeechSanitizer.stripDeliveryTags(script)
        val key = "v3|${AppConfiguration.GEMINI_TTS_MODEL}|${spec.voiceName}|${spec.accent.code}|$cleanScript"
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        val hex = digest.take(12).joinToString("") { "%02x".format(it) }
        return File(voiceCacheDir, "tts_$hex.wav")
    }

    private suspend fun playWavFileWithRmsSync(wavFile: File): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = wavFile.readBytes()
            val envelope = computeWavRmsEnvelope(bytes, frameMs = 40)
            withContext(Dispatchers.Main) {
                val player = MediaPlayer().apply {
                    setDataSource(wavFile.absolutePath)
                    setOnPreparedListener { mp ->
                        _playbackState.value = TtsPlaybackState.SPEAKING
                        mp.start()
                        startRmsTracker(mp, envelope, frameMs = 40)
                    }
                    setOnCompletionListener {
                        finishSpeaking()
                        release()
                    }
                    setOnErrorListener { mp, _, _ ->
                        finishSpeaking()
                        mp.release()
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
            }
            true
        }.onFailure { error ->
            AppLogger.d("Failed to play cached/AI TTS audio: ${error.message}")
        }.getOrDefault(false)
    }

    private fun startRmsTracker(player: MediaPlayer, envelope: FloatArray, frameMs: Int) {
        amplitudeJob?.cancel()
        amplitudeJob = applicationScope.launch(Dispatchers.Default) {
            while (isActive && _playbackState.value == TtsPlaybackState.SPEAKING) {
                val posMs = runCatching { player.currentPosition }.getOrDefault(0)
                val idx = (posMs / frameMs).coerceIn(0, (envelope.size - 1).coerceAtLeast(0))
                _speechLevel.value = if (envelope.isNotEmpty()) envelope[idx] else 0.4f
                delay(35L)
            }
            _speechLevel.value = 0f
        }
    }

    private fun triggerWordEnvelope(word: String, speechRate: Float) {
        amplitudeJob?.cancel()
        amplitudeJob = applicationScope.launch(Dispatchers.Default) {
            val trimmed = word.trim()
            if (trimmed.isEmpty()) {
                _speechLevel.value = 0f
                return@launch
            }
            val syllables = estimateSyllables(trimmed).coerceIn(1, 5)
            val endsWithPause = trimmed.last() in listOf('.', '!', '?', ',', ';', ':', '—')
            val stepMs = (115f / speechRate).toLong().coerceIn(55L, 170L)

            for (i in 0 until syllables) {
                if (!isActive || _playbackState.value != TtsPlaybackState.SPEAKING) break
                val emphasis = if (i == 0) 0.92f else (0.72f - i * 0.08f).coerceAtLeast(0.42f)
                _speechLevel.value = emphasis
                delay(stepMs)
                _speechLevel.value = 0.22f
                delay((stepMs * 0.45f).toLong().coerceAtLeast(25L))
            }

            _speechLevel.value = if (endsWithPause) 0.04f else 0.14f
        }
    }

    private fun estimateSyllables(word: String): Int {
        val letters = word.lowercase().filter { it.isLetter() }
        if (letters.length <= 3) return 1
        var count = 0
        var prevVowel = false
        for (ch in letters) {
            val isVowel = ch in "aeiouy"
            if (isVowel && !prevVowel) count++
            prevVowel = isVowel
        }
        if (letters.endsWith("e") && count > 1) count--
        return count.coerceAtLeast(1)
    }

    private fun computeWavRmsEnvelope(wavBytes: ByteArray, frameMs: Int): FloatArray {
        val headerSize = 44
        if (wavBytes.size <= headerSize + 4) return floatArrayOf()
        val sampleRate = readIntLE(wavBytes, 24).takeIf { it in 8000..96000 } ?: 24000
        val channels = readShortLE(wavBytes, 22).takeIf { it in 1..2 } ?: 1
        val samplesPerFrame = ((sampleRate * frameMs) / 1000).coerceAtLeast(1) * channels
        val bytesPerFrame = samplesPerFrame * 2
        val dataBytes = wavBytes.size - headerSize
        val frameCount = (dataBytes / bytesPerFrame).coerceAtLeast(1)
        val rawLevels = FloatArray(frameCount)
        var maxRms = 0.001f

        for (f in 0 until frameCount) {
            val start = headerSize + f * bytesPerFrame
            val end = (start + bytesPerFrame).coerceAtMost(wavBytes.size - 1)
            var sumSq = 0.0
            var count = 0
            var idx = start
            while (idx + 1 < end) {
                val sample = ((wavBytes[idx + 1].toInt() shl 8) or (wavBytes[idx].toInt() and 0xFF)).toShort()
                val normalized = sample / 32768.0
                sumSq += normalized * normalized
                count++
                idx += 2
            }
            val rms = if (count > 0) sqrt(sumSq / count).toFloat() else 0f
            rawLevels[f] = rms
            if (rms > maxRms) maxRms = rms
        }

        return FloatArray(frameCount) { i ->
            (abs(rawLevels[i]) / maxRms).coerceIn(0f, 1f)
        }
    }

    private fun readIntLE(bytes: ByteArray, offset: Int): Int = (bytes[offset].toInt() and 0xFF) or
        ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
        ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
        ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    private fun readShortLE(bytes: ByteArray, offset: Int): Int = (bytes[offset].toInt() and 0xFF) or ((bytes[offset + 1].toInt() and 0xFF) shl 8)

    private fun speakWithCharacterNativeTts(
        cleanText: String,
        speechRate: Float,
        spec: VoiceSynthesisSpec,
    ) {
        val tts = nativeTts
        if (!isNativeReady || tts == null || cleanText.isBlank()) {
            finishSpeaking()
            return
        }

        // Match regional locale & pick a consistent distinct OS voice for this character
        runCatching {
            val targetLocale = Locale.forLanguageTag(spec.accent.code)
            val availableVoices = tts.voices?.filter { !it.isNetworkConnectionRequired }.orEmpty()
            val localeVoices = availableVoices.filter {
                it.locale.toLanguageTag().equals(spec.accent.code, ignoreCase = true)
            }.ifEmpty {
                // Regional fallback: en-GH / en-NG / en-KE → en-GB first, then any English voice
                val fallbackTag = if (spec.accent.code in listOf("en-GH", "en-NG", "en-KE")) "en-GB" else "en-US"
                availableVoices.filter {
                    it.locale.toLanguageTag().equals(fallbackTag, ignoreCase = true)
                }.ifEmpty {
                    availableVoices.filter { it.locale.language.equals("en", ignoreCase = true) }
                }
            }
            if (localeVoices.isNotEmpty()) {
                val sorted = localeVoices.sortedBy { it.name }
                val chosen = sorted[abs(spec.voiceName.hashCode()) % sorted.size]
                tts.voice = chosen
            } else {
                tts.language = targetLocale
            }
        }

        tts.setPitch(spec.fallbackPitch.coerceIn(0.82f, 1.18f))
        tts.setSpeechRate(speechRate)
        _playbackState.value = TtsPlaybackState.SPEAKING
        tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    private fun finishSpeaking() {
        amplitudeJob?.cancel()
        amplitudeJob = null
        _speechLevel.value = 0f
        _playbackState.value = TtsPlaybackState.IDLE
        _activeMessageId.value = null
    }

    override fun stop() {
        activeJob?.cancel()
        activeJob = null
        amplitudeJob?.cancel()
        amplitudeJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { nativeTts?.stop() }
        _speechLevel.value = 0f
        _playbackState.value = TtsPlaybackState.IDLE
        _activeMessageId.value = null
    }
}
