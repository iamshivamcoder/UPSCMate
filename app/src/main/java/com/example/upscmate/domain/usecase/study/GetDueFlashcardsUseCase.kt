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

import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.usecase.FlowUseCase
import com.example.upscmate.domain.usecase.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetDueFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, List<Flashcard>>() {

    override fun execute(parameters: Unit): Flow<Result<List<Flashcard>>> =
        repository.getDueForReview(System.currentTimeMillis())
            .map { Result.Success(it) }
}

// Optional: Get count of due flashcards for quick status check
class GetDueFlashcardsCountUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, Int>() {

    override fun execute(parameters: Unit): Flow<Result<Int>> =
        repository.getDueForReview(System.currentTimeMillis())
            .map { Result.Success(it.size) }
}

// For topic-specific review sessions
class GetDueFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {

    override fun execute(parameters: Long): Flow<Result<List<Flashcard>>> =
        repository.getByTopic(parameters)
            .map { flashcards ->
                Result.Success(
                    flashcards.filter { 
                        it.nextReviewDate <= System.currentTimeMillis() 
                    }
                )
            }
} // added closing brace here