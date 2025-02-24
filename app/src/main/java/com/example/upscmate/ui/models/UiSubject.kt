package com.example.upscmate.ui.models

data class UiSubject(
    val subjectId: String,
    val gsPaperId: String,
    val name: String,
    var progress: Float = 0f,
    var isCompleted: Boolean = false
)