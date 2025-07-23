package com.example.upscmate.domain.model

import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus

data class Topic(
    val id: Long,
    val subjectId: Long,
    val name: String,
    val description: String?,
    val importance: Int,
    val status: TopicStatus,
    val lastStudied: Long?,
    val revisionCount: Int,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudiedFor: PreparationType?,
    val prelimsRevisionCount: Int,
    val mainsRevisionCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)