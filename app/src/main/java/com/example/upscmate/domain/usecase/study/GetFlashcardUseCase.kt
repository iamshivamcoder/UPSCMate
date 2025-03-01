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

import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.usecase.UseCase
import com.example.upscmate.domain.usecase.FlowUseCase
import com.example.upscmate.domain.usecase.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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
    override fun execute(parameters: Unit): Flow<Result<List<Flashcard>>> =
        repository.getAll().map { Result.Success(it) }
}

class GetFlashcardsByTopicUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override fun execute(parameters: Long): Flow<Result<List<Flashcard>>> =
        repository.getByTopic(parameters).map { Result.Success(it) }
}

class GetFlashcardsBySubjectUseCase @Inject constructor(
    private val repository: FlashcardRepository
) : FlowUseCase<Long, List<Flashcard>>() {
    override fun execute(parameters: Long): Flow<Result<List<Flashcard>>> =
        repository.getBySubject(parameters).map { Result.Success(it) }
}