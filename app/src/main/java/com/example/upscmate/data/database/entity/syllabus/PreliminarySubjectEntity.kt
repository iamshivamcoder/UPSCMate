package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a UPSC Preliminary exam subject (e.g., History, Geography, etc.)
 */
@Entity(
    tableName = "preliminary_subjects",
    indices = [
        Index("name", unique = true),
        Index("paperCode", unique = true),
        Index("orderIndex")
    ]
)
data class PreliminarySubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val preliminarySubjectId: Long = 0,
    val name: String,         // e.g., "History", "Geography"
    val paperCode: String,    // e.g., "GS-P1", "CSAT"
    val description: String?,
    val syllabus: String?,    // Detailed syllabus text
    val iconUrl: String?,
    val totalTopics: Int = 0,
    val completedTopics: Int = 0,
    val orderIndex: Int,
    val examType: String,     // "GS" or "CSAT"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)