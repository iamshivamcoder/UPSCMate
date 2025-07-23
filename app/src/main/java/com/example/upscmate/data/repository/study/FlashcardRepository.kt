/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Repository interface for flashcard operations
 * 
 * Location Rule: This file must remain in data/repository/study/
 * Naming Rule: Must follow pattern {Feature}Repository.kt
 */

package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.domain.model.study.Flashcard
import kotlinx.coroutines.flow.Flow

interface FlashcardRepository {
    suspend fun getById(id: Long): Flashcard?
    fun getAll(): Flow<List<Flashcard>>
    fun getByTopic(topicId: Long): Flow<List<Flashcard>>
    fun getDueForReview(currentTime: Long = System.currentTimeMillis()): Flow<List<Flashcard>>
    fun getByDifficulty(difficulty: FlashcardDifficulty): Flow<List<Flashcard>>
    fun getBySubject(subjectId: Long): Flow<List<Flashcard>>
    fun getCountByTopic(topicId: Long): Flow<Int>
    
    suspend fun create(flashcard: Flashcard): Long
    suspend fun update(flashcard: Flashcard)
    suspend fun delete(id: Long)
    
    suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long = System.currentTimeMillis(),
        confidenceLevel: Int,
        difficulty: FlashcardDifficulty
    )

    /**
     * Saves multiple flashcards at once
     * @param flashcards List of flashcards to save
     * @return List of inserted IDs
     */
    suspend fun saveFlashcards(flashcards: List<com.example.upscmate.data.model.study.flashcard.FlashCard>): List<Long>
}