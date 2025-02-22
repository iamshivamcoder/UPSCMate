package com.example.upscmate.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "nodes",
    indices = [
        Index("parentId"), // Add index for better query performance
        Index("type"),     // Add index for type-based queries
        Index(value = ["nodeId"], unique = true)
    ]
)
data class SyllabusNode(
    @PrimaryKey val nodeId: String,
    val name: String,
    val type: NodeType,
    val parentId: String?,
    var isCompleted: Boolean = false,
    var progress: Float = 0f
)

enum class NodeType {
    GS_PAPER,
    SUBJECT,
    CHAPTER,
    TOPIC,
    SUBTOPIC
}