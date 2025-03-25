package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Component for displaying a mind map in hierarchical layout
 */
@Composable
fun HierarchicalMindMapLayout(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        HierarchicalMindMapNodeImpl(
            node = node,
            isSelected = isSelected,
            onNodeClick = onNodeClick,
            onNodeEdit = onNodeEdit,
            onNodeExpand = onNodeExpand,
            onAddChild = onAddChild,
            level = 0
        )
    }
}

/**
 * Component for displaying a mind map node in hierarchical layout
 */
@Composable
private fun HierarchicalMindMapNodeImpl(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    level: Int = 0
) {
    val colorScheme = ThemeConfig.AppColors.study
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(start = (level * 40).dp)
    ) {
        // Current node
        NodeCard(
            node = node,
            isSelected = isSelected,
            colorScheme = colorScheme,
            onClick = { onNodeClick(node) },
            onEditClick = { onNodeEdit(node) },
            onExpandClick = { onNodeExpand(node) },
            onAddClick = { onAddChild(node) },
            level = level
        )
        
        // Children nodes if expanded
        if (node.isExpanded && node.children.isNotEmpty()) {
            // Vertical line connecting to children
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(16.dp)
                    .background(colorScheme.copy(alpha = 0.3f))
            )
            
            node.children.forEach { childNode ->
                // Horizontal line to child
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(8.dp)
                        .background(colorScheme.copy(alpha = 0.3f))
                )
                
                HierarchicalMindMapNodeImpl(
                    node = childNode,
                    isSelected = childNode.id == node.id,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild,
                    level = level + 1
                )
                
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * A simple card representation of a mind map node
 */
@Composable
private fun NodeCard(
    node: MindMapNode,
    isSelected: Boolean,
    colorScheme: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onExpandClick: () -> Unit,
    onAddClick: () -> Unit,
    level: Int = 0,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    
    Card(
        shape = shape,
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp)
            .shadow(
                elevation = if (isSelected) 6.dp else 2.dp,
                shape = shape
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) colorScheme else colorScheme.copy(alpha = 0.3f),
                shape = shape
            )
            .pointerInput(node) {
                detectTapGestures(
                    onTap = { onClick() }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                colorScheme.copy(alpha = 0.1f)
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = node.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (level == 0) FontWeight.Bold else FontWeight.Normal,
                    fontSize = when (level) {
                        0 -> 18.sp
                        1 -> 16.sp
                        else -> 14.sp
                    }
                ),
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
    }
}