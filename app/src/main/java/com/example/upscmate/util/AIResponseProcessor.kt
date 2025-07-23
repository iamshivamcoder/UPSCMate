package com.example.upscmate.util

import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import org.json.JSONException
import org.json.JSONObject
import timber.log.Timber

// List of terms and phrases that indicate complexity for UPSC-related content
private val COMPLEXITY_INDICATORS = listOf(
    "comprehensive analysis", "explain in detail", "complex relationship", "critically analyze",
    "implementation challenges", "underlying principles", "evaluate the significance",
    "constitutional amendment", "controversial", "supreme court", "strategic importance",
    "complex interactions", "examine the implications", "conceptual framework", "international relations",
    "domestic policy", "global context", "historical perspective", "theoretical framework",
    "philosophical foundation", "policy formulation"
)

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
        // Try to find JSON within the response using regex pattern for better accuracy
        val jsonPattern = "\\{(?:[^{}]|(?:\\{[^{}]*\\}))*\\}"
        val regex = Regex(jsonPattern)
        val matchResult = regex.find(response)
        
        return matchResult?.value ?: "{}"
    }
    
    /**
     * Analyzes card content to determine appropriate difficulty
     * @param front Question text
     * @param back Answer text
     * @return Estimated difficulty level as a string: "EASY", "MEDIUM", or "HARD"
     */
    private fun analyzeDifficulty(front: String, back: String): String {
        // Combine front and back for analysis
        val content = "$front $back".lowercase()
        
        // Check for advanced terms or phrases that indicate complexity
        val numComplexTerms = COMPLEXITY_INDICATORS.count { content.contains(it) }
        
        // Check for specific indicators of difficulty
        val contentLength = content.length
        val numCommas = content.count { it == ',' }
        
        // Look for year dates (indicators of factual knowledge)
        val hasYears = Regex("\\d{4}").containsMatchIn(content)
        
        // Various factors that affect difficulty
        return when {
            contentLength > 500 && numComplexTerms > 2 -> "HARD"
            contentLength > 350 || numComplexTerms > 1 || numCommas > 5 -> "MEDIUM"
            hasYears && contentLength > 250 -> "MEDIUM" 
            else -> "EASY"
        }
    }
    
    /**
     * Extracts key concepts from flashcard content for highlighting
     * @param front Question text
     * @param back Answer text
     * @return List of key terms/concepts worth highlighting
     */
    private fun extractKeywords(front: String, back: String): List<String> {
        val combinedText = "$front $back"
        val keywords = mutableSetOf<String>()
        
        // Common UPSC-relevant terms and concepts that are significant
        val importantPatterns = listOf(
            Regex("(?i)Article\\s+\\d+"),                     // Constitutional articles
            Regex("(?i)Amendment\\s+\\d+"),                   // Constitutional amendments
            Regex("(?i)(Act|Bill)\\s+of\\s+\\d{4}"),          // Legislative acts
            Regex("(?i)(\\w+)\\s+Commission"),                // Various commissions
            Regex("(?i)(\\w+)\\s+Committee"),                 // Various committees
            Regex("(?i)(\\w+)\\s+Treaty"),                    // International treaties
            Regex("(?i)(\\w+)\\s+Convention"),                // International conventions
            Regex("(?i)(\\w+)\\s+Summit"),                    // International summits
            Regex("(?i)(\\w+)\\s+Mission"),                   // Government missions
            Regex("\\d{4}(-\\d{4})?"),                        // Years or year ranges
            Regex("(?i)([A-Z][a-z]+\\s){1,3}[A-Z][a-z]+")     // Proper nouns (people, places)
        )
        
        // Find matches for each pattern
        importantPatterns.forEach { pattern ->
            pattern.findAll(combinedText).forEach { match ->
                val keyword = match.value.trim()
                if (keyword.length > 3) { // Skip very short matches
                    keywords.add(keyword)
                }
            }
        }
        
        // Also add any items in quotes as they're likely important concepts
        val quotedText = Regex("\"([^\"]+)\"").findAll(combinedText)
        quotedText.forEach { match ->
            val keyword = match.groupValues[1].trim()
            if (keyword.length > 3) {
                keywords.add(keyword)
            }
        }
        
        return keywords.take(5).toList() // Limit to 5 most important keywords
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
                        val front = card.getString("front")
                        val back = card.getString("back")
                        val hint = if (card.has("hint")) card.getString("hint") else null
                        
                        // Determine difficulty and extract keywords
                        val difficulty = if (card.has("difficulty")) {
                            card.getString("difficulty")
                        } else {
                            analyzeDifficulty(front, back)
                        }
                        
                        val keywords = if (card.has("keywords")) {
                            val keywordsArray = card.getJSONArray("keywords")
                            val keywordsList = mutableListOf<String>()
                            for (j in 0 until keywordsArray.length()) {
                                keywordsList.add(keywordsArray.getString(j))
                            }
                            keywordsList
                        } else {
                            extractKeywords(front, back)
                        }
                        
                        flashcards.add(
                            AIFlashcard(
                                front = front,
                                back = back,
                                hint = hint,
                                aiDifficulty = difficulty,
                                keywords = keywords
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
                    val front = match.groupValues[1]
                    val back = match.groupValues[2]
                    val hint = if (match.groupValues.size > 4 && match.groupValues[4].isNotEmpty()) 
                        match.groupValues[4] 
                    else 
                        null
                    
                    // Analyze content and extract difficulty and keywords
                    val difficulty = analyzeDifficulty(front, back)
                    val keywords = extractKeywords(front, back)
                    
                    AIFlashcard(
                        front = front,
                        back = back,
                        hint = hint,
                        aiDifficulty = difficulty,
                        keywords = keywords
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