package com.example.upscmate.domain.mapper.practice

import com.example.upscmate.data.database.entity.practice.mocktest.MockTestAttemptEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestQuestionEntity
import com.example.upscmate.domain.model.mocktest.MockTest
import com.example.upscmate.domain.model.mocktest.MockTestQuestion
import javax.inject.Inject

/**
* Mapper for converting between MockTest domain models and database entities
* 
* This consolidated mapper handles both the domain and data layer mapping needs
*/
class MockTestMapper @Inject constructor() {

   // Basic mapping from domain to entity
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

   // Basic mapping from entity to domain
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

   // Advanced mapping with related entities
   fun toDomain(
       entity: MockTestEntity,
       questions: List<MockTestQuestionEntity> = emptyList(),
       attempts: List<MockTestAttemptEntity> = emptyList()
   ): MockTest =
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
           difficultyWiseAccuracy = entity.difficultyWiseAccuracy,
           questions = questions.map { toQuestion(it, attempts.find { attempt -> attempt.questionId == it.id }) }
       )

   // Question mapping
   fun toQuestionEntity(domain: MockTestQuestion): MockTestQuestionEntity =
       MockTestQuestionEntity(
           id = domain.id,
           mockTestId = domain.mockTestId,
           questionId = domain.questionId,
           orderNumber = domain.orderNumber,
           questionText = domain.questionText,
           explanation = domain.explanation,
           subject = domain.subject,
           topic = domain.topic ?: "", // Ensure we don't pass null to a non-nullable field
           difficulty = domain.difficulty,
           options = domain.options,
           correctOptionIndex = domain.correctOptionIndex,
           timeLimit = domain.timeLimit,
           marks = domain.marks,
           negativeMarks = domain.negativeMarks
       )

   fun toQuestion(entity: MockTestQuestionEntity, attempt: MockTestAttemptEntity? = null): MockTestQuestion =
       MockTestQuestion(
           id = entity.id,
           mockTestId = entity.mockTestId,
           questionId = entity.questionId ?: 0L, // Provide default if null
           orderNumber = entity.orderNumber,
           questionText = entity.questionText,
           explanation = entity.explanation,
           subject = entity.subject,
           topic = entity.topic ?: "", // Default value if null
           difficulty = entity.difficulty,
           options = entity.options,
           correctOptionIndex = entity.correctOptionIndex,
           timeLimit = entity.timeLimit,
           marks = entity.marks,
           negativeMarks = entity.negativeMarks,
           selectedOptionIndex = attempt?.selectedOptionIndex,
           isMarkedForReview = attempt?.isMarkedForReview ?: false,
           isAttempted = attempt != null,
           timeTaken = attempt?.timeTaken,
           isCorrect = attempt?.isCorrect
       )
}