package com.example.upscmate.ui.screens.study.mindmap

import java.util.*

data class MindMapNode(
    val id: String = UUID.randomUUID().toString(),
    val content: String,
    val children: List<MindMapNode> = emptyList(),
    val color: Int? = null,
    val expanded: Boolean = true,
    val level: Int = 0
)

data class MindMap(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subject: String,
    val rootNode: MindMapNode,
    val lastModified: Date = Date()
)

data class MindMapState(
    val currentMap: MindMap? = null,
    val selectedNode: MindMapNode? = null,
    val isEditing: Boolean = false,
    val editingContent: String = "",
    val zoomLevel: Float = 1f,
    val showNewNodeDialog: Boolean = false,
    val error: String? = null,
    val isCreatingMap: Boolean = false,
    val tempMapTitle: String = "",
    val tempMapSubject: String = ""
)