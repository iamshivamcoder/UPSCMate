/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Entity class for storing flashcard data in Room database with related enums
 * 
 * Location Rule: This file must remain in data/database/entity/study/
 * Naming Rule: Must follow pattern {Feature}Entity.kt
 */

package com.example.upscmate.data.database.entity.study

import androidx.room.*
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

enum class FlashcardDifficulty {
    EASY,
    MEDIUM,
    HARD
}

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["topicId"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("next_review_date"),
        Index("created_at")
    ]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "front")
    val front: String,

    @ColumnInfo(name = "back")
    val back: String,

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "difficulty")
    val difficulty: FlashcardDifficulty, // Will use TypeConverter

    @ColumnInfo(name = "next_review_date")
    val nextReviewDate: Long, // Timestamp for next review based on spaced repetition

    @ColumnInfo(name = "review_count")
    val reviewCount: Int = 0, // Number of times reviewed

    @ColumnInfo(name = "last_reviewed")
    val lastReviewed: Long? = null, // Timestamp of last review

    @ColumnInfo(name = "confidence_level")
    val confidenceLevel: Int = 0, // 0-5 rating of how well the card is known

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)