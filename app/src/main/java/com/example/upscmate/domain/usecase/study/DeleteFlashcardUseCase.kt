/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Use case for deleting flashcards
 * 
 * Location Rule: This file must remain in domain/usecase/study/
 * Naming Rule: Must follow pattern Delete{Feature}UseCase.kt
 */

package com.example.upscmate.domain.usecase.study

import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.usecase.UseCase
import javax.inject.Inject

class DeleteFlashcardUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<Long, Unit>() {

    override suspend fun execute(parameters: Long) {
        // Check if flashcard exists before attempting to delete
        repository.getById(parameters)
            ?: throw IllegalArgumentException("Flashcard not found with id: $parameters")
            
        repository.delete(parameters)
    }
}