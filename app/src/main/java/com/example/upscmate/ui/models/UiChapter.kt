package com.example.upscmate.ui.models

data class UiChapter(
    val chapterId: String,
    val subjectId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)