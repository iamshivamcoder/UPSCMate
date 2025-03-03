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
            difficulty = entity.difficulty,
            instructionsHtml = entity.instructionsHtml,
            passingPercentage = entity.passingPercentage,
            timePerQuestion = entity.timePerQuestion,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            startedAt = entity.startedAt,
            completedAt = entity.completedAt,
            pausedAt = entity.pausedAt,
            remainingTime = entity.remainingTime,
            isCompleted = entity.isCompleted,
            score = entity.score,
            accuracy = entity.accuracy,
            timeTaken = entity.timeTaken,
            attemptedQuestions = entity.attemptedQuestions,
            correctAnswers = entity.correctAnswers,
            incorrectAnswers = entity.incorrectAnswers,
            skippedQuestions = entity.skippedQuestions,
            averageTimePerQuestion = entity.averageTimePerQuestion,
            subjectWisePerformance = entity.subjectWisePerformance,
            difficultyWiseAccuracy = entity.difficultyWiseAccuracy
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
            difficulty = domain.difficulty,
            instructionsHtml = domain.instructionsHtml,
            passingPercentage = domain.passingPercentage,
            timePerQuestion = domain.timePerQuestion,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            startedAt = domain.startedAt,
            completedAt = domain.completedAt,
            pausedAt = domain.pausedAt,
            remainingTime = domain.remainingTime,
            isCompleted = domain.isCompleted,
            score = domain.score,
            accuracy = domain.accuracy,
            timeTaken = domain.timeTaken,
            attemptedQuestions = domain.attemptedQuestions,
            correctAnswers = domain.correctAnswers,
            incorrectAnswers = domain.incorrectAnswers,
            skippedQuestions = domain.skippedQuestions,
            averageTimePerQuestion = domain.averageTimePerQuestion,
            subjectWisePerformance = domain.subjectWisePerformance,
            difficultyWiseAccuracy = domain.difficultyWiseAccuracy
        )
}