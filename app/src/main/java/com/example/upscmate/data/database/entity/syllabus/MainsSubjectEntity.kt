package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a UPSC Mains subject (e.g., GS Paper I, GS Paper II, etc.)
 * This is distinct from general subjects and focuses on the structure of Mains exam papers.
 */
@Entity(
    tableName = "mains_subjects",
    indices = [
        Index("name", unique = true),
        Index("paperCode", unique = true),
        Index("orderIndex")
    ]
)
data class MainsSubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val mainsSubjectId: Long = 0,
    val name: String,         // e.g., "General Studies Paper I"
    val paperCode: String,    // e.g., "GS-I", "GS-II", etc.
    val description: String?,
    val syllabus: String?,    // Detailed syllabus text
    val iconUrl: String?,
    val totalSections: Int = 0,
    val completedSections: Int = 0,
    val totalMarks: Int = 250, // Default marks for GS papers
    val duration: Int = 180,   // Duration in minutes
    val orderIndex: Int,
    val paperType: String,     // "GS" or "ESSAY" or "OPTIONAL"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)