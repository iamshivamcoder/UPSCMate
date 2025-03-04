package com.example.upscmate.ui.model

data class TopicGroupItem(
    val id: Long,
    val title: String,
    val description: String? = null,
    val progress: Float = 0f,
    val subtopics: List<String> = emptyList()
)