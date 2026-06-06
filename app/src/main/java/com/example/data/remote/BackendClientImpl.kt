package com.example.data.remote

import android.util.Log
import com.example.domain.model.*
import com.example.domain.remote.BackendClient
import com.example.domain.repository.SettingsRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import okhttp3.*
import java.io.IOException
import java.util.concurrent.TimeUnit

class BackendClientImpl(
    private val settingsRepository: SettingsRepository
) : BackendClient {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val connectionState: Flow<ConnectionState> = _connectionState.asStateFlow()

    override suspend fun checkHealth(baseUrl: String): Boolean = withContext(Dispatchers.IO) {
        _connectionState.value = ConnectionState.CONNECTING
        val request = Request.Builder()
            .url("$baseUrl/health")
            .get()
            .build()
        try {
            httpClient.newCall(request).execute().use { response ->
                val ok = response.isSuccessful
                _connectionState.value = if (ok) ConnectionState.CONNECTED else ConnectionState.DISCONNECTED
                ok
            }
        } catch (e: Exception) {
            Log.e("BackendClient", "Health check failed for url: $baseUrl", e)
            _connectionState.value = ConnectionState.DISCONNECTED
            false
        }
    }

    override fun sendCommandStream(
        baseUrl: String,
        wsUrl: String,
        command: UserCommand
    ): Flow<StreamEvent> = flow {
        val settings = settingsRepository.getSettings()
        
        if (settings.isMockMode) {
            emitAll(runMockStream(command))
        } else {
            emitAll(runRealWebSocketStream(wsUrl, command))
        }
    }

    /**
     * Executes real WebSocket stream connection, sending the parsed user command
     * and forwarding streamed events from the server back to our state model.
     */
    private fun runRealWebSocketStream(wsUrl: String, command: UserCommand): Flow<StreamEvent> = callbackFlow {
        _connectionState.value = ConnectionState.CONNECTING
        
        val request = Request.Builder()
            .url(wsUrl)
            .build()

        val webSocketListener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _connectionState.value = ConnectionState.CONNECTED
                Log.d("BackendClient", "WebSocket connection opened")
                
                // Send command as JSON
                val adapter = moshi.adapter(UserCommand::class.java)
                try {
                    val jsonCmd = adapter.toJson(command)
                    webSocket.send(jsonCmd)
                    Log.d("BackendClient", "Sent Command JSON: $jsonCmd")
                } catch (e: Exception) {
                    trySend(
                        StreamEvent(
                            phase = AssistPhase.ERROR,
                            agents = emptyList(),
                            errorMessage = "Serialization failed: ${e.localizedMessage}"
                        )
                    )
                    close(e)
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d("BackendClient", "Received WS Message: $text")
                try {
                    // Try to parse event from server
                    val adapter = moshi.adapter(StreamEvent::class.java)
                    val event = adapter.fromJson(text)
                    if (event != null) {
                        trySend(event)
                    }
                } catch (e: Exception) {
                    // If parsing is direct result card
                    try {
                        val cardAdapter = moshi.adapter(ResultCard::class.java)
                        val card = cardAdapter.fromJson(text)
                        if (card != null) {
                            trySend(
                                StreamEvent(
                                    phase = AssistPhase.DONE,
                                    agents = emptyList(),
                                    result = card
                                )
                            )
                        }
                    } catch (inner: Exception) {
                        Log.e("BackendClient", "Failed to parse websocket message", inner)
                    }
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d("BackendClient", "WebSocket closing: $code / $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _connectionState.value = ConnectionState.DISCONNECTED
                Log.d("BackendClient", "WebSocket closed")
                close()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _connectionState.value = ConnectionState.DISCONNECTED
                Log.e("BackendClient", "WebSocket failure", t)
                trySend(
                    StreamEvent(
                        phase = AssistPhase.ERROR,
                        agents = emptyList(),
                        errorMessage = "Connection failed: ${t.localizedMessage ?: "Unknown network failure"}"
                    )
                )
                close(t)
            }
        }

        val ws = httpClient.newWebSocket(request, webSocketListener)
        
        awaitClose {
            ws.close(1000, "App closed screen flow")
        }
    }

    /**
     * Highly immersive simulation sequence showcasing cooperative multi-agent
     * progress, live chip transitions, and streaming result cards.
     */
    private fun runMockStream(command: UserCommand): Flow<StreamEvent> = flow {
        _connectionState.value = ConnectionState.CONNECTING
        delay(500)
        _connectionState.value = ConnectionState.CONNECTED

        // Initial agent setup in PENDING
        val agents = mutableListOf(
            AgentStatus(AgentType.SCOUT, "Scout (Sources)", AgentState.PENDING, "Waiting to search..."),
            AgentStatus(AgentType.PLANNER, "Planner (Tasks)", AgentState.PENDING, "Waiting to map out code..."),
            AgentStatus(AgentType.CODER, "Coder (Engine)", AgentState.PENDING, "Waiting to craft code..."),
            AgentStatus(AgentType.REVIEWER, "Reviewer (Quality)", AgentState.PENDING, "Waiting to compile..."),
            AgentStatus(AgentType.SCRIBE, "Scribe (Formatter)", AgentState.PENDING, "Waiting to write summary...")
        )

        // 1. Parsing Phase
        emit(StreamEvent(phase = AssistPhase.PARSING, agents = agents.toList()))
        delay(1000)

        // 2. Sending Phase
        emit(StreamEvent(phase = AssistPhase.SENDING, agents = agents.toList()))
        delay(800)

        // 3. Streaming / Agent Progress Phase
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))

        // --- Step A: Scout starts running ---
        updateAgent(agents, AgentType.SCOUT, AgentState.RUNNING, "Querying developer documents...")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))
        delay(1200)
        
        updateAgent(agents, AgentType.SCOUT, AgentState.DONE, "Found 3 reference directories, including standard OS lock APIs.")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))
        delay(600)

        // --- Step B: Planner starts running ---
        updateAgent(agents, AgentType.PLANNER, AgentState.RUNNING, "Synthesizing multi-threaded flowcharts...")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))
        delay(1400)
        
        updateAgent(agents, AgentType.PLANNER, AgentState.DONE, "Formulated structured approach. Target issue: deadlocks.")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))
        delay(600)

        // --- Step C: Coder starts running and streams partial text ---
        updateAgent(agents, AgentType.CODER, AgentState.RUNNING, "Writing secure code variables...")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList()))
        delay(1000)

        val fullExplanation = if (command.utterance.contains("semaphore", ignoreCase = true)) {
            "A Semaphore is a synchronization primitive used in concurrent programming to control access to a shared resource. It maintains an internal counter: acquiring decrements, releasing increments. If counter is 0, acquire blocks."
        } else {
            "I've processed your command: '${command.utterance}'. Here is the architectural guide for this requested topic. Let's analyze details under safe lock controls."
        }

        // Typewriter effect simulation for explanation
        val words = fullExplanation.split(" ")
        val typedBuilder = StringBuilder()
        for (i in 0 until words.size step 2) {
            val limit = if (i + 2 <= words.size) i + 2 else words.size
            typedBuilder.append(words.subList(i, limit).joinToString(" ")).append(" ")
            emit(
                StreamEvent(
                    phase = AssistPhase.STREAMING,
                    agents = agents.toList(),
                    partialExplanation = typedBuilder.toString().trim()
                )
            )
            delay(150)
        }

        updateAgent(agents, AgentType.CODER, AgentState.DONE, "Successfully coded high-concurrency loops.")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList(), partialExplanation = fullExplanation))
        delay(600)

        // --- Step D: Reviewer starts running ---
        updateAgent(agents, AgentType.REVIEWER, AgentState.RUNNING, "Validating locks and edge scenarios...")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList(), partialExplanation = fullExplanation))
        delay(1200)
        
        updateAgent(agents, AgentType.REVIEWER, AgentState.DONE, "Security checks complete. Thread integrity verified with 0 warnings.")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList(), partialExplanation = fullExplanation))
        delay(600)

        // --- Step E: Scribe starts running ---
        updateAgent(agents, AgentType.SCRIBE, AgentState.RUNNING, "Assembling resources, lists, and alarms...")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList(), partialExplanation = fullExplanation))
        delay(1000)
        
        updateAgent(agents, AgentType.SCRIBE, AgentState.DONE, "Documentation formatted cleanly in markdown.")
        emit(StreamEvent(phase = AssistPhase.STREAMING, agents = agents.toList(), partialExplanation = fullExplanation))
        delay(400)

        // 4. Finished Phase with Result Card
        val mockCode = if (command.intent.language.lowercase() == "python") {
            """import threading
import time

# Create a Semaphore with budget of 2
semaphore = threading.Semaphore(value=2)

def worker_task(thread_id):
    print(f"[*] Thread {thread_id} attempting to acquire semaphore...")
    with semaphore:
        print(f"[+] Thread {thread_id} acquired semaphore successfully.")
        # Perform sensitive critical section task
        time.sleep(1.5)
        print(f"[-] Thread {thread_id} releasing semaphore.")

# Spawn 3 competing worker threads
for i in range(3):
    threading.Thread(target=worker_task, args=(i,)).start()"""
        } else {
            """// Simple Kotlin Coroutine Semaphore access
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

val semaphore = Semaphore(permits = 2)

fun main() = runBlocking {
    repeat(3) { id ->
        launch {
            semaphore.withPermit {
                println("Worker \${'$'}{id} is working inside lock")
            }
        }
    }
}"""
        }

        val resultCard = ResultCard(
            explanation = fullExplanation,
            code = mockCode,
            language = command.intent.language,
            reminder = if (command.intent.tasks.contains(TaskType.REMIND)) {
                Reminder(
                    set = true,
                    at = command.intent.due.ifEmpty { "22:00" },
                    label = "Review research on locks: ${command.intent.topic}"
                )
            } else null,
            sources = listOf(
                "GeeksforGeeks Concurrency Handbooks",
                "Operating System Concepts (Galvin, 10th Ed)",
                "iQOO Concurrency Best Practices Guide"
            ),
            review = "Cooperative agents (Scout, Planner, Coder, Reviewer, Scribe) completed verification successfully. Integrity rating: 10/10."
        )

        emit(
            StreamEvent(
                phase = AssistPhase.DONE,
                agents = agents.toList(),
                result = resultCard
            )
        )
    }

    private fun updateAgent(
        list: MutableList<AgentStatus>,
        type: AgentType,
        state: AgentState,
        message: String
    ) {
        val index = list.indexOfFirst { it.type == type }
        if (index != -1) {
            val original = list[index]
            list[index] = original.copy(state = state, message = message)
        }
    }
}
