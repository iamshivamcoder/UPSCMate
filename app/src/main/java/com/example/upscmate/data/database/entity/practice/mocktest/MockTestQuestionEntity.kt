package com.example.upscmate.data.database.entity.practice.mocktest

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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
    val questionId: Long? = null, // Reference to external question if used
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