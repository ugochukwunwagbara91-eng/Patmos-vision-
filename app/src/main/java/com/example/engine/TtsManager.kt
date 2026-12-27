package com.example.engine

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class TtsState(
    val isInitialized: Boolean = false,
    val isAvailable: Boolean = true,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val currentLabel: String = "",
    val currentCaption: String = "",
    val statusMessage: String = "Offline speech engine ready",
    val speed: Float = 0.92f,
    val narrationVolume: Float = 0.9f,
    val ambientVolume: Float = 0.4f,
    val isMuted: Boolean = false,
    val completedUtteranceCount: Int = 0
)

class TtsManager(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var pendingText: String = ""
    private var pendingLabel: String = ""
    private var onCompleteCallback: (() -> Unit)? = null
    private var chunks: List<String> = emptyList()
    private var currentChunkIndex: Int = 0

    private val _state = MutableStateFlow(TtsState())
    val state: StateFlow<TtsState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isAvailable = false,
                statusMessage = "Device TTS unavailable"
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val langResult = tts?.setLanguage(Locale.US)
            val ok = langResult != TextToSpeech.LANG_MISSING_DATA &&
                langResult != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isSpeaking = true,
                        isPaused = false,
                        statusMessage = "Reading aloud offline"
                    )
                }

                override fun onDone(utteranceId: String?) {
                    if (currentChunkIndex + 1 < chunks.size && !_state.value.isPaused) {
                        currentChunkIndex++
                        speakChunk(currentChunkIndex)
                    } else {
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            isPaused = false,
                            completedUtteranceCount = _state.value.completedUtteranceCount + 1,
                            statusMessage = "Playback finished"
                        )
                        onCompleteCallback?.invoke()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        isPaused = false,
                        statusMessage = "Unable to synthesize speech on this device"
                    )
                }
            })
            _state.value = _state.value.copy(
                isInitialized = true,
                isAvailable = ok,
                statusMessage = if (ok) "Offline TTS ready" else "English voice pack not installed"
            )
        } else {
            _state.value = _state.value.copy(
                isInitialized = false,
                isAvailable = false,
                statusMessage = "TTS engine unavailable on device"
            )
        }
    }

    fun speak(text: String, label: String = "Narration", onComplete: (() -> Unit)? = null) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        pendingText = clean
        pendingLabel = label
        onCompleteCallback = onComplete
        chunks = splitIntoChunks(clean, 900)
        currentChunkIndex = 0
        _state.value = _state.value.copy(
            currentLabel = label,
            currentCaption = chunks.firstOrNull().orEmpty(),
            isPaused = false
        )
        if (!_state.value.isInitialized || !_state.value.isAvailable) {
            _state.value = _state.value.copy(
                statusMessage = "TTS not ready — showing captions offline",
                isSpeaking = false
            )
            return
        }
        speakChunk(0)
    }

    private fun speakChunk(index: Int) {
        val chunk = chunks.getOrNull(index) ?: return
        val s = _state.value
        tts?.setSpeechRate(s.speed.coerceIn(0.5f, 2.0f))
        val effectiveVolume = if (s.isMuted) 0f else s.narrationVolume.coerceIn(0f, 1f)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, effectiveVolume)
        }
        _state.value = s.copy(currentCaption = chunk, isSpeaking = true, isPaused = false)
        tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, params, "patmos_chunk_$index")
    }

    fun pause() {
        tts?.stop()
        _state.value = _state.value.copy(isSpeaking = false, isPaused = true, statusMessage = "Paused")
    }

    fun resume() {
        if (chunks.isNotEmpty() && _state.value.isPaused) {
            speakChunk(currentChunkIndex)
        } else if (pendingText.isNotEmpty()) {
            speak(pendingText, pendingLabel, onCompleteCallback)
        }
    }

    fun replay() {
        if (pendingText.isNotEmpty()) {
            speak(pendingText, pendingLabel, onCompleteCallback)
        }
    }

    fun stop() {
        tts?.stop()
        chunks = emptyList()
        currentChunkIndex = 0
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            currentCaption = "",
            statusMessage = "Stopped"
        )
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(speed = speed.coerceIn(0.5f, 2.0f))
        tts?.setSpeechRate(speed.coerceIn(0.5f, 2.0f))
    }

    fun setNarrationVolume(volume: Float) {
        _state.value = _state.value.copy(narrationVolume = volume.coerceIn(0f, 1f))
    }

    fun setAmbientVolume(volume: Float) {
        _state.value = _state.value.copy(ambientVolume = volume.coerceIn(0f, 1f))
    }

    fun setMuted(muted: Boolean) {
        _state.value = _state.value.copy(isMuted = muted)
        if (muted && _state.value.isSpeaking) {
            pause()
        }
    }

    private fun splitIntoChunks(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxLen) {
            var splitAt = remaining.lastIndexOf('.', maxLen)
            if (splitAt < maxLen / 2) splitAt = remaining.lastIndexOf(' ', maxLen)
            if (splitAt <= 0) splitAt = maxLen
            result.add(remaining.substring(0, splitAt + 1).trim())
            remaining = remaining.substring(splitAt + 1).trim()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
