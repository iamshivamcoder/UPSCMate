/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Repository implementation for flashcard operations
 * 
 * Location Rule: This file must remain in data/repository/study/
 * Naming Rule: Must follow pattern {Feature}RepositoryImpl.kt
 */

package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.model.study.flashcard.Difficulty
import com.example.upscmate.data.model.study.flashcard.FlashCard
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashcardRepositoryImpl @Inject constructor(
    private val flashcardDao: FlashcardDao,
    private val mapper: FlashcardMapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : FlashcardRepository {

    override suspend fun getById(id: Long): Flashcard? = withContext(dispatcher) {
        flashcardDao.getById(id)?.let { mapper.mapToDomain(it) }
    }

    override fun getAll(): Flow<List<Flashcard>> =
        flashcardDao.getAll().map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getByTopic(topicId: Long): Flow<List<Flashcard>> =
        flashcardDao.getByTopic(topicId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getDueForReview(currentTime: Long): Flow<List<Flashcard>> =
        flashcardDao.getDueForReview(currentTime).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getByDifficulty(difficulty: FlashcardDifficulty): Flow<List<Flashcard>> =
        flashcardDao.getByDifficulty(difficulty.name).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getBySubject(subjectId: Long): Flow<List<Flashcard>> =
        flashcardDao.getBySubject(subjectId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }

    override fun getCountByTopic(topicId: Long): Flow<Int> =
        flashcardDao.getCountByTopic(topicId)

    override suspend fun create(flashcard: Flashcard): Long = withContext(dispatcher) {
        flashcardDao.insert(mapper.mapToEntity(flashcard))
    }

    override suspend fun update(flashcard: Flashcard) = withContext(dispatcher) {
        flashcardDao.update(mapper.mapToEntity(flashcard))
    }

    override suspend fun delete(id: Long) = withContext(dispatcher) {
        flashcardDao.deleteById(id)
    }

    override suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long,
        confidenceLevel: Int,
        difficulty: FlashcardDifficulty
    ) = withContext(dispatcher) {
        // Calculate next review date based on confidence level and current review count
        val nextReviewDate = calculateNextReviewDate(reviewTime, confidenceLevel)
        
        flashcardDao.updateReviewStatus(
            id = id,
            reviewTime = reviewTime,
            nextReviewDate = nextReviewDate,
            confidenceLevel = confidenceLevel,
            difficulty = difficulty.name
        )
    }

    override suspend fun saveFlashcards(flashcards: List<FlashCard>): List<Long> =
        withContext(dispatcher) {
            val domainFlashcards = flashcards.map { flashcard ->
                Flashcard(
                    id = 0, // New flashcard
                    front = flashcard.front,
                    back = flashcard.back,
                    topicId = flashcard.deckId, // Using deckId as topicId for now
                    difficulty = when (flashcard.difficulty) {
                        Difficulty.EASY ->
                            FlashcardDifficulty.EASY

                        Difficulty.MEDIUM ->
                            FlashcardDifficulty.MEDIUM

                        Difficulty.HARD ->
                            FlashcardDifficulty.HARD
                    },
                    confidenceLevel = 0,
                    reviewCount = 0,
                    lastReviewed = flashcard.lastReviewed ?: System.currentTimeMillis(),
                    nextReviewDate = calculateNextReviewDate(System.currentTimeMillis(), 0)
                )
            }

            val ids = mutableListOf<Long>()
            for (flashcard in domainFlashcards) {
                ids.add(create(flashcard))
            }

            return@withContext ids
        }

    private fun calculateNextReviewDate(currentTime: Long, confidenceLevel: Int): Long {
        // Implementation of spaced repetition algorithm
        val baseIntervalHours = when (confidenceLevel) {
            0 -> 1     // Review in 1 hour
            1 -> 4     // Review in 4 hours
            2 -> 8     // Review in 8 hours
            3 -> 24    // Review in 1 day
            4 -> 72    // Review in 3 days
            5 -> 168   // Review in 1 week
            else -> 24 // Default to 1 day
        }
        
        return currentTime + (baseIntervalHours * 60 * 60 * 1000)
    }
}