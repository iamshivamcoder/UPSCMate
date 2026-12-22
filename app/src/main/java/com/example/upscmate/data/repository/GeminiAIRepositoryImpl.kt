package com.example.upscmate.data.repository

import android.content.Context
import com.example.upscmate.data.model.Result
import com.example.upscmate.domain.repository.AIRepository
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import timber.log.Timber
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import com.example.upscmate.util.AnalyticsManager

/**
 * Implementation of AIRepository using Google's Gemini 2.0 Flash API
 * This model offers a free tier with good performance for text generation tasks
 * and is suitable for summarization, Q&A, and mind mapping features.
 */
@Singleton
class GeminiAIRepositoryImpl @Inject constructor(
    private val context: Context,
    private val apiKey: String,
    private val analyticsManager: AnalyticsManager? = null
) : AIRepository {

    // Create the model with Gemini 2.0 Flash
    private val geminiModel by lazy {
        check(apiKey.isNotBlank()) {
            "AI service is not configured. Set GEMINI_API_KEY or route requests through a backend proxy."
        }
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = apiKey
        )
    }

    // Create a chat model for conversation history
    private val chatModel by lazy {
        check(apiKey.isNotBlank()) {
            "AI service is not configured. Set GEMINI_API_KEY or route requests through a backend proxy."
        }
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = apiKey
        ).startChat()
    }

    /**
     * Checks if an exception indicates API quota has been exceeded
     */
    private fun isQuotaExceededError(e: Exception): Boolean {
        analyticsManager?.logEvent("gemini_quota_exceeded", null)
        val message = e.message?.lowercase() ?: return false
        return message.contains("quota") ||
                message.contains("rate limit") ||
                message.contains("429") ||
                message.contains("exceeded") ||
                message.contains("resource exhausted") ||
                message.contains("too many requests")
    }

    /**
     * Creates a user-friendly error for quota exceeded situations
     */
    private fun createQuotaExceededError(): Result<String> {
        return Result.Error(
            Exception("AI features are temporarily unavailable. The app has reached its daily API limit. Please try again later or tomorrow.")
        )
    }

    /**
     * Handles exceptions and returns appropriate Result, with special handling for quota errors
     */
    private fun handleAIException(e: Exception, operation: String): Result<String> {
        Timber.Forest.e(e, "AI operation failed: $operation")
        if (e.message?.contains("timeout", ignoreCase = true) == true) {
            analyticsManager?.logEvent("gemini_timeout", mapOf("operation" to operation))
        } else if (!isQuotaExceededError(e)) {
            analyticsManager?.logEvent("gemini_api_error", mapOf(
                "operation" to operation,
                "error_message" to (e.message ?: "Unknown")
            ))
        }

        return if (isQuotaExceededError(e)) {
            createQuotaExceededError()
        } else {
            Result.Error(e)
        }
    }

    override suspend fun searchWithAI(query: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = """
            You are an AI assistant for UPSC (Union Public Service Commission) exam preparation.
            Provide accurate, comprehensive information about: $query
            
            Focus on information relevant to UPSC Civil Services Examination, including:
            - Key concepts, definitions, and principles
            - Important historical events and dates
            - Relevant people and their contributions
            - Current affairs aspects if applicable
            - Important facts and figures
            - Analysis from prelims and mains perspective
            
            Format your response in a clear, structured way with headings and bullet points where appropriate.
            Include information that would be helpful for both Prelims MCQs and Mains descriptive answers.
            
            IMPORTANT: Do not include any citations, sources, or footnotes in your response.
            """

            val response = geminiModel.generateContent(systemPrompt)
            return@withContext Result.Success(response.text ?: "No response generated")
        } catch (e: Exception) {
            // Check if this is a quota error first
            if (isQuotaExceededError(e)) {
                return@withContext createQuotaExceededError()
            }

            Timber.Forest.e(e, "Error searching with AI: $query")

            // Fallback with a simpler prompt if any error occurs
            try {
                Timber.Forest.d("Trying fallback method for search")
                val fallbackPrompt =
                    "You are a UPSC exam coach. Provide concise, factual information about: $query. Do not include citations or references."

                val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                return@withContext Result.Success(fallbackResponse.text ?: "No response available")
            } catch (fallbackError: Exception) {
                Timber.Forest.e(fallbackError, "Fallback search also failed: $query")
                return@withContext handleAIException(fallbackError, "searchWithAI: $query")
            }
        }
    }

    override suspend fun askUPSCQuestion(question: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val systemPrompt = "You are an expert UPSC coach. " +
                        "Answer this question with accurate and useful information for UPSC preparation: $question. " +
                        "Provide thorough information that would be found in standard UPSC study material. " +
                        "Include relevant facts, dates, and concepts that would be important for both prelims and mains exams." +
                        "IMPORTANT: Do not include citations, sources, or references in your response."

                val response = geminiModel.generateContent(systemPrompt)
                return@withContext Result.Success(response.text ?: "No response generated")
            } catch (e: Exception) {
                // Check if this is a quota error first
                if (isQuotaExceededError(e)) {
                    return@withContext createQuotaExceededError()
                }

                Timber.Forest.e(e, "Error asking UPSC question: $question")

                // Fallback with a simpler prompt if any error occurs
                try {
                    Timber.Forest.d("Trying fallback method for question")
                    val fallbackPrompt =
                        "You are a UPSC exam coach. Provide concise, factual information about: $question. Do not include citations or references."

                    val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                    return@withContext Result.Success(
                        fallbackResponse.text ?: "No response available"
                    )
                } catch (fallbackError: Exception) {
                    Timber.Forest.e(fallbackError, "Fallback question also failed: $question")
                    return@withContext handleAIException(fallbackError, "askUPSCQuestion: $question")
                }
            }
        }

    override suspend fun generateStudyNotes(topic: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val systemPrompt = "Generate comprehensive UPSC study notes on: $topic. " +
                        "Include key concepts, important facts, significant dates or events, and potential " +
                        "exam questions. Format the content with appropriate headings and bullet points for better readability. " +
                        "Focus on content that would be relevant for both prelims and mains examination."

                val response = geminiModel.generateContent(systemPrompt)
                return@withContext Result.Success(response.text ?: "No study notes generated")
            } catch (e: Exception) {
                // Check if this is a quota error first
                if (isQuotaExceededError(e)) {
                    return@withContext createQuotaExceededError()
                }

                Timber.Forest.e(e, "Error generating study notes: $topic")

                // Fallback with a simpler prompt if any error occurs
                try {
                    Timber.Forest.d("Trying fallback method for study notes")
                    val fallbackPrompt =
                        "You are a UPSC exam coach. Provide concise, factual information about: $topic. Do not include citations or references."

                    val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                    return@withContext Result.Success(
                        fallbackResponse.text ?: "No response available"
                    )
                } catch (fallbackError: Exception) {
                    Timber.Forest.e(fallbackError, "Fallback study notes also failed: $topic")
                    return@withContext handleAIException(fallbackError, "generateStudyNotes: $topic")
                }
            }
        }

    override fun streamAIResponse(query: String): Flow<Result<String>> = flow {
        val systemPrompt = "You are an AI assistant for UPSC exam preparation. " +
                "Provide information about: $query. Focus on UPSC relevant information."

        try {
            val response = geminiModel.generateContent(systemPrompt)
            emit(Result.Success(response.text ?: ""))
        } catch (e: Exception) {
            Timber.Forest.e(e, "Error in AI stream: $query")
            emit(if (isQuotaExceededError(e)) createQuotaExceededError() else Result.Error(e))
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun generateFlashcards(topic: String, count: Int): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                // Start with a very simple prompt that's less likely to trigger citations
                val systemPrompt = """
                Generate $count flashcards for UPSC preparation on the topic: $topic.
                
                Each flashcard should have a question on the front and a concise answer on the back.
                
                IMPORTANT: Return ONLY the following JSON structure with no additional text, citations, or explanations:
                
                {
                  "flashcards": [
                    {"front": "Question 1", "back": "Answer 1"},
                    {"front": "Question 2", "back": "Answer 2"}
                  ]
                }
                
                DO NOT include citations, sources, or any metadata. Respond ONLY with the JSON.
            """.trimIndent()

                try {
                    // Use the standard model with the simplified prompt
                    val response = geminiModel.generateContent(systemPrompt)
                    val responseText = response.text?.trim() ?: "No flashcards generated"

                    // Check if the response appears to be JSON
                    if (responseText.startsWith("{") && responseText.endsWith("}")) {
                        // If not proper JSON, try to extract it using regex
                        val jsonPattern = """\{(?:.|\n)*\}""".toRegex(RegexOption.DOT_MATCHES_ALL)
                        val jsonMatch = jsonPattern.find(responseText)
                        val jsonText = jsonMatch?.value ?: responseText

                        // Format the response to ensure it works with our parser
                        val formattedResponse = """
                            {
                              "flashcards": ${jsonText.substringAfter("\"flashcards\":").trim()}
                            }
                        """.trimIndent()

                        return@withContext Result.Success(formattedResponse)
                    } else {
                        // If not proper JSON, try to extract it using regex
                        val jsonPattern = """\{(?:.|\n)*\}""".toRegex(RegexOption.DOT_MATCHES_ALL)
                        val jsonMatch = jsonPattern.find(responseText)
                        val jsonText = jsonMatch?.value ?: responseText

                        // Format the response to ensure it works with our parser
                        val formattedResponse = """
                            {
                              "flashcards": ${jsonText.substringAfter("\"flashcards\":").trim()}
                            }
                        """.trimIndent()

                        return@withContext Result.Success(formattedResponse)
                    }
                } catch (e: Exception) {
                    Timber.Forest.w(e, "Error generating flashcards, trying with fallback prompt")

                    // If that fails, try an even simpler approach
                    try {
                        val fallbackPrompt = """
                            Generate exactly $count flashcards about $topic for UPSC exam preparation.
                            Structure each flashcard with a 'front' containing a question and a 'back' containing the answer.
                            Format as valid JSON ONLY - no explanations, citations or other text.
                        """.trimIndent()

                        val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                        return@withContext Result.Success(
                            fallbackResponse.text ?: "No flashcards generated"
                        )
                    } catch (e2: Exception) {
                        Timber.Forest.e(e2, "All attempts to generate flashcards failed")
                        return@withContext handleAIException(e2, "generateFlashcards: $topic")
                    }
                }
            } catch (e: Exception) {
                Timber.Forest.e(e, "Unexpected error generating flashcards: $topic")
                return@withContext handleAIException(e, "generateFlashcards: $topic")
            }
        }

    override suspend fun getSyllabusRecommendations(
        completedTopics: List<String>,
        upcomingTopics: List<String>,
        examDate: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val completedList = completedTopics.joinToString("\n- ", prefix = "- ")
            val upcomingList = upcomingTopics.joinToString("\n- ", prefix = "- ")
            val examDateInfo =
                examDate?.let { "The exam is scheduled for: $it" } ?: "Exam date is not specified."

            val systemPrompt = """
                As a UPSC exam coach, analyze the student's current progress and provide personalized recommendations.
                
                COMPLETED TOPICS:
                $completedList
                
                UPCOMING TOPICS:
                $upcomingList
                
                $examDateInfo
                
                Please provide:
                1. Analysis of current progress (areas of strength based on completed topics)
                2. Recommended next 3-5 topics to study with reasoning
                3. Study strategy suggestions based on the current progress and exam timeline
                4. Any topic connections or insights that might help with better retention
                
                Format your response in a clear, structured way that's easy to understand and follow.
                Focus on providing strategic guidance rather than just content knowledge.
            """.trimIndent()

            val response = geminiModel.generateContent(systemPrompt)
            return@withContext Result.Success(response.text ?: "No recommendations generated")
        } catch (e: Exception) {
            // Check if this is a quota error first
            if (isQuotaExceededError(e)) {
                return@withContext createQuotaExceededError()
            }

            Timber.Forest.e(e, "Error generating syllabus recommendations")

            // Fallback with a simpler prompt if any error occurs
            try {
                Timber.Forest.d("Trying fallback method for syllabus recommendations")
                val fallbackPrompt =
                    "You are a UPSC exam coach. Provide concise, factual information about the student's progress and recommendations. Do not include citations or references."

                val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                return@withContext Result.Success(fallbackResponse.text ?: "No response available")
            } catch (fallbackError: Exception) {
                Timber.Forest.e(fallbackError, "Fallback syllabus recommendations also failed")
                return@withContext handleAIException(fallbackError, "getSyllabusRecommendations")
            }
        }
    }

    override suspend fun generateMindMapFromText(
        text: String,
        options: Map<String, Any>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val maxDepth = options["maxDepth"] as? Int ?: 4
            val maxNodesPerLevel = options["maxNodesPerLevel"] as? Int ?: 7
            val summarizeText = options["summarize"] as? Boolean ?: true
            val isFlowchart = options["isFlowchart"] as? Boolean ?: false

            val systemPrompt = if (isFlowchart) {
                """
                Analyze the following text and create a flowchart structure showing the sequence of events, 
                processes, or relationships between concepts.
                
                Follow these guidelines:
                1. Identify the main process flow or logical sequence
                2. Create a clear start and end point
                3. Use decision points where appropriate (if/then branches)
                4. Use concise language (5-7 words max per node)
                5. Extract important relationships, cause-effect chains, and processes
                6. Limit to $maxNodesPerLevel nodes per branch
                7. Limit hierarchy depth to $maxDepth levels
                8. ${if (summarizeText) "Summarize lengthy paragraphs into concise, structured points" else "Preserve important details from the text"}
                
                IMPORTANT: Return ONLY a valid JSON object with this exact structure:
                {
                  "content": "Main Process",
                  "children": [
                    {
                      "content": "Step 1",
                      "children": [
                        { 
                          "content": "Substep 1A",
                          "children": [] 
                        },
                        { 
                          "content": "Substep 1B",
                          "children": [] 
                        }
                      ]
                    },
                    {
                      "content": "Step 2",
                      "children": []
                    }
                  ]
                }
                
                Text to analyze:
                $text
                """
            } else {
                """
                Analyze the following text and create a hierarchical mind map structure extracting key topics, subtopics, and concepts.
                
                Follow these guidelines:
                1. Identify the main topics/concepts (limit to 1-2 main nodes)
                2. Create logical branches and sub-branches organizing information hierarchically
                3. Use concise language (5-7 words max per node) 
                4. Extract important facts, dates, relationships, and concepts
                5. Group related information together
                6. Create a maximum of $maxNodesPerLevel nodes per level
                7. Limit hierarchy depth to $maxDepth levels
                8. ${if (summarizeText) "Summarize lengthy paragraphs into concise, structured points" else "Preserve important details from the text"}
                
                IMPORTANT: Return ONLY a valid JSON object with this exact structure:
                {
                  "content": "Main Topic",
                  "children": [
                    {
                      "content": "Subtopic 1",
                      "children": [
                        { 
                          "content": "Point 1",
                          "children": [] 
                        },
                        { 
                          "content": "Point 2",
                          "children": [] 
                        }
                      ]
                    },
                    {
                      "content": "Subtopic 2",
                      "children": []
                    }
                  ]
                }
                
                Text to analyze:
                $text
                """
            }

            val response = geminiModel.generateContent(systemPrompt)
            return@withContext Result.Success(response.text ?: "No mind map generated")
        } catch (e: Exception) {
            // Check if this is a quota error first
            if (isQuotaExceededError(e)) {
                return@withContext createQuotaExceededError()
            }

            Timber.Forest.e(e, "Error generating mind map from text: ${text.take(100)}...")

            // Fallback with a simpler prompt if any error occurs
            try {
                Timber.Forest.d("Trying fallback method for mind map")
                val fallbackPrompt =
                    "You are a UPSC exam coach. Provide concise, factual information about the text. Do not include citations or references."

                val fallbackResponse = geminiModel.generateContent(fallbackPrompt)
                return@withContext Result.Success(fallbackResponse.text ?: "No response available")
            } catch (fallbackError: Exception) {
                Timber.Forest.e(fallbackError, "Fallback mind map also failed")
                return@withContext handleAIException(fallbackError, "generateMindMapFromText")
            }
        }
    }
}