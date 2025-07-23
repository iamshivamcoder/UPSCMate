/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Use case for retrieving flashcards due for review
 * 
 * Location Rule: This file must remain in domain/usecase/study/
 * Naming Rule: Must follow pattern Get{Feature}UseCase.kt
 */

package com.example.upscmate.domain.usecase.study

import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.usecase.FlowUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetDueFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, List<Flashcard>>() {

    override suspend fun execute(parameters: Unit): List<Flashcard> =
        repository.getDueForReview(System.currentTimeMillis()).first()
}

// Optional: Get count of due flashcards for quick status check
class GetDueFlashcardsCountUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, Int>() {

    override suspend fun execute(parameters: Unit): Int =
        repository.getDueForReview(System.currentTimeMillis()).first().size
}

// For topic-specific review sessions
class GetDueFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {

    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getByTopic(parameters)
            .first()
            .filter { 
                it.nextReviewDate <= System.currentTimeMillis() 
            }
} // added closing brace here