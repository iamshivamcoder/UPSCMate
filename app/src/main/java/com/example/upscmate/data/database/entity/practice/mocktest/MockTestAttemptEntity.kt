package com.example.upscmate.data.database.entity.practice.mocktest

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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