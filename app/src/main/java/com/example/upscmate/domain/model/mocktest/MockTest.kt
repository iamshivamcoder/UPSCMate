package com.example.upscmate.domain.model.mocktest

import com.example.upscmate.data.database.entity.practice.MockTestEntity

data class MockTest(
    val entity: MockTestEntity,

    // Navigation state (not persisted)
    val currentQuestionIndex: Int = 0,
    val questions: List<MockTestQuestion> = emptyList()
)