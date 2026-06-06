package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.intent.IntentParser
import com.example.domain.model.*
import com.example.domain.reminder.ReminderScheduler
import com.example.domain.remote.BackendClient
import com.example.domain.repository.SettingsRepository
import com.example.domain.speech.SpeechController
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val settingsRepository: SettingsRepository,
    private val backendClient: BackendClient,
    private val speechController: SpeechController,
    private val intentParser: IntentParser,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    // Exposure of connection status
    val connectionState = backendClient.connectionState

    // Exposure of system settings
    private val _settingsState = MutableStateFlow(AppSettings())
    val settingsState: StateFlow<AppSettings> = _settingsState.asStateFlow()

    // Screen Phases & Results UI flows
    private val _phase = MutableStateFlow(AssistPhase.IDLE)
    val phase: StateFlow<AssistPhase> = _phase.asStateFlow()

    private val _agents = MutableStateFlow<List<AgentStatus>>(emptyList())
    val agents: StateFlow<List<AgentStatus>> = _agents.asStateFlow()

    private val _partialExplanation = MutableStateFlow("")
    val partialExplanation: StateFlow<String> = _partialExplanation.asStateFlow()

    private val _resultCard = MutableStateFlow<ResultCard?>(null)
    val resultCard: StateFlow<ResultCard?> = _resultCard.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()

    // Typed text state
    private val _typedQuery = MutableStateFlow("")
    val typedQuery: StateFlow<String> = _typedQuery.asStateFlow()

    // Speech UI mappings
    val isListening = speechController.isListening
    val speechPartial = speechController.partialText
    val speechError = speechController.error

    // Connection testing helpers
    private val _connectionTestActive = MutableStateFlow(false)
    val connectionTestActive: StateFlow<Boolean> = _connectionTestActive.asStateFlow()

    private val _connectionTestResult = MutableStateFlow<Boolean?>(null) // true = success, false = failure, null = idle
    val connectionTestResult: StateFlow<Boolean?> = _connectionTestResult.asStateFlow()

    private var streamingJob: Job? = null

    init {
        // Live stream local configurations
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                _settingsState.value = settings
            }
        }

        // Handle completed speech transcripts
        viewModelScope.launch {
            speechController.recognizedText.collect { text ->
                if (text.isNotEmpty() && _phase.value == AssistPhase.LISTENING) {
                    _typedQuery.value = text
                    executeCommand(text)
                }
            }
        }
    }

    fun updateTypedQuery(query: String) {
        _typedQuery.value = query
    }

    /**
     * Settings Update Actions
     */
    fun saveSettings(newSettings: AppSettings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(newSettings)
        }
    }

    /**
     * Executes testing GET health-check to laptop backend IP
     */
    fun testConnection() {
        val settings = _settingsState.value
        viewModelScope.launch {
            _connectionTestActive.value = true
            _connectionTestResult.value = null
            val success = backendClient.checkHealth(settings.baseUrl)
            _connectionTestResult.value = success
            _connectionTestActive.value = false
        }
    }

    fun resetConnectionTestResult() {
        _connectionTestResult.value = null
    }

    /**
     * Voice Input triggers
     */
    fun toggleVoiceListening() {
        if (isListening.value) {
            speechController.stopListening()
            _phase.value = AssistPhase.IDLE
        } else {
            _phase.value = AssistPhase.LISTENING
            speechController.startListening()
        }
    }

    fun cancelListening() {
        speechController.stopListening()
        _phase.value = AssistPhase.IDLE
    }

    /**
     * Reset complete workflow state to idle
     */
    fun resetToIdle() {
        streamingJob?.cancel()
        speechController.reset()
        _phase.value = AssistPhase.IDLE
        _agents.value = emptyList()
        _partialExplanation.value = ""
        _resultCard.value = null
        _errorMessage.value = ""
    }

    /**
     * Starts assistant thread execution
     */
    fun executeCommand(rawUtterance: String) {
        if (rawUtterance.trim().isEmpty()) return
        
        streamingJob?.cancel()
        streamingJob = viewModelScope.launch {
            try {
                _phase.value = AssistPhase.PARSING
                _errorMessage.value = ""
                _resultCard.value = null
                _partialExplanation.value = ""
                
                // Parse local vs delegate
                val settings = _settingsState.value
                val intent = if (settings.isOnDeviceParsing) {
                    intentParser.parse(rawUtterance)
                } else {
                    // Fallback stub default with tasks matching utterance keywords
                    intentParser.parse(rawUtterance)
                }

                val command = UserCommand(rawUtterance, intent)

                // Trigger network/simulation stream
                backendClient.sendCommandStream(
                    baseUrl = settings.baseUrl,
                    wsUrl = settings.wsUrl,
                    command = command
                ).collect { event ->
                    _phase.value = event.phase
                    if (event.agents.isNotEmpty()) {
                        _agents.value = event.agents
                    }
                    if (event.partialExplanation.isNotEmpty()) {
                        _partialExplanation.value = event.partialExplanation
                    }
                    if (event.phase == AssistPhase.DONE && event.result != null) {
                        _resultCard.value = event.result
                        
                        // If auto-remind is configured, register the alarm immediately!
                        val card = event.result
                        if (card.reminder != null && card.reminder.set) {
                            reminderScheduler.schedule(card.reminder.at, card.reminder.label)
                        }
                    }
                    if (event.phase == AssistPhase.ERROR) {
                        _errorMessage.value = event.errorMessage
                    }
                }
            } catch (e: Exception) {
                _phase.value = AssistPhase.ERROR
                _errorMessage.value = "App processing exception: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun triggerManualReminder(time: String, label: String) {
        reminderScheduler.schedule(time, label)
    }
}
