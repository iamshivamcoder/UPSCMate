package com.example.upscmate.data.database.entity.syllabus

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["subjectId"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("subjectId"),
        Index("name"),
        Index(value = ["subjectId", "status"])
    ]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true)
    val topicId: Long = 0,
    val subjectId: Long,
    val name: String,
    val description: String?,
    val importance: Int,
    @ColumnInfo(defaultValue = "'NOT_STARTED'")
    val status: TopicStatus = TopicStatus.NOT_STARTED,
    val lastStudied: Long? = null,
    val revisionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)