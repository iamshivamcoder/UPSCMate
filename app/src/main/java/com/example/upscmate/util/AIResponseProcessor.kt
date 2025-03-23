package com.example.upscmate.util

import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import org.json.JSONException
import org.json.JSONObject
import timber.log.Timber

/**
 * Utility class for processing AI responses from Gemini
 */
object AIResponseProcessor {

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
        // First, extract the JSON part from the response
        val jsonString = extractJsonFromResponse(response)

        // Try using JSONObject directly for more robust parsing
        try {
            // Try to parse with JSONObject for more control
            val jsonObject = JSONObject(jsonString)
            val topic = if (jsonObject.has("topic")) {
                jsonObject.getString("topic")
            } else {
                // Extract topic from the prompt if available
                val topicRegex = ".*?for UPSC preparation on the topic: (.*?)\\."
                val topicMatch = topicRegex.toRegex().find(response)
                topicMatch?.groupValues?.get(1) ?: "UPSC Topic"
            }

            // Get the count and flashcards array
            val count = if (jsonObject.has("count")) jsonObject.getInt("count") else 0

            val flashcards = mutableListOf<AIFlashcard>()

            // Try to get the flashcards array
            if (jsonObject.has("flashcards")) {
                val cardsArray = jsonObject.getJSONArray("flashcards")
                for (i in 0 until cardsArray.length()) {
                    val card = cardsArray.getJSONObject(i)
                    if (card.has("front") && card.has("back")) {
                        flashcards.add(
                            AIFlashcard(
                                front = card.getString("front"),
                                back = card.getString("back"),
                                hint = if (card.has("hint")) card.getString("hint") else null
                            )
                        )
                    }
                }
            }

            // Create the flashcard set with what we've parsed
            return AIFlashcardSet(
                topic = topic,
                count = if (count > 0) count else flashcards.size,
                flashcards = flashcards
            )
        } catch (e: JSONException) {
            Timber.e(
                e,
                "Failed to parse flashcards with JSONObject, falling back to manual parsing"
            )

            // Try a very basic manual parsing for just getting the flashcards content
            try {
                // Look for patterns like {"front":"Question","back":"Answer"}
                val cardPattern =
                    """\{\\?"front\\?":\\?"([^"]+)\\?"\\?,\\?"back\\?":\\?"([^"]+)\\?"\\?(,\\?"hint\\?":\\?"([^"]+)\\?"\\?)?\\?\}""".toRegex()
                val matches = cardPattern.findAll(jsonString)

                val flashcards = matches.map { match ->
                    AIFlashcard(
                        front = match.groupValues[1],
                        back = match.groupValues[2],
                        hint = if (match.groupValues.size > 4 && match.groupValues[4].isNotEmpty()) match.groupValues[4] else null
                    )
                }.toList()

                if (flashcards.isNotEmpty()) {
                    val topicRegex = ".*?for UPSC preparation on the topic: (.*?)\\."
                    val topicMatch = topicRegex.toRegex().find(response)
                    val topic = topicMatch?.groupValues?.get(1) ?: "UPSC Topic"

                    return AIFlashcardSet(
                        topic = topic,
                        count = flashcards.size,
                        flashcards = flashcards
                    )
                }
            } catch (e2: Exception) {
                Timber.e(e2, "Failed final flashcard parsing attempt")
            }

            // If all parsing attempts fail, return null
            return null
        }
    }
}