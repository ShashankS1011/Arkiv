package com.example.arkiv.utils

object AiSummarizerHelper {

    fun generateSummary(text: String, maxSentences: Int = 3): String {
        val cleanText = text.replace(Regex("<[^>]*>"), "").trim()
        if (cleanText.isBlank()) return "No content available to summarize."

        val sentences = cleanText.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        if (sentences.isEmpty()) return cleanText

        val selected = sentences.take(maxSentences)
        return selected.joinToString("\n\n• ") { it.trim() }.let { "• $it" }
    }
}
