/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Data Access Object for flashcard operations
 * 
 * Location Rule: This file must remain in data/database/dao/study/
 * Naming Rule: Must follow pattern {Feature}Dao.kt
 */

package com.example.upscmate.data.database.dao.study

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.upscmate.data.database.entity.study.FlashcardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM flashcards WHERE id = :id")
    suspend fun getById(id: Long): FlashcardEntity?

    @Query("SELECT * FROM flashcards ORDER BY created_at DESC")
    fun getAll(): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE topic_id = :topicId
        ORDER BY next_review_date ASC
    """)
    fun getByTopic(topicId: Long): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE next_review_date <= :currentTime
        ORDER BY next_review_date ASC
    """)
    fun getDueForReview(currentTime: Long): Flow<List<FlashcardEntity>>

    @Query("""
        SELECT * FROM flashcards
        WHERE difficulty = :difficulty
        ORDER BY next_review_date ASC
    """)
    fun getByDifficulty(difficulty: String): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(flashcard: FlashcardEntity): Long

    @Update
    suspend fun update(flashcard: FlashcardEntity)

    @Delete
    suspend fun delete(flashcard: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("""
        SELECT COUNT(*) FROM flashcards
        WHERE topic_id = :topicId
    """)
    fun getCountByTopic(topicId: Long): Flow<Int>

    @Query("""
        UPDATE flashcards
        SET review_count = review_count + 1,
            last_reviewed = :reviewTime,
            next_review_date = :nextReviewDate,
            confidence_level = :confidenceLevel,
            difficulty = :difficulty,
            updated_at = :reviewTime
        WHERE id = :id
    """)
    suspend fun updateReviewStatus(
        id: Long,
        reviewTime: Long,
        nextReviewDate: Long,
        confidenceLevel: Int,
        difficulty: String
    )

    @Transaction
    @Query("""
        SELECT f.* FROM flashcards f
        INNER JOIN topics t ON f.topic_id = t.id
        WHERE t.subject_id = :subjectId
        ORDER BY f.next_review_date ASC
    """)
    fun getBySubject(subjectId: Long): Flow<List<FlashcardEntity>>
}