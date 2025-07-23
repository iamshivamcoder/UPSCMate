/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Use case for updating flashcards
 * 
 * Location Rule: This file must remain in domain/usecase/study/
 * Naming Rule: Must follow pattern Update{Feature}UseCase.kt
 */

package com.example.upscmate.domain.usecase.study

import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.usecase.UseCase
import javax.inject.Inject

data class UpdateFlashcardParams(
    val id: Long,
    val front: String? = null,
    val back: String? = null,
    val topicId: Long? = null,
    val difficulty: FlashcardDifficulty? = null
)

class UpdateFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<UpdateFlashcardParams, Unit>() {

    override suspend fun execute(parameters: UpdateFlashcardParams) {
        val existingFlashcard = repository.getById(parameters.id)
            ?: throw IllegalArgumentException("Flashcard not found with id: ${parameters.id}")
            
        val updatedFlashcard = existingFlashcard.copy(
            front = parameters.front ?: existingFlashcard.front,
            back = parameters.back ?: existingFlashcard.back,
            topicId = parameters.topicId ?: existingFlashcard.topicId,
            difficulty = parameters.difficulty ?: existingFlashcard.difficulty,
            updatedAt = System.currentTimeMillis()
        )
        
        repository.update(updatedFlashcard)
    }
}

data class UpdateFlashcardReviewParams(
    val id: Long,
    val confidenceLevel: Int,
    val difficulty: FlashcardDifficulty
)

class UpdateFlashcardReviewUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<UpdateFlashcardReviewParams, Unit>() {

    override suspend fun execute(parameters: UpdateFlashcardReviewParams) {
        repository.updateReviewStatus(
            id = parameters.id,
            reviewTime = System.currentTimeMillis(),
            confidenceLevel = parameters.confidenceLevel,
            difficulty = parameters.difficulty
        )
    }
}