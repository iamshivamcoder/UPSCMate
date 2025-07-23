package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Advanced component for displaying a mind map in hierarchical layout with enhanced visuals
 * Inspired by professional mind mapping tools with D3-like layout techniques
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
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            HierarchicalMindMapNodeImpl(
                node = node,
                isSelected = isSelected,
                onNodeClick = onNodeClick,
                onNodeEdit = onNodeEdit,
                onNodeExpand = onNodeExpand,
                onAddChild = onAddChild,
                level = 0,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .zIndex(10f)
            )
        }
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
    level: Int = 0,
    modifier: Modifier = Modifier
) {
    val colorScheme = when (level) {
        0 -> ThemeConfig.AppColors.study
        1 -> ThemeConfig.AppColors.study.copy(alpha = 0.9f)
        2 -> ThemeConfig.AppColors.study.copy(alpha = 0.8f)
        else -> ThemeConfig.AppColors.study.copy(alpha = 0.7f)
    }
    
    val horizontalOffset by animateDpAsState(
        targetValue = when (level) {
            0 -> 0.dp 
            1 -> 20.dp 
            2 -> 60.dp 
            else -> (80 + (level - 2) * 30).dp 
        },
        animationSpec = spring(stiffness = 300f, dampingRatio = 0.6f),
        label = "hierarchical_offset"
    )
    
    val nodeWidth = when (level) {
        0 -> 220.dp
        1 -> 180.dp
        2 -> 150.dp
        else -> 120.dp
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(start = horizontalOffset)
    ) {
        EnhancedNodeCard(
            node = node,
            isSelected = isSelected,
            colorScheme = colorScheme,
            onClick = { onNodeClick(node) },
            onEditClick = { onNodeEdit(node) },
            onExpandClick = { onNodeExpand(node) },
            onAddClick = { onAddChild(node) },
            level = level,
            width = nodeWidth
        )
        
        if (node.isExpanded && node.children.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = colorScheme,
                        start = Offset(size.width / 2, 0f),
                        end = Offset(size.width / 2, size.height / 2),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(5f, 3f),
                            phase = 0f
                        ),
                        cap = StrokeCap.Round
                    )
                }
            }
            
            node.children.forEachIndexed { index, childNode ->
                HierarchicalMindMapNodeImpl(
                    node = childNode,
                    isSelected = childNode.id == node.id,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild,
                    level = level + 1
                )
                
                if (index < node.children.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Enhanced card representation of a mind map node
 * Features professional styling, animations, and responsive layout
 */
@Composable
private fun EnhancedNodeCard(
    node: MindMapNode,
    isSelected: Boolean,
    colorScheme: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onExpandClick: () -> Unit,
    onAddClick: () -> Unit,
    level: Int = 0,
    width: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val elevation by animateDpAsState(
        targetValue = if (isSelected) 6.dp else 2.dp,
        animationSpec = spring(stiffness = 300f),
        label = "card_elevation"
    )
    
    val shape = RoundedCornerShape(12.dp)
    val nodeBackground = if (isSelected) {
        Brush.horizontalGradient(
            colors = listOf(
                colorScheme.copy(alpha = 0.15f),
                colorScheme.copy(alpha = 0.05f)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.surface
            )
        )
    }
    
    Card(
        shape = shape,
        modifier = modifier
            .width(width)
            .padding(4.dp)
            .shadow(
                elevation = elevation,
                shape = shape,
                spotColor = colorScheme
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
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = nodeBackground)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = when (level) {
                            0 -> FontWeight.Bold
                            1 -> FontWeight.SemiBold
                            else -> FontWeight.Normal
                        },
                        fontSize = when (level) {
                            0 -> 18.sp
                            1 -> 16.sp
                            else -> 14.sp
                        }
                    ),
                    color = colorScheme,
                    maxLines = if (level == 0) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                Row(
                    horizontalArrangement = if (level > 0) Arrangement.spacedBy(4.dp) else Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconSize = if (level == 0) 32.dp else 28.dp
                    val iconModifier = Modifier.size(iconSize)
                    
                    IconButton(
                        onClick = onEditClick,
                        modifier = iconModifier
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = colorScheme,
                            modifier = Modifier.size(iconSize * 0.6f)
                        )
                    }
                    
                    IconButton(
                        onClick = onAddClick,
                        modifier = iconModifier
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Child",
                            tint = colorScheme,
                            modifier = Modifier.size(iconSize * 0.6f)
                        )
                    }
                    
                    if (node.children.isNotEmpty()) {
                        IconButton(
                            onClick = onExpandClick,
                            modifier = iconModifier
                        ) {
                            Icon(
                                if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                                tint = colorScheme,
                                modifier = Modifier.size(iconSize * 0.6f)
                            )
                        }
                    }
                }
            }
            
            if (level > 0) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxSize()
                        .background(colorScheme.copy(alpha = if (isSelected) 0.5f else 0.2f))
                )
            }
        }
    }
}