package com.example.domain.speech

import kotlinx.coroutines.flow.StateFlow

interface SpeechController {
    val isListening: StateFlow<Boolean>
    val recognizedText: StateFlow<String>
    val partialText: StateFlow<String>
    val error: StateFlow<String?>
    
    fun startListening()
    fun stopListening()
    fun reset()
}
