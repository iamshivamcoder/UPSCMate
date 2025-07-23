package com.example.upscmate.data.model.practice

data class MockQuestion(
    val id: Long,
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val marks: Int = 2,
    val subject: String,
    val topic: String,
    val difficulty: String
)

data class MockTest(
    val id: Long,
    val title: String,
    val duration: Int, // in minutes
    val difficulty: String,
    val totalQuestions: Int,
    val totalMarks: Int,
    val questions: List<MockQuestion>
)

data class MockTestAttempt(
    val testId: Long,
    val answers: MutableMap<Int, Int>, // questionIndex to selectedOptionIndex
    val startTime: Long,
    var timeRemaining: Int // in minutes
)

data class MockTestResult(
    val testId: Long,
    val score: Int,
    val totalMarks: Int,
    val timeTaken: Int, // in minutes
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val unattempted: Int,
    val questionWiseAnalysis: List<QuestionAnalysis>
)

data class QuestionAnalysis(
    val questionId: Long,
    val correct: Boolean,
    val timeTaken: Int, // in seconds
    val selectedOption: Int?,
    val correctOption: Int
)