package com.example.upscmate.data.database.entity.study

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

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
            parentColumns = ["topicId"],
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