package com.example.upscmate.data.database.entity.syllabus

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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