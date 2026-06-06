package com.example.data.intent

import com.example.domain.intent.IntentParser
import com.example.domain.model.ParsedIntent
import com.example.domain.model.TaskType
import java.util.Locale

class IntentParserImpl : IntentParser {
    override fun parse(utterance: String): ParsedIntent {
        val lower = utterance.lowercase(Locale.ROOT)
        val tasks = mutableListOf<TaskType>()
        
        // 1. Identify tasks
        if (lower.contains("explain") || lower.contains("what is") || lower.contains("why") || lower.contains("how does")) {
            tasks.add(TaskType.EXPLAIN)
        }
        if (lower.contains("code") || lower.contains("program") || lower.contains("write") || lower.contains("implement")) {
            tasks.add(TaskType.CODE)
        }
        if (lower.contains("remind") || lower.contains("reminder") || lower.contains("alert") || lower.contains("schedule")) {
            tasks.add(TaskType.REMIND)
        }
        
        // Default to EXPLAIN if no tasks recognized
        if (tasks.isEmpty()) {
            tasks.add(TaskType.EXPLAIN)
        }

        // 2. Identify Programming Language
        var language = "kotlin"
        if (lower.contains("python")) {
            language = "python"
        } else if (lower.contains("javascript") || lower.contains("js")) {
            language = "javascript"
        } else if (lower.contains("java")) {
            language = "java"
        } else if (lower.contains("c++") || lower.contains("cpp")) {
            language = "cpp"
        } else if (lower.contains("swift")) {
            language = "swift"
        }

        // 3. Extract Topic
        var topic = "General Query"
        val topicsToMatch = listOf("semaphore", "deadlock", "coroutine", "database", "binary search", "recursion", "rest api")
        for (t in topicsToMatch) {
            if (lower.contains(t)) {
                topic = t.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                break
            }
        }
        
        // Dynamic fallback extraction
        if (topic == "General Query") {
            val keyphrases = listOf("explain", "what is", "about", "for")
            for (kp in keyphrases) {
                if (lower.contains(kp)) {
                    val index = lower.indexOf(kp) + kp.length
                    val rest = lower.substring(index).trim()
                    if (rest.isNotEmpty()) {
                        val words = rest.split("\\s+".toRegex()).take(3)
                        topic = words.joinToString(" ").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                        break
                    }
                }
            }
        }

        // 4. Extract Due / At
        // Match expressions like "at 22:00", "at 10:00", "at 9 PM"
        var due = "22:00"
        val timeRegex = "(\\d{1,2}:\\d{2})".toRegex()
        val matchResult = timeRegex.find(lower)
        if (matchResult != null) {
            due = matchResult.value
        } else if (lower.contains("pm")) {
            // Find numbers before pm
            val pmRegex = "(\\d{1,2})\\s*pm".toRegex()
            pmRegex.find(lower)?.let {
                val hour = it.groupValues[1].toInt()
                due = "${hour + 12}:00"
            }
        } else if (lower.contains("am")) {
            val amRegex = "(\\d{1,2})\\s*am".toRegex()
            amRegex.find(lower)?.let {
                val hour = it.groupValues[1].toInt()
                due = String.format(Locale.ROOT, "%02d:00", hour)
            }
        }

        return ParsedIntent(
            tasks = tasks,
            topic = topic,
            due = due,
            language = language
        )
    }
}
