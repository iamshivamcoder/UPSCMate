package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a UPSC Optional Subject (e.g., History, Geography, etc.)
 */
@Entity(
    tableName = "optional_subjects",
    indices = [
        Index("name", unique = true),
        Index("code", unique = true),
        Index("orderIndex")
    ]
)
data class OptionalSubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val optionalSubjectId: Long = 0,
    val name: String,         // e.g., "History", "Geography"
    val code: String,         // e.g., "HIST", "GEO"
    val description: String?,
    val paperOneSyllabus: String?,  // Syllabus for Paper I
    val paperTwoSyllabus: String?,  // Syllabus for Paper II
    val iconUrl: String?,
    val totalTopics: Int = 0,
    val completedTopics: Int = 0,
    val popularity: Int = 0,  // Relative popularity/selection frequency
    val difficulty: Int = 0,  // Difficulty rating (1-5)
    val orderIndex: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)