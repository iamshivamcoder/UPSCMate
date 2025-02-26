package com.example.upscmate.ui.models

data class UiResourceDetail(
    val id: String,
    val title: String,
    val description: String,
    val subject: String,
    val type: ResourceType,
    val content: String,
    val author: String? = null,
    val dateAdded: Long,
    val lastModified: Long,
    val tags: List<String> = emptyList(),
    val relatedResources: List<String> = emptyList(),
    val downloads: Int = 0,
    val views: Int = 0,
    val rating: Float = 0f,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val fileSize: Long? = null,
    val downloadUrl: String? = null,
    val readTimeMinutes: Int? = null
)