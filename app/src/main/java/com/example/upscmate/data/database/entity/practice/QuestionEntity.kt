package com.example.upscmate.data.database.entity.practice

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["topicId"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topicId"),
        Index("difficulty")
    ]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val questionId: Long = 0,
    val topicId: Long,
    val questionText: String,
    val correctAnswer: String,
    val explanation: String?,
    val difficulty: Int,
    val marks: Int,
    val createdAt: Long = System.currentTimeMillis()
)