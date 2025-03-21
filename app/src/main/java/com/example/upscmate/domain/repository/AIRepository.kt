package com.example.upscmate.domain.repository

import com.example.upscmate.domain.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for handling AI-powered search and content generation operations
 */
interface AIRepository {
    /**
     * Performs an AI-powered web search using Gemini Pro 2.0
     * @param query The user's search query
     * @return A result containing the AI generated response or an error
     */
    suspend fun searchWithAI(query: String): Result<String>
    
    /**
     * Asks a specific question about UPSC preparation
     * @param question The specific question about UPSC exams
     * @return A result containing the AI generated response or an error
     */
    suspend fun askUPSCQuestion(question: String): Result<String>
    
    /**
     * Generates study notes for a given UPSC topic
     * @param topic The UPSC topic to generate notes for
     * @return A result containing the AI generated notes or an error
     */
    suspend fun generateStudyNotes(topic: String): Result<String>
    
    /**
     * Streams AI responses as they are generated
     * @param query The user's search query
     * @return A flow of partial responses as they become available
     */
    fun streamAIResponse(query: String): Flow<Result<String>>

    /**
     * Generates flashcards for a given topic
     * @param topic The UPSC topic to generate flashcards for
     * @param count The number of flashcards to generate (default: 10)
     * @return A result containing the AI generated flashcards as JSON string or an error
     */
    suspend fun generateFlashcards(topic: String, count: Int = 10): Result<String>

    /**
     * Analyzes syllabus progress and provides personalized recommendations
     * @param completedTopics List of completed topic names
     * @param upcomingTopics List of upcoming topic names
     * @param examDate Optional exam date (if known) to prioritize topics
     * @return A result containing AI recommendations or an error
     */
    suspend fun getSyllabusRecommendations(
        completedTopics: List<String>,
        upcomingTopics: List<String>,
        examDate: String? = null
    ): Result<String>

    /**
     * Processes text input and generates a structured mind map
     * @param text The text content to analyze and convert to a mind map
     * @param options Optional parameters for customizing the mind map generation
     * @return A result containing the AI generated mind map structure as JSON string or an error
     */
    suspend fun generateMindMapFromText(
        text: String,
        options: Map<String, Any> = emptyMap()
    ): Result<String>
}