package com.example.upscmate.ui.models

data class UiTopic(
    val topicId: String,
    val chapterId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)