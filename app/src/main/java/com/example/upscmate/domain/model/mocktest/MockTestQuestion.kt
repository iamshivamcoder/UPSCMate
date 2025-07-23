package com.example.upscmate.domain.model.mocktest

data class MockTestQuestion(
    val id: Long = 0,
    val mockTestId: Long,
    val questionId: Long,
    val orderNumber: Int,
    
    // Question content
    val questionText: String,
    val explanation: String?,
    val subject: String,
    val topic: String?,
    val difficulty: String, // EASY, MEDIUM, HARD
    
    // Options
    val options: List<String>,
    val correctOptionIndex: Int,
    
    // Metrics
    val timeLimit: Int? = null,
    val marks: Int? = null,
    val negativeMarks: Float? = null,
    
    // Attempt state (not persisted)
    val selectedOptionIndex: Int? = null,
    val isMarkedForReview: Boolean = false,
    val isAttempted: Boolean = false,
    val timeTaken: Long? = null,
    val isCorrect: Boolean? = null
)