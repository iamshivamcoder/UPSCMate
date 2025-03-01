package com.example.upscmate.domain.mapper.practice

import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.domain.model.practice.MockTest
import javax.inject.Inject

class MockTestMapper @Inject constructor() {
    fun mapToDomain(entity: MockTestEntity): MockTest =
        MockTest(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            duration = entity.duration,
            totalQuestions = entity.totalQuestions,
            marksPerQuestion = entity.marksPerQuestion,
            negativeMarking = entity.negativeMarking,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            startedAt = entity.startedAt,
            completedAt = entity.completedAt,
            isCompleted = entity.isCompleted,
            score = entity.score,
            accuracy = entity.accuracy,
            timeTaken = entity.timeTaken
        )

    fun mapToEntity(domain: MockTest): MockTestEntity =
        MockTestEntity(
            id = domain.id,
            title = domain.title,
            description = domain.description,
            duration = domain.duration,
            totalQuestions = domain.totalQuestions,
            marksPerQuestion = domain.marksPerQuestion,
            negativeMarking = domain.negativeMarking,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            startedAt = domain.startedAt,
            completedAt = domain.completedAt,
            isCompleted = domain.isCompleted,
            score = domain.score,
            accuracy = domain.accuracy,
            timeTaken = domain.timeTaken
        )
}