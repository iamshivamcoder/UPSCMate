package com.example.upscmate.domain.usecase.ai

import com.example.upscmate.data.model.Result
import com.example.upscmate.domain.repository.AIRepository
import javax.inject.Inject

/**
 * Use case for generating flashcards for a topic using AI
 */
class GenerateFlashcardsUseCase @Inject constructor(
    private val aiRepository: AIRepository
) {
    suspend fun invoke(topic: String, count: Int = 10): Result<String> {
        return aiRepository.generateFlashcards(topic, count)
    }
}