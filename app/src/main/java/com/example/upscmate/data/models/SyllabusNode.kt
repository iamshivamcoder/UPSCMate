package com.example.upscmate.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(tableName = "syllabus_nodes")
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