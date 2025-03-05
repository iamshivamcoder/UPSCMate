package com.example.upscmate.data.database.entity.syllabus

import androidx.room.ColumnInfo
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
    @ColumnInfo(name = "subjectId")
    val subjectId: Long = 0,  // Let Room handle ID generation
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "iconUrl")
    val iconUrl: String?,
    @ColumnInfo(name = "totalTopics")
    val totalTopics: Int = 0,
    @ColumnInfo(name = "completedTopics")
    val completedTopics: Int = 0,
    @ColumnInfo(name = "orderIndex")
    val orderIndex: Int,
    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)