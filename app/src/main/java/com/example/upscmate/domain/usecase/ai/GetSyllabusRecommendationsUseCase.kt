package com.example.upscmate.domain.usecase.ai

import com.example.upscmate.data.model.Result // Changed import
import com.example.upscmate.domain.repository.AIRepository
import javax.inject.Inject

/**
 * Use case for getting personalized syllabus recommendations using AI
 */
data class SyllabusRecommendationParams(
    val completedTopics: List<String>,
    val upcomingTopics: List<String>,
    val examDate: String? = null
)

class GetSyllabusRecommendationsUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {
    suspend fun invoke(parameters: SyllabusRecommendationParams): Result<String> { // Should now refer to com.example.upscmate.data.model.Result
        return aiRepository.getSyllabusRecommendations(
            completedTopics = parameters.completedTopics,
            upcomingTopics = parameters.upcomingTopics,
            examDate = parameters.examDate
        )
    }
}