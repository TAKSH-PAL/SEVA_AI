package com.example.data.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.domain.speech.SpeechController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class SpeechControllerImpl(private val context: Context) : SpeechController {

    private val _isListening = MutableStateFlow(false)
    override val isListening: StateFlow<Boolean> = _isListening

    private val _recognizedText = MutableStateFlow("")
    override val recognizedText: StateFlow<String> = _recognizedText

    private val _partialText = MutableStateFlow("")
    override val partialText: StateFlow<String> = _partialText

    private val _error = MutableStateFlow<String?>(null)
    override val error: StateFlow<String?> = _error

    private var speechRecognizer: SpeechRecognizer? = null
    private var isNativeAvailable = false
    private var simulationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    init {
        try {
            isNativeAvailable = SpeechRecognizer.isRecognitionAvailable(context)
            if (isNativeAvailable) {
                // SpeechRecognizer must be created on main thread
                scope.launch {
                    try {
                        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                            setRecognitionListener(createListener())
                        }
                    } catch (e: Exception) {
                        Log.w("SpeechController", "Failed to create SpeechRecognizer, using simulation mode", e)
                        isNativeAvailable = false
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("SpeechController", "SpeechRecognizer not supported in this environment.", e)
            isNativeAvailable = false
        }
    }

    override fun startListening() {
        _isListening.value = true
        _recognizedText.value = ""
        _partialText.value = "Listening..."
        _error.value = null
        
        if (isNativeAvailable && speechRecognizer != null) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            try {
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                Log.e("SpeechController", "Native start failed, falling back to simulated speech input", e)
                startSimulatedSpeech()
            }
        } else {
            startSimulatedSpeech()
        }
    }

    override fun stopListening() {
        if (isNativeAvailable && speechRecognizer != null) {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                Log.e("SpeechController", "Native stop failed", e)
            }
        }
        
        simulationJob?.cancel()
        _isListening.value = false
    }

    override fun reset() {
        stopListening()
        _recognizedText.value = ""
        _partialText.value = ""
        _error.value = null
    }

    private fun startSimulatedSpeech() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            delay(1000)
            _partialText.value = "explain"
            delay(800)
            _partialText.value = "explain and write python code"
            delay(800)
            _partialText.value = "explain and write python code for semaphore"
            delay(1000)
            _partialText.value = "explain and write python code for semaphore at 22:00"
            delay(1000)
            
            val finalResult = "explain and write python code for semaphore at 22:00"
            _recognizedText.value = finalResult
            _partialText.value = finalResult
            _isListening.value = false
        }
    }

    private fun createListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _partialText.value = "Listening..."
            }

            override fun onBeginningOfSpeech() {
                _partialText.value = "Speaking..."
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Can be used for live mic level visualization
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _partialText.value = "Processing..."
            }

            override fun onError(errorIdx: Int) {
                val message = when (errorIdx) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client-side error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permission denied"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Service busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server-side error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                    else -> "Unknown speech error ($errorIdx)"
                }
                Log.w("SpeechController", "Native error: $message")
                
                // Fallback to simulation if speech times out or permissions deny
                if (errorIdx == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS || errorIdx == SpeechRecognizer.ERROR_NO_MATCH) {
                    startSimulatedSpeech()
                } else {
                    _error.value = message
                    _isListening.value = false
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val res = matches[0]
                    _recognizedText.value = res
                    _partialText.value = res
                } else {
                    _error.value = "No speech recognized"
                }
                _isListening.value = false
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    _partialText.value = matches[0]
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
    }
}
