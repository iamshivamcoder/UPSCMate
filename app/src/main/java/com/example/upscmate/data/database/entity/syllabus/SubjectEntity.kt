package com.example.upscmate.data.database.entity.syllabus

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.model.syllabus.SubjectType

@Entity(
    tableName = "subjects",
    indices = [
        Index("name", unique = true),
        Index("orderIndex"),
        Index("type"),
        Index("paperCode", unique = true)
    ]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "subjectId")
    val subjectId: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "type")
    val type: SubjectType,

    @ColumnInfo(name = "iconUrl")
    val iconUrl: String?,

    @ColumnInfo(name = "totalTopics")
    val totalTopics: Int = 0,

    @ColumnInfo(name = "completedTopics")
    val completedTopics: Int = 0,

    @ColumnInfo(name = "orderIndex")
    val orderIndex: Int,
    
    // Common fields that might be used by different types
    @ColumnInfo(name = "paperCode")
    val paperCode: String? = null,

    @ColumnInfo(name = "examType")
    val examType: String? = null, // GS/CSAT for Prelims, GS/ESSAY for Mains

    @ColumnInfo(name = "syllabus")
    val syllabus: String? = null,
    
    // Mains-specific fields
    @ColumnInfo(name = "totalSections")
    val totalSections: Int? = null,

    @ColumnInfo(name = "completedSections")
    val completedSections: Int? = null,

    @ColumnInfo(name = "totalMarks")
    val totalMarks: Int? = null, // Default 250 for GS papers

    @ColumnInfo(name = "duration")
    val duration: Int? = null, // Duration in minutes
    
    // Optional-specific fields
    @ColumnInfo(name = "popularity")
    val popularity: Int = 0,

    @ColumnInfo(name = "difficulty")
    val difficulty: Int = 0,

    @ColumnInfo(name = "paperOneSyllabus")
    val paperOneSyllabus: String? = null,

    @ColumnInfo(name = "paperTwoSyllabus")
    val paperTwoSyllabus: String? = null,
    
    // Timestamps
    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis()
)