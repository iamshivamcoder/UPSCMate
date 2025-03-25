package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Component for displaying a mind map in tree layout
 */
@Composable
fun TreeMindMapLayout(
    node: MindMapNode,
    selectedNodeId: Long?,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        NodeTree(
            node = node,
            selectedNodeId = selectedNodeId,
            onNodeClick = onNodeClick,
            onNodeEdit = onNodeEdit,
            onNodeExpand = onNodeExpand,
            onAddChild = onAddChild,
            level = 0
        )
    }
}

@Composable
private fun NodeTree(
    node: MindMapNode,
    selectedNodeId: Long?,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    level: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = (level * 24).dp)
    ) {
        TreeNodeItem(
            node = node,
            isSelected = node.id == selectedNodeId,
            onClick = { onNodeClick(node) },
            onEditClick = { onNodeEdit(node) },
            onExpandClick = { onNodeExpand(node) },
            onAddClick = { onAddChild(node) }
        )

        if (node.isExpanded) {
            node.children.forEach { childNode ->
                NodeTree(
                    node = childNode,
                    selectedNodeId = selectedNodeId,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild,
                    level = level + 1
                )
            }
        }
    }
}

@Composable
private fun TreeNodeItem(
    node: MindMapNode,
    isSelected: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onExpandClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val colorScheme = ThemeConfig.AppColors.study
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isSelected) colorScheme else colorScheme.copy(alpha = 0.3f),
                RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = node.content,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = colorScheme,
            modifier = Modifier.weight(1f)
        )

        Row {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = colorScheme
                )
            }

            IconButton(
                onClick = onAddClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Child",
                    tint = colorScheme
                )
            }

            if (node.children.isNotEmpty()) {
                IconButton(
                    onClick = onExpandClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                        tint = colorScheme
                    )
                }
            }
        }
    }
    
    Spacer(modifier = Modifier.height(4.dp))
}