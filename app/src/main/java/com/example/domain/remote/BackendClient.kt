package com.example.domain.remote

import com.example.domain.model.ConnectionState
import com.example.domain.model.StreamEvent
import com.example.domain.model.UserCommand
import kotlinx.coroutines.flow.Flow

interface BackendClient {
    /**
     * Hot terminal flow showing the current networking state.
     */
    val connectionState: Flow<ConnectionState>

    /**
     * Checks if the backend is online (GET /health).
     */
    suspend fun checkHealth(baseUrl: String): Boolean

    /**
     * Sends a command and streams progressive updates back (Scout, Scribe, Coder, etc. and results).
     * Works uniformly across simulated/mock mode or real active WebSockets.
     */
    fun sendCommandStream(
        baseUrl: String,
        wsUrl: String,
        command: UserCommand
    ): Flow<StreamEvent>
}
