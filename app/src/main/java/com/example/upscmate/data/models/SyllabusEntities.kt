package com.example.upscmate.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subject_table")
data class Subject(
    @PrimaryKey val subjectId: String,
    val name: String,
    val gsPaperId: String,
    var progress: Float = 0f
)

@Entity(tableName = "chapter_table")
data class Chapter(
    @PrimaryKey val chapterId: String,
    val name: String,
    val subjectId: String,
    var progress: Float = 0f
)

@Entity(tableName = "topic_table")
data class Topic(
    @PrimaryKey val topicId: String,
    val name: String,
    val chapterId: String,
    var isCompleted: Boolean = false
)

@Entity(tableName = "subtopic_table")
data class Subtopic(
    @PrimaryKey val subtopicId: String,
    val name: String,
    val topicId: String,
    var isCompleted: Boolean = false
)