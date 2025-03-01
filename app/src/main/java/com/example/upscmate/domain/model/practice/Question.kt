package com.example.upscmate.domain.model.practice

data class Question(
    val id: String = "",
    val index: Int,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String? = null,
    val topicId: Long,
    val difficulty: Int,
    val selectedOption: Int? = null
)