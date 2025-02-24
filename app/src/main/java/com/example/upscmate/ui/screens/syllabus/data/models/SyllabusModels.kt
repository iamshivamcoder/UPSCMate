package com.example.upscmate.ui.screens.syllabus.data.models

data class SyllabusItem(
    val id: String,
    val title: String,
    val description: String,
    val items: List<String> = emptyList(),
    val subItems: List<SyllabusItem> = emptyList()
)

data class Subject(
    val id: String,
    val name: String,
    val icon: Int? = null,
    val description: String,
    val topics: List<SyllabusItem>
)

enum class ExamSection {
    PRELIMINARY,
    MAINS,
    OPTIONAL
}