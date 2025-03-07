package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.Date

@Entity(
    tableName = "active_recall",
    indices = [
        Index("topic"),
        Index("nextRecallDate"),
        Index("recallStrength")
    ]
)
data class ActiveRecallEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val topic: String,
    val concept: String,
    val explanation: String,
    val recallPrompt: String,
    val lastRecallDate: Date? = null,
    val nextRecallDate: Date? = null,
    val recallStrength: Int = 0, // 0-5 scale
    val recallAttempts: Int = 0,
    val successfulRecalls: Int = 0,
    val tags: List<String> = emptyList(),
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)