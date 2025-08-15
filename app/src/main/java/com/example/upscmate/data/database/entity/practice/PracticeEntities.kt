package com.example.upscmate.data.database.entity.practice

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import java.util.Date

// Originally from AttemptEntity.kt
@Entity(
    tableName = "question_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["questionId"],
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("question_id")]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "question_id")
    val questionId: Long,
    
    @ColumnInfo(name = "selected_option")
    val selectedOption: String,
    
    @ColumnInfo(name = "time_spent")
    val timeSpent: Long,
    
    @ColumnInfo(name = "timestamp")
    val timestamp: Long
)

// Originally from QuestionEntity.kt
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("difficulty")
    ]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val questionId: Long = 0,
    val topic_id: Long,
    val questionText: String,
    val correctAnswer: String,
    val explanation: String?,
    val difficulty: Int,
    val marks: Int,
    val createdAt: Long = System.currentTimeMillis()
)

// Originally from QuestionOptionEntity.kt
@Entity(
    tableName = "question_options",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId")]
)
data class QuestionOptionEntity(
    @PrimaryKey(autoGenerate = true)
    val optionId: Long = 0,
    val questionId: Long,
    val optionText: String,
    val isCorrect: Boolean,
    val orderIndex: Int  // For maintaining option order
)

// Originally from mocktest/MockTestEntity.kt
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

// Originally from mocktest/MockTestAttemptEntity.kt
@Entity(
    tableName = "mock_test_attempts",
    foreignKeys = [
        ForeignKey(
            entity = MockTestEntity::class,
            parentColumns = ["id"],
            childColumns = ["mockTestId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MockTestQuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mockTestId"]),
        Index(value = ["questionId"]),
        Index(value = ["mockTestId", "questionId"], unique = true)
    ]
)
data class MockTestAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mockTestId: Long,
    val questionId: Long,
    val selectedOptionIndex: Int? = null,
    val isCorrect: Boolean? = null,
    val timeTaken: Long = 0, // in seconds
    val isMarkedForReview: Boolean = false,
    val isGuesswork: Boolean = false,
    val confidence: Int? = null, // 1-5, null if not rated
    val notes: String? = null // User notes or reminders for review
)

// Originally from mocktest/MockTestQuestionEntity.kt
@Entity(
    tableName = "mock_test_questions",
    foreignKeys = [
        ForeignKey(
            entity = MockTestEntity::class,
            parentColumns = ["id"],
            childColumns = ["mockTestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["mockTestId"]),
        Index(value = ["orderNumber"]),
        Index(value = ["difficulty"])
    ]
)
data class MockTestQuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mockTestId: Long,
    // Renamed from questionId to avoid conflict with QuestionOptionEntity.questionId after import optimzation.
    // Consider a more distinct name if this causes issues, e.g. externalQuestionReferenceId
    @ColumnInfo(name = "external_question_id") 
    val externalQuestionId: Long? = null, // Reference to external question if used
    val orderNumber: Int,
    val questionText: String,
    val explanation: String? = null,
    val subject: String,
    val topic: String,
    val difficulty: String, // EASY, MEDIUM, HARD
    val options: List<String>,
    val correctOptionIndex: Int,
    val timeLimit: Int? = null, // Specific time limit for this question in seconds
    val marks: Int? = null, // Specific marks for this question, if null use test default
    val negativeMarks: Float? = null // Specific negative marks, if null use test default
)
