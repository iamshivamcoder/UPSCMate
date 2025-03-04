/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Use case for retrieving flashcards
 * 
 * Location Rule: This file must remain in domain/usecase/study/
 * Naming Rule: Must follow pattern Get{Feature}UseCase.kt
 */

package com.example.upscmate.domain.usecase.study

import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.usecase.FlowUseCase
import com.example.upscmate.domain.usecase.UseCase
import kotlinx.coroutines.flow.single
import javax.inject.Inject

class GetFlashcardByIdUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : UseCase<Long, Flashcard?>() {
    override suspend fun execute(parameters: Long): Flashcard? =
        repository.getById(parameters)
}

class GetAllFlashcardsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Unit, List<Flashcard>>() {
    override suspend fun execute(parameters: Unit): List<Flashcard> =
        repository.getAll().single()
}

class GetFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getByTopic(parameters).single()
}

class GetFlashcardsBySubjectUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override suspend fun execute(parameters: Long): List<Flashcard> =
        repository.getBySubject(parameters).single()
}