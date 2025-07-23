package com.example.upscmate.ui.model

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

// Utility functions for resource-related functionality
object ResourceUtils {
    fun getResourceTypeIcon(resourceType: ResourceType): Any {
        // Here we would return appropriate icon based on resource type
        return resourceType.name.lowercase()
    }
    
    fun formatFileSize(bytes: Long?): String {
        if (bytes == null) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.1f MB", mb)
            kb >= 1.0 -> String.format("%.1f KB", kb)
            else -> String.format("%d bytes", bytes)
        }
    }
}