package com.example.upscmate.data.database.entity.study

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "daily_progress",
    primaryKeys = ["date", "userId"],
    indices = [Index("date")]
)
data class DailyProgressEntity(
    val date: Long,  // Normalized to start of day
    val userId: String, // Changed from Long to String for Firebase Auth compatibility
    val totalStudyTime: Int = 0,  // in minutes
    val focusTime: Int = 0,      // in minutes
    val breakTime: Int = 0,      // in minutes
    val sessionsCompleted: Int = 0,
    val goalAchieved: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
