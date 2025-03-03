package com.example.upscmate.data.database.entity.practice.mocktest

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "mock_tests_new",
    indices = [
        Index(value = ["createdAt"]),
        Index(value = ["startedAt"]),
        Index(value = ["completedAt"]),
        Index(value = ["difficulty"])
    ]
)
data class MockTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val duration: Long, // in minutes
    val totalQuestions: Int,
    val marksPerQuestion: Int,
    val negativeMarking: Float,
    val difficulty: String, // EASY, MEDIUM, HARD
    val instructionsHtml: String? = null, // HTML formatted instructions
    val passingPercentage: Float = 35f,
    val timePerQuestion: Int = 2, // minutes per question guideline
    
    // Timing fields
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val startedAt: Date? = null,
    val completedAt: Date? = null,
    val pausedAt: Date? = null,
    val remainingTime: Long? = null, // remaining time in seconds when paused
    
    // Performance fields
    val isCompleted: Boolean = false,
    val score: Int? = null,
    val accuracy: Float? = null,
    val timeTaken: Long? = null, // in minutes
    val attemptedQuestions: Int? = null,
    val correctAnswers: Int? = null,
    val incorrectAnswers: Int? = null,
    val skippedQuestions: Int? = null,
    
    // Analysis fields
    val averageTimePerQuestion: Float? = null, // in seconds
    val subjectWisePerformance: Map<String, Float>? = null, // subject to accuracy mapping
    val difficultyWiseAccuracy: Map<String, Float>? = null // difficulty level to accuracy mapping
)