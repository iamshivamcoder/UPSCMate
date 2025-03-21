package com.example.upscmate.domain.usecase.ai

import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.domain.util.Result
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
    suspend fun invoke(parameters: SyllabusRecommendationParams): Result<String> {
        return aiRepository.getSyllabusRecommendations(
            completedTopics = parameters.completedTopics,
            upcomingTopics = parameters.upcomingTopics,
            examDate = parameters.examDate
        )
    }
}