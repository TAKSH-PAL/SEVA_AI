package com.example.domain.intent

import com.example.domain.model.ParsedIntent

interface IntentParser {
    fun parse(utterance: String): ParsedIntent
}
