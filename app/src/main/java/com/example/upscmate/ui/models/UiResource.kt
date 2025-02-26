package com.example.upscmate.ui.models

enum class ResourceType {
    BOOK, PDF, VIDEO, WEBSITE, NOTES, PRACTICE_SET, ARTICLE
}

data class UiResource(
    val id: String,
    val title: String,
    val description: String,
    val subject: String,
    val type: ResourceType,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false
)