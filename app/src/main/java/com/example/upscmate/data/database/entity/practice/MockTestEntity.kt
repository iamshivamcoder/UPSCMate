package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "mock_tests")
data class MockTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val duration: Long, // in minutes
    val totalQuestions: Int,
    val marksPerQuestion: Int,
    val negativeMarking: Float,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val startedAt: Date? = null,
    val completedAt: Date? = null,
    val isCompleted: Boolean = false,
    val score: Int? = null,
    val accuracy: Float? = null,
    val timeTaken: Long? = null // in minutes
)