package com.example.upscmate.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.models.*

interface MindMapNode {
    val id: String
    val name: String
    val progress: Float?
    val isCompleted: Boolean?
}

fun Subject.toMindMapNode() = object : MindMapNode {
    override val id = subjectId
    override val name = this@toMindMapNode.name
    override val progress = this@toMindMapNode.progress
    override val isCompleted = null
}

fun Chapter.toMindMapNode() = object : MindMapNode {
    override val id = chapterId
    override val name = this@toMindMapNode.name
    override val progress = this@toMindMapNode.progress
    override val isCompleted = null
}

fun Topic.toMindMapNode() = object : MindMapNode {
    override val id = topicId
    override val name = this@toMindMapNode.name
    override val progress = null
    override val isCompleted = this@toMindMapNode.isCompleted
}

fun Subtopic.toMindMapNode() = object : MindMapNode {
    override val id = subtopicId
    override val name = this@toMindMapNode.name
    override val progress = null
    override val isCompleted = this@toMindMapNode.isCompleted
}

@Composable
fun <T> MindMapNodeList(
    nodes: List<T>,
    onNodeClick: (String) -> Unit,
    onMarkComplete: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) where T : Any {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        nodes.forEach { node ->
            val mindMapNode = when (node) {
                is Subject -> node.toMindMapNode()
                is Chapter -> node.toMindMapNode()
                is Topic -> node.toMindMapNode()
                is Subtopic -> node.toMindMapNode()
                else -> null
            }
            
            mindMapNode?.let {
                MindMapNodeItem(
                    node = it,
                    onNodeClick = onNodeClick,
                    onMarkComplete = onMarkComplete
                )
            }
        }
    }
}

@Composable
private fun MindMapNodeItem(
    node: MindMapNode,
    onNodeClick: (String) -> Unit,
    onMarkComplete: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { onNodeClick(node.id) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Navigate"
                        )
                    }
                    
                    Text(
                        text = node.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clickable { onNodeClick(node.id) }
                    )
                }
                
                node.isCompleted?.let { isCompleted ->
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { checked ->
                            onMarkComplete(node.id, checked)
                        }
                    )
                }
                
                node.progress?.let { progress ->
                    Text(
                        text = "${progress.toInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            node.progress?.let { progress ->
                if (progress > 0) {
                    LinearProgressIndicator(
                        progress = { progress / 100 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }
    }
}