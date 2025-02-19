package com.example.upscmate.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
) 