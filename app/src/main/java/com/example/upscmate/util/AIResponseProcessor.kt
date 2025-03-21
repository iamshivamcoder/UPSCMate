package com.example.upscmate.util

import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import kotlinx.serialization.json.Json
import timber.log.Timber

/**
 * Utility class for processing AI responses from Gemini
 */
object AIResponseProcessor {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Extracts JSON from a text response that might contain explanatory text
     * @param response The text response from the AI
     * @return The extracted JSON string
     */
    fun extractJsonFromResponse(response: String): String {
        // Try to find JSON within the response
        val jsonStartIndex = response.indexOf("{")
        val jsonEndIndex = response.lastIndexOf("}")

        if (jsonStartIndex >= 0 && jsonEndIndex > jsonStartIndex) {
            return response.substring(jsonStartIndex, jsonEndIndex + 1)
        }

        return "{}"
    }

    /**
     * Parses a JSON response to get a set of AI flashcards
     * @param response The AI response containing flashcards in JSON format
     * @return Parsed AIFlashcardSet or null if parsing failed
     */
    fun parseFlashcardsFromResponse(response: String): AIFlashcardSet? {
        return try {
            val jsonString = extractJsonFromResponse(response)
            json.decodeFromString<AIFlashcardSet>(jsonString)
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse flashcards from AI response")
            null
        }
    }
}