package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity
import java.util.Date

@Entity(
    tableName = "review_sessions",
    foreignKeys = [
        ForeignKey(
            entity = MockTestEntity::class,
            parentColumns = ["id"],
            childColumns = ["mockTestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("mockTestId"),
        Index("startTime"),
        Index("createdAt")
    ]
)
data class ReviewSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mockTestId: Long,
    val startTime: Date = Date(),
    val endTime: Date? = null,
    val totalQuestionsReviewed: Int = 0,
    val correctAnswersIdentified: Int = 0,
    val mistakesAnalyzed: Int = 0,
    val notes: String? = null,
    val strengthsIdentified: List<String> = emptyList(),
    val weaknessesIdentified: List<String> = emptyList(),
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)