package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "subjects",
    indices = [
        Index("name", unique = true),
        Index("orderIndex")
    ]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val subjectId: Long = 0,
    val name: String,
    val description: String?,
    val iconUrl: String?,
    val totalTopics: Int = 0,
    val completedTopics: Int = 0,
    val orderIndex: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)