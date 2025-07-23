package com.example.upscmate.data.database.entity.study

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_goals")
data class StudyGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val goalId: Long = 0,
    val userId: String, // Changed from Long to String, removed default
    val dailyTimeTarget: Int, // in minutes
    val weeklyTimeTarget: Int, // in minutes
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)