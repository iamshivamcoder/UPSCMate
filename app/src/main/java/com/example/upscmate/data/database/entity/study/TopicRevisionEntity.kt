package com.example.upscmate.data.database.entity.study

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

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