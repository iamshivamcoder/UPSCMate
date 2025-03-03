package com.example.upscmate.data.database.entity.study

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

@Entity(
    tableName = "mind_maps",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["topicId"],  // Changed from "id" to "topicId"
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("created_at"),
        Index("updated_at")
    ]
)
data class MindMapEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String = "",

    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "nodes")
    val nodes: List<MindMapNode>,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "last_accessed_at")
    val lastAccessedAt: Long? = null,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "layout_type")
    val layoutType: MindMapLayoutType = MindMapLayoutType.HIERARCHICAL
)

data class MindMapNode(
    val id: String,
    val parentId: String?,
    val text: String,
    val color: String? = null,
    val positionX: Float = 0f,
    val positionY: Float = 0f,
    val children: List<String> = emptyList(),
    val attributes: Map<String, String> = emptyMap()
)

enum class MindMapLayoutType {
    HIERARCHICAL,
    RADIAL,
    ORGANIC,
    HORIZONTAL_TREE,
    VERTICAL_TREE
}