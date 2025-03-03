package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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