package com.example.domain.model

import java.util.UUID

enum class TaskType {
    EXPLAIN,
    CODE,
    REMIND
}

data class Reminder(
    val set: Boolean = false,
    val at: String = "",
    val label: String = ""
)

data class ResultCard(
    val id: String = UUID.randomUUID().toString(),
    val explanation: String = "",
    val code: String = "",
    val language: String = "",
    val reminder: Reminder? = null,
    val sources: List<String> = emptyList(),
    val review: String = ""
)

enum class AgentType {
    SCOUT,
    SCRIBE,
    CODER,
    PLANNER,
    REVIEWER
}

enum class AgentState {
    PENDING,
    RUNNING,
    DONE,
    ERROR
}

data class AgentStatus(
    val type: AgentType,
    val label: String,
    val state: AgentState,
    val message: String = ""
)

enum class ConnectionState {
    CONNECTED,
    CONNECTING,
    DISCONNECTED
}

enum class AssistPhase {
    IDLE,
    LISTENING,
    PARSING,
    SENDING,
    STREAMING,
    DONE,
    ERROR
}

data class StreamEvent(
    val phase: AssistPhase,
    val agents: List<AgentStatus>,
    val partialExplanation: String = "",
    val result: ResultCard? = null,
    val errorMessage: String = ""
)

// Intent parsing results
data class ParsedIntent(
    val tasks: List<TaskType> = emptyList(),
    val topic: String = "",
    val due: String = "",
    val language: String = ""
)

data class UserCommand(
    val utterance: String,
    val intent: ParsedIntent
)
