package com.example.upscmate.domain.model.mocktest

import java.util.Date

data class MockTest(
    val id: Long = 0,
    val title: String,
    val description: String,
    val duration: Long, // in minutes
    val totalQuestions: Int,
    val marksPerQuestion: Int,
    val negativeMarking: Float,
    val difficulty: String, // EASY, MEDIUM, HARD
    val instructionsHtml: String? = null,
    val passingPercentage: Float = 35f,
    val timePerQuestion: Int = 2,
    
    // Timing fields
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val startedAt: Date? = null,
    val completedAt: Date? = null,
    val pausedAt: Date? = null,
    val remainingTime: Long? = null,
    
    // Performance fields
    val isCompleted: Boolean = false,
    val score: Int? = null,
    val accuracy: Float? = null,
    val timeTaken: Long? = null,
    val attemptedQuestions: Int? = null,
    val correctAnswers: Int? = null,
    val incorrectAnswers: Int? = null,
    val skippedQuestions: Int? = null,
    
    // Analysis fields
    val averageTimePerQuestion: Float? = null,
    val subjectWisePerformance: Map<String, Float>? = null,
    val difficultyWiseAccuracy: Map<String, Float>? = null,
    
    // Navigation state (not persisted)
    val currentQuestionIndex: Int = 0,
    val questions: List<MockTestQuestion> = emptyList()
)