package com.example.upscmate.data.database.entity.study

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

/**
 * No actual ResourceEntity implementation found. Let's first properly implement NoteEntity:
 * I will implement a proper NoteEntity with Room annotations, following the project's entity pattern and including necessary fields for note-taking functionality.
 */
@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("created_at"),
        Index("updated_at"),
        Index("is_favorite")
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "content")
    val content: String,

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "tags")
    val tags: List<String> = emptyList(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "last_reviewed_at")
    val lastReviewedAt: Long? = null,

    @ColumnInfo(name = "review_count")
    val reviewCount: Int = 0
)

enum class SessionType {
    FOCUS,
    BREAK;

    companion object {
        fun fromString(value: String): SessionType = valueOf(value.uppercase())

        fun fromStringOrNull(value: String): SessionType? =
            try {
                valueOf(value.uppercase())
            } catch (e: IllegalArgumentException) {
                null
            }

        fun isFocusSession(value: String?): Boolean = value?.uppercase() == FOCUS.name
    }

    override fun toString(): String = name
}

@Entity(
    tableName = "mind_maps",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("created_at"),
        Index("updated_at")
    ]
)
data class MindMapEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "nodes")
    val nodes: List<MindMapNode>,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_accessed_at")
    val lastAccessedAt: Long? = null,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "layout_type")
    val layoutType: MindMapLayoutType = MindMapLayoutType.HIERARCHICAL
)

data class MindMapNode(
    val id: String,
    val parentId: String?,
    val text: String,
    val color: String? = null,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val children: List<String> = emptyList(),
    val attributes: Map<String, String> = emptyMap()
)

enum class MindMapLayoutType {
    HIERARCHICAL,
    RADIAL,
    ORGANIC,
    HORIZONTAL_TREE,
    VERTICAL_TREE
}

@Entity(
    tableName = "resources",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("created_at"),
        Index("type")
    ]
)
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "type")
    val type: ResourceType,

    @ColumnInfo(name = "url")
    val url: String? = null,

    @ColumnInfo(name = "local_path")
    val localPath: String? = null,

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "download_status")
    val downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,

    @ColumnInfo(name = "file_size")
    val fileSize: Long? = null,

    @ColumnInfo(name = "mime_type")
    val mimeType: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_accessed_at")
    val lastAccessedAt: Long? = null,

    @ColumnInfo(name = "access_count")
    val accessCount: Int = 0,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false
)

enum class ResourceType {
    PDF,
    VIDEO,
    IMAGE,
    AUDIO,
    DOCUMENT,
    LINK,
    OTHER
}

enum class DownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

/**
 * UPSCMate App
 * Module: Study
 * Feature: Flashcards
 * 
 * Purpose: Entity class for storing flashcard data in Room database with related enums
 * 
 * Location Rule: This file must remain in data/database/entity/study/
 * Naming Rule: Must follow pattern {Feature}Entity.kt
 */

enum class FlashcardDifficulty {
    EASY,
    MEDIUM,
    HARD
}

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("next_review_date"),
        Index("created_at")
    ]
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "front")
    val front: String,

    @ColumnInfo(name = "back")
    val back: String,

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "difficulty")
    val difficulty: FlashcardDifficulty, // Will use TypeConverter

    @ColumnInfo(name = "next_review_date")
    val nextReviewDate: Long, // Timestamp for next review based on spaced repetition

    @ColumnInfo(name = "review_count")
    val reviewCount: Int = 0, // Number of times reviewed

    @ColumnInfo(name = "last_reviewed")
    val lastReviewed: Long? = null, // Timestamp of last review

    @ColumnInfo(name = "confidence_level")
    val confidenceLevel: Int = 0, // 0-5 rating of how well the card is known

    @ColumnInfo(name = "hint")
    val hint: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_goals",
    indices = [
        Index("userId"),
        Index("isActive")
    ]
)
data class StudyGoalEntity(
    @PrimaryKey(autoGenerate = true)
    val goalId: Long = 0,
    val userId: String, // Changed from Long to String, removed default
    val dailyTimeTarget: Int, // in minutes
    val weeklyTimeTarget: Int, // in minutes
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_sessions",
    indices = [Index("startTime"), Index("userId")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Long = 0,
    val userId: Long = 1L,  
    val startTime: Long,
    val endTime: Long? = null,
    val duration: Int,
    val sessionType: SessionType,  
    val progressPercentage: Float = 0f,
    val completed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "daily_progress",
    primaryKeys = ["date", "userId"],
    indices = [Index("date")]
)
data class DailyProgressEntity(
    val date: Long,  // Normalized to start of day
    val userId: String, // Changed from Long to String for Firebase Auth compatibility
    val totalStudyTime: Int = 0,  // in minutes
    val focusTime: Int = 0,      // in minutes
    val breakTime: Int = 0,      // in minutes
    val sessionsCompleted: Int = 0,
    val goalAchieved: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Entity representing a topic's revision schedule using spaced repetition algorithm
 */
@Entity(
    tableName = "topic_revisions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("next_revision_date")
    ]
)
data class TopicRevisionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "topic_id")
    val topicId: Long,
    
    @ColumnInfo(name = "last_revised_date")
    val lastRevisedDate: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "next_revision_date")
    val nextRevisionDate: Long,
    
    @ColumnInfo(name = "repetition_count")
    val repetitionCount: Int = 0,
    
    @ColumnInfo(name = "ease_factor")
    val easeFactor: Float = 2.5f, // Default ease factor from SuperMemo-2
    
    @ColumnInfo(name = "confidence")
    val confidence: Float = 0.0f,
    
    @ColumnInfo(name = "preparation_type")
    val preparationType: String = "BOTH" // Can be PRELIMS, MAINS, or BOTH
)

@Entity(
    tableName = "session_topic_refs",
    primaryKeys = ["sessionId", "topicId"],
    foreignKeys = [
        ForeignKey(
            entity = StudySessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],  
            childColumns = ["topicId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [
        Index("sessionId"),
        Index("topicId")
    ]
)
data class StudySessionTopicCrossRef(
    val sessionId: Long,
    val topicId: Long,
    val timeSpent: Int = 0,
    val lastInteraction: Long = System.currentTimeMillis()
)
