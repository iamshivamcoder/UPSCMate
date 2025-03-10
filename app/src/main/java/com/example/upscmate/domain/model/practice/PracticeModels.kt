package com.example.upscmate.domain.model.practice

import java.util.UUID

/**
 * Represents a Practice session with various modes and difficulty settings
 */
data class Practice(
    val id: String = UUID.randomUUID().toString(),
    val mode: PracticeMode,
    val difficulty: QuestionDifficulty,
    val questions: List<Question>,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val score: Int = 0,
    val totalQuestions: Int = questions.size,
    val answeredQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val isCompleted: Boolean = false
)

/**
 * Available practice modes
 */
enum class PracticeMode {
    DAILY,
    CUSTOM,
    MOCK;
}

/**
 * Question difficulty levels
 */
enum class QuestionDifficulty {
    EASY,
    MEDIUM,
    HARD;

    companion object {
        fun fromString(value: String): QuestionDifficulty {
            return when (value.uppercase()) {
                "EASY" -> EASY
                "MEDIUM" -> MEDIUM
                "HARD" -> HARD
                else -> MEDIUM
            }
        }
    }
}

/**
 * Tracks subject-wise performance
 */
data class SubjectPerformance(
    val subject: String,
    val performance: Float,
    val questionsAttempted: Int,
    val correctAnswers: Int,
    val averageTimePerQuestion: Float
)

/**
 * Statistics for practice performance
 */
data class PracticeStats(
    val dailyStreak: Int = 0,
    val questionsAnswered: Int = 0,
    val accuracy: Float = 0f,
    val subjectPerformance: Map<String, Float> = emptyMap(),
    val practiceHistory: List<PracticeHistoryEntry> = emptyList()
)

/**
 * Entry in practice history
 */
data class PracticeHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val mode: PracticeMode,
    val difficulty: QuestionDifficulty,
    val score: Int,
    val totalQuestions: Int,
    val date: Long = System.currentTimeMillis(),
    val duration: Long,
    val accuracy: Float
)

/**
 * Settings for practice sessions
 */
data class PracticeSettings(
    val defaultDifficulty: String = "Medium",
    val questionsPerSession: Int = 10,
    val timePerQuestion: Int = 2,
    val showExplanations: Boolean = true,
    val enableSoundEffects: Boolean = true
)