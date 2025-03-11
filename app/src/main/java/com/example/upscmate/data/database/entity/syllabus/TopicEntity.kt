package com.example.upscmate.data.database.entity.syllabus

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class PreparationType {
    PRELIMS,
    MAINS,
    BOTH
}

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["subjectId"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE  // Add onUpdate strategy
        )
    ],
    indices = [
        Index(value = ["subjectId", "status", "last_studied"]),
        Index(value = ["parent_id", "level", "subjectId"]),
        Index(value = ["name", "subjectId"], unique = true),
        Index("status"),
        Index("last_studied"),
        Index("prelims_progress"),
        Index("mains_progress")
    ]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id")
    val id: Long,
    @ColumnInfo(name = "subjectId")
    val subjectId: Long,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "description")
    val description: String?,
    @ColumnInfo(name = "importance")
    val importance: Int,
    @ColumnInfo(name = "status", defaultValue = "'NOT_STARTED'")
    val status: TopicStatus = TopicStatus.NOT_STARTED,
    @ColumnInfo(name = "last_studied")
    val lastStudied: Long? = null,
    @ColumnInfo(name = "revision_count")
    val revisionCount: Int = 0,
    // Progress tracking for different exam types
    @ColumnInfo(name = "prelims_progress")
    val prelimsProgress: Float = 0f,
    @ColumnInfo(name = "mains_progress")
    val mainsProgress: Float = 0f,
    @ColumnInfo(name = "last_studied_for")
    val lastStudiedFor: PreparationType? = null,
    @ColumnInfo(name = "prelims_revision_count")
    val prelimsRevisionCount: Int = 0,
    @ColumnInfo(name = "mains_revision_count")
    val mainsRevisionCount: Int = 0,
    @ColumnInfo(name = "next_revision_due")
    val nextRevisionDue: Long? = null,
    @ColumnInfo(name = "difficulty_level")
    val difficultyLevel: Int = 0, // 0=Not rated, 1=Easy, 2=Medium, 3=Hard
    @ColumnInfo(name = "confidence_level")
    val confidenceLevel: Int = 0, // 0=Not rated, 1=Low, 2=Medium, 3=High
    @ColumnInfo(name = "avg_study_time")
    val avgStudyTime: Long = 0, // in minutes
    @ColumnInfo(name = "is_flagged")
    val isFlagged: Boolean = false,
    @ColumnInfo(name = "last_test_score")
    val lastTestScore: Float? = null,
    // Hierarchical structure fields
    @ColumnInfo(name = "parent_id")
    val parentId: Long? = null, // null for top-level chapters
    @ColumnInfo(name = "level")
    val level: Int = 1, // 1=Chapter, 2=Topic, 3=Subtopic
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)