package com.example.upscmate.data.model.study.mindmap

/**
 * Represents a flattened mind map item for display in lists
 */
data class MindMapItem(
    val id: String,
    val title: String,
    val subject: String = "",
    val topic: String = "",
    val progress: Float = 0f,
    val hasChildren: Boolean = false,
    val isLeaf: Boolean = false,
    val nodes: Int = 0
)