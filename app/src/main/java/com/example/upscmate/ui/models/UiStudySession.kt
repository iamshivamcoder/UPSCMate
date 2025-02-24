package com.example.upscmate.ui.models

data class UiStudySession(
    val id: Long = 0,
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
)