package com.mathra.keyboard

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceTypingStatus {
    IDLE,
    PERMISSION_REQUIRED,
    UNAVAILABLE,
    LISTENING,
    PROCESSING,
    ERROR
}

data class VoiceTypingState(
    val status: VoiceTypingStatus = VoiceTypingStatus.IDLE,
    val recognizedText: String = "",
    val partialText: String = "",
    val errorMessage: String? = null,
    val language: VoiceLanguage = VoiceLanguage.ENGLISH
)

/**
 * Explicit, user-triggered Android SpeechRecognizer controller for English (en-US)
 * and Sinhala (si-LK). Never runs in the background and cleanly destroys resources
 * whenever the keyboard hides.
 */
class VoiceTypingController(private val context: Context) {

    private val _state = MutableStateFlow(VoiceTypingState())
    val state: StateFlow<VoiceTypingState> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null

    fun hasMicPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isAvailable(): Boolean = runCatching {
        SpeechRecognizer.isRecognitionAvailable(context)
    }.getOrDefault(false)

    fun setLanguage(language: VoiceLanguage) {
        _state.value = _state.value.copy(language = language, errorMessage = null)
    }

    fun clearPreview() {
        _state.value = _state.value.copy(recognizedText = "", partialText = "", errorMessage = null)
    }

    fun startListening(language: VoiceLanguage = _state.value.language) {
        if (!hasMicPermission()) {
            _state.value = _state.value.copy(
                status = VoiceTypingStatus.PERMISSION_REQUIRED,
                language = language,
                errorMessage = "Microphone permission is required for voice typing."
            )
            return
        }
        if (!isAvailable()) {
            _state.value = _state.value.copy(
                status = VoiceTypingStatus.UNAVAILABLE,
                language = language,
                errorMessage = "Speech recognition service is not available on this device."
            )
            return
        }

        stopListening()
        _state.value = VoiceTypingState(
            status = VoiceTypingStatus.LISTENING,
            language = language
        )

        runCatching {
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(status = VoiceTypingStatus.LISTENING, errorMessage = null)
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(status = VoiceTypingStatus.PROCESSING)
                }

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Try speaking again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error. Online speech recognition may be unavailable."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission denied."
                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Selected language (${language.label}) is not installed on this device."
                        else -> "Voice typing stopped (code $error)."
                    }
                    _state.value = _state.value.copy(
                        status = VoiceTypingStatus.ERROR,
                        partialText = "",
                        errorMessage = message
                    )
                }

                override fun onResults(results: Bundle?) {
                    val best = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    _state.value = _state.value.copy(
                        status = VoiceTypingStatus.IDLE,
                        recognizedText = best,
                        partialText = "",
                        errorMessage = if (best.isEmpty()) "No speech recognized." else null
                    )
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotEmpty()) {
                        _state.value = _state.value.copy(partialText = partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            recognizer = sr

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.tag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            sr.startListening(intent)
        }.onFailure { ex ->
            _state.value = _state.value.copy(
                status = VoiceTypingStatus.ERROR,
                errorMessage = ex.message ?: "Could not start voice typing."
            )
        }
    }

    fun stopListening() {
        runCatching {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        }
        recognizer = null
        if (_state.value.status == VoiceTypingStatus.LISTENING ||
            _state.value.status == VoiceTypingStatus.PROCESSING
        ) {
            _state.value = _state.value.copy(status = VoiceTypingStatus.IDLE, partialText = "")
        }
    }

    fun destroy() {
        stopListening()
    }
}
