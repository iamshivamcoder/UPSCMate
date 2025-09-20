package com.example.upscmate.domain.model.mocktest

import com.example.upscmate.data.database.entity.practice.MockTestQuestionEntity

data class MockTestQuestion(
    val entity: MockTestQuestionEntity,

    // Attempt state (not persisted)
    val selectedOptionIndex: Int? = null,
    val isMarkedForReview: Boolean = false,
    val isAttempted: Boolean = false,
    val timeTaken: Long? = null,
    val isCorrect: Boolean? = null
)