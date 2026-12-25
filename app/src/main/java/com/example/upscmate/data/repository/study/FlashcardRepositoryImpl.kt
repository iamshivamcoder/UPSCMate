package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import com.example.upscmate.domain.model.study.Flashcard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import timber.log.Timber
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashcardRepositoryImpl @Inject constructor(
    private val flashcardDao: FlashcardDao,
    private val mapper: FlashcardMapper
) : FlashcardRepository {

    override suspend fun getById(id: Long): Flashcard? {
        val entity = flashcardDao.getById(id)
        return entity?.let { mapper.mapToDomain(it) }
    }

    override fun getAll(): Flow<List<Flashcard>> {
        return flashcardDao.getAll().map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    }

    override fun getByTopic(topicId: Long): Flow<List<Flashcard>> {
        return flashcardDao.getByTopic(topicId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    }

    override fun getDueForReview(currentTime: Long): Flow<List<Flashcard>> {
        return flashcardDao.getDueForReview(currentTime).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    }

    override fun getByDifficulty(difficulty: FlashcardDifficulty): Flow<List<Flashcard>> {
        return flashcardDao.getByDifficulty(difficulty.name).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    }

    override fun getBySubject(subjectId: Long): Flow<List<Flashcard>> {
        return flashcardDao.getBySubject(subjectId).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    }

    override fun getCountByTopic(topicId: Long): Flow<Int> {
        return flashcardDao.getCountByTopic(topicId)
    }

    override suspend fun create(flashcard: Flashcard): Long {
        val entity = mapper.mapToEntity(flashcard)
        return flashcardDao.insert(entity)
    }

    override suspend fun update(flashcard: Flashcard) {
        val entity = mapper.mapToEntity(flashcard)
        flashcardDao.update(entity)
    }

    override suspend fun delete(id: Long) {
        // We need to first get the entity to delete it
        val entity = flashcardDao.getById(id)
        entity?.let { flashcardDao.delete(it) }
    }

    override suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long,
        confidenceLevel: Int,
        difficulty: FlashcardDifficulty
    ) {
        // Spaced repetition logic
        val intervalDays = when (difficulty) {
            FlashcardDifficulty.EASY -> 7L
            FlashcardDifficulty.MEDIUM -> 3L
            FlashcardDifficulty.HARD -> 1L
        }
        val nextReviewDate = reviewTime + (intervalDays * 24 * 60 * 60 * 1000)

        flashcardDao.updateReviewStatus(
            id,
            reviewTime,
            nextReviewDate,
            confidenceLevel,
            difficulty.name
        )
    }

    override suspend fun saveFlashcards(flashcards: List<com.example.upscmate.data.model.study.flashcard.FlashCard>): List<Long> {
        val resultIds = mutableListOf<Long>()
        
        flashcards.forEach { flashCard ->
            val entity = com.example.upscmate.data.database.entity.study.FlashcardEntity(
                front = flashCard.front,
                back = flashCard.back,
                topicId = flashCard.deckId, // Mapping deckId to topicId as per assumption
                difficulty = try {
                    FlashcardDifficulty.valueOf(flashCard.difficulty.name)
                } catch (e: Exception) {
                    FlashcardDifficulty.MEDIUM
                },
                nextReviewDate = System.currentTimeMillis(), // Due immediately
                lastReviewed = flashCard.lastReviewed.takeIf { it > 0L },
                hint = flashCard.hint.takeIf { it.isNotBlank() },
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            val id = flashcardDao.insert(entity)
            resultIds.add(id)
        }
        
        return resultIds
    }
}