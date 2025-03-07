package com.example.upscmate.data.database.entity.study

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_sessions",
    indices = [Index("startTime")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Long = 0,
    val startTime: Long,
    val duration: Int,
    val sessionType: SessionType,  // Will be converted using TypeConverter
    val progressPercentage: Float = 0f,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)