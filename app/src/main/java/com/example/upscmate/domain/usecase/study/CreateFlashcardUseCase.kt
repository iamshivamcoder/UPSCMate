/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Use case for creating new flashcards
 * 
 * Location Rule: This file must remain in domain/usecase/study/
 * Naming Rule: Must follow pattern Create{Feature}UseCase.kt
 */

package com.example.upscmate.domain.usecase.study

import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.usecase.UseCase
import javax.inject.Inject

data class CreateFlashcardParams(
    val front: String,
    val back: String,
    val topicId: Long,
    val difficulty: FlashcardDifficulty = FlashcardDifficulty.MEDIUM
)

class CreateFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<CreateFlashcardParams, Long>() {

    override suspend fun execute(parameters: CreateFlashcardParams): Long {
        val flashcard = Flashcard(
            front = parameters.front,
            back = parameters.back,
            topicId = parameters.topicId,
            difficulty = parameters.difficulty,
            nextReviewDate = calculateInitialReviewDate(),
            reviewCount = 0,
            lastReviewed = null,
            confidenceLevel = 0
        )
        
        return repository.create(flashcard)
    }

    private fun calculateInitialReviewDate(): Long {
        // Initial review in 1 hour
        return System.currentTimeMillis() + (1 * 60 * 60 * 1000)
    }
}