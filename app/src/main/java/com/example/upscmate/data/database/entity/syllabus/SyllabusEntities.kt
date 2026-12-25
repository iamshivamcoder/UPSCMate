package com.example.upscmate.data.database.entity.syllabus

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.model.syllabus.SubjectType

/**
* @deprecated Use com.example.upscmate.data.model.syllabus.SubjectType instead.
* This enum exists for backward compatibility only.
*/
enum class SubjectType {
    PRELIMINARY,
    MAINS,
    OPTIONAL
}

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
    @ColumnInfo(name = "status", defaultValue = "NOT_STARTED")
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
    @ColumnInfo(name = "content_json")
    val contentJson: String? = null,
    @ColumnInfo(name = "resources_json")
    val resourcesJson: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

enum class TopicStatus {
    NOT_STARTED,
    IN_PROGRESS,
    STUDIED, // Added STUDIED
    COMPLETED
}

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

/**
 * Entity representing a section within a UPSC Mains subject paper
 * For example, "Indian Heritage and Culture" is a section in GS Paper I
 */
@Entity(
    tableName = "mains_sections",
    foreignKeys = [
        ForeignKey(
            entity = MainsSubjectEntity::class,
            parentColumns = ["mainsSubjectId"],
            childColumns = ["mainsSubjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("mainsSubjectId"),
        Index("title"),
        Index(value = ["mainsSubjectId", "orderIndex"])
    ]
)
data class MainsSectionEntity(
    @PrimaryKey(autoGenerate = true)
    val sectionId: Long = 0,
    val mainsSubjectId: Long,
    val title: String,
    val description: String? = null,
    val marksAllocation: Int? = null, // Approximate marks for this section
    val orderIndex: Int,
    val status: TopicStatus = TopicStatus.NOT_STARTED,
    val completionPercentage: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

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

@Entity(
    tableName = "revision_schedules",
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
        Index(value = ["topic_id", "preparationType"])
    ]
)
data class RevisionScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val topic_id: Long,
    val preparationType: PreparationType,
    val lastStudied: Long,
    val nextRevision: Long,
    val revisionNumber: Int,
    val confidence: Float = 0f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        // Revision intervals in days
        val REVISION_INTERVALS = listOf(1, 3, 7, 14, 30)
        
        fun getNextRevisionDate(revisionNumber: Int, lastStudied: Long): Long {
            val daysToAdd = REVISION_INTERVALS.getOrNull(revisionNumber - 1) ?: 30
            return lastStudied + (daysToAdd * 24 * 60 * 60 * 1000L)
        }
    }
}

/**
 * Entity representing a UPSC Preliminary exam subject (e.g., History, Geography, etc.)
 */
@Entity(
    tableName = "preliminary_subjects",
    indices = [
        Index("name"),
        Index("paperCode"),
        Index("orderIndex")
    ]
)
data class PreliminarySubjectEntity(
    @PrimaryKey
    val preliminarySubjectId: Long,  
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
