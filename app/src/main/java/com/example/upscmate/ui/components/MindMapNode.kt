package com.example.upscmate.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.screens.study.mindmap.MindMapNode

@Composable
fun MindMapNodeView(
    node: MindMapNode,
    selected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    var isHovered by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier.padding(start = (node.level * 40).dp)
    ) {
        // Node connection line
        if (node.level > 0) {
            Box(
                modifier = Modifier
                    .padding(start = 20.dp)
                    .width(2.dp)
                    .height(20.dp)
                    .background(ThemeConfig.AppColors.success.copy(alpha = 0.3f))
            )
        }

        // Node content
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    when {
                        selected -> ThemeConfig.AppColors.success.copy(alpha = 0.15f)
                        isHovered -> ThemeConfig.AppColors.success.copy(alpha = 0.05f)
                        else -> Color.Transparent
                    }
                )
                .clickable { onNodeClick(node) }
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Expand/Collapse button with animation
            if (node.children.isNotEmpty()) {
                IconButton(
                    onClick = { onNodeExpand(node) },
                    modifier = Modifier
                        .scale(if (isHovered) 1.1f else 1f)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = if (node.expanded) 
                            Icons.Default.KeyboardArrowDown 
                        else 
                            Icons.Default.KeyboardArrowRight,
                        contentDescription = if (node.expanded) "Collapse" else "Expand",
                        tint = ThemeConfig.AppColors.success,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(32.dp))
            }

            // Node content with visual indicator
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Column {
                    Text(
                        text = node.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = when (node.level) {
                                0 -> 20.sp
                                1 -> 18.sp
                                else -> 16.sp
                            }
                        ),
                        fontWeight = when (node.level) {
                            0 -> FontWeight.Bold
                            1 -> FontWeight.SemiBold
                            else -> FontWeight.Normal
                        },
                        color = ThemeConfig.AppColors.success
                    )
                }
            }

            // Action buttons with hover effect
            AnimatedVisibility(
                visible = isHovered || selected,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onNodeEdit(node) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = ThemeConfig.AppColors.success
                        )
                    }
                    IconButton(
                        onClick = { onAddChild(node) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Child",
                            tint = ThemeConfig.AppColors.success
                        )
                    }
                }
            }
        }

        // Animated children
        AnimatedVisibility(
            visible = node.expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                node.children.forEach { child ->
                    MindMapNodeView(
                        node = child,
                        selected = selected && child.id == node.id,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )
                }
            }
        }
    }
}