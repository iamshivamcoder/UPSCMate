package com.example.upscmate.data.model.study.mindmap

data class MindMap(
    val id: Long = 0,
    val title: String,
    val subject: String,
    val topic: String,
    val rootNode: MindMapNode,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class MindMapNode(
    val id: Long = 0,
    val content: String,
    val children: List<MindMapNode> = emptyList(),
    val parentId: Long? = null,
    val position: Int = 0,
    val isExpanded: Boolean = true
)

data class MindMapState(
    val currentMap: MindMap? = null,
    val isCreatingMap: Boolean = false,
    val isAddingNode: Boolean = false,
    val tempMapTitle: String = "",
    val tempMapSubject: String = "",
    val tempMapTopic: String = "",
    val tempNodeContent: String = "",
    val selectedNode: MindMapNode? = null,
    val editingContent: String = "",
    val isEditing: Boolean = false,
    val rootNode: MindMapNode? = null
)