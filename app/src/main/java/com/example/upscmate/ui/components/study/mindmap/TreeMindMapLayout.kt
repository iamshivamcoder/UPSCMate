package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.max

/**
 * Tree Mind Map Layout that displays nodes in a natural tree-like structure with smooth, 
 * organic connections between nodes for a more intuitive visualization.
 */
@Composable
fun TreeMindMapLayout(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Main content area with scrolling
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Start with root node at the top
            TreeNode(
                node = node,
                isSelected = isSelected,
                onNodeClick = onNodeClick,
                onNodeEdit = onNodeEdit,
                onNodeExpand = onNodeExpand,
                onAddChild = onAddChild,
                level = 0,
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .zIndex(10f)
            )
        }
    }
}

/**
 * A single node in the tree mind map with organic connections to children
 */
@Composable
private fun TreeNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    level: Int,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var nodePosition by remember { mutableStateOf(Offset.Zero) }
    val childPositions = remember { mutableMapOf<Long, Offset>() }
    
    // Main node shape
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                nodePosition = coordinates.positionInRoot()
            }
    ) {
        // Node card
        NodeCard(
            node = node,
            isSelected = isSelected,
            level = level,
            onNodeClick = { onNodeClick(node) },
            onNodeEdit = { onNodeEdit(node) },
            onNodeExpand = { onNodeExpand(node) },
            onAddChild = { onAddChild(node) }
        )
        
        // Children section
        if (node.isExpanded && node.children.isNotEmpty()) {
            val branchesHeight = max(60, 24 * node.children.size).dp
            
            // Connection to children
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(16.dp)
                    .background(getNodeColor(level))
            )
            
            // Draw organic curves to children
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(branchesHeight)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val startX = size.width / 2
                    val startY = 0f
                    
                    // Draw trunk line
                    drawLine(
                        color = getNodeColor(level),
                        start = Offset(startX, startY),
                        end = Offset(startX, size.height * 0.4f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = branchesHeight.times(0.6f))
                        .align(Alignment.BottomCenter)
                ) {
                    // Display children in a row
                    node.children.forEach { childNode ->
                        TreeChildNode(
                            node = childNode,
                            isSelected = childNode.id == node.id && isSelected,
                            parentNodeColor = getNodeColor(level),
                            onNodeClick = onNodeClick,
                            onNodeEdit = onNodeEdit,
                            onNodeExpand = onNodeExpand,
                            onAddChild = onAddChild,
                            level = level + 1,
                            modifier = Modifier
                                .onGloballyPositioned { coordinates ->
                                    childPositions[childNode.id] = coordinates.positionInRoot()
                                }
                        )
                    }
                }
                
                // Draw connection curves from parent to each child
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val trunkEndY = size.height * 0.4f
                    val startX = size.width / 2
                    
                    childPositions.values.forEach { childPos ->
                        val path = Path().apply {
                            moveTo(startX, trunkEndY)
                            
                            val relChildX = childPos.x - nodePosition.x + size.width / 2
                            val relChildY = childPos.y - nodePosition.y - 8f // Connect to top of child
                            
                            // Create smooth curve
                            val controlY = (trunkEndY + relChildY) / 2
                            
                            quadraticBezierTo(
                                startX,
                                controlY,
                                relChildX,
                                relChildY
                            )
                        }
                        
                        drawPath(
                            path = path,
                            color = getNodeColor(level),
                            style = Stroke(
                                width = 2f,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Child node in tree layout - shown below the parent with connections
 */
@Composable
private fun TreeChildNode(
    node: MindMapNode,
    isSelected: Boolean,
    parentNodeColor: Color,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    level: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Node card
        NodeCard(
            node = node,
            isSelected = isSelected,
            level = level,
            onNodeClick = { onNodeClick(node) },
            onNodeEdit = { onNodeEdit(node) },
            onNodeExpand = { onNodeExpand(node) },
            onAddChild = { onAddChild(node) }
        )
        
        // Recursive children display
        if (node.isExpanded && node.children.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            
            // Connect to the next level
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(12.dp)
                    .background(getNodeColor(level))
            )
            
            node.children.forEach { childNode ->
                TreeChildNode(
                    node = childNode,
                    isSelected = childNode.id == node.id && isSelected,
                    parentNodeColor = getNodeColor(level),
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

/**
 * Beautifully styled node card with animations
 */
@Composable
private fun NodeCard(
    node: MindMapNode,
    isSelected: Boolean,
    level: Int,
    onNodeClick: () -> Unit,
    onNodeEdit: () -> Unit,
    onNodeExpand: () -> Unit,
    onAddChild: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Node styling based on level
    val nodeColor = getNodeColor(level)
    val nodeShape = RoundedCornerShape(12.dp)
    val nodeWidth = when(level) {
        0 -> 200.dp
        1 -> 180.dp
        2 -> 160.dp
        else -> 140.dp
    }
    
    // Scale animation for selection
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f, 
        label = "node_scale"
    )
    
    Card(
        shape = nodeShape,
        modifier = modifier
            .width(nodeWidth)
            .padding(4.dp)
            .shadow(
                elevation = if (isSelected) 6.dp else 2.dp,
                shape = nodeShape
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        nodeColor,
                        nodeColor.copy(alpha = 0.7f)
                    )
                ),
                shape = nodeShape
            )
            .clickable { onNodeClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            nodeColor.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(12.dp)
        ) {
            // Node content
            Text(
                text = node.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = when(level) {
                        0 -> FontWeight.Bold
                        1 -> FontWeight.SemiBold
                        else -> FontWeight.Medium
                    },
                    fontSize = when(level) {
                        0 -> 16.sp
                        1 -> 14.sp
                        else -> 12.sp
                    }
                ),
                textAlign = TextAlign.Center,
                color = nodeColor,
                maxLines = when(level) {
                    0 -> 3
                    else -> 2
                },
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            )
            
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onNodeEdit,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = nodeColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = onAddChild,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Child",
                        tint = nodeColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                if (node.children.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = onNodeExpand,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                            tint = nodeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Get appropriate color for a node based on its level in the tree
 */
private fun getNodeColor(level: Int): Color {
    return when(level) {
        0 -> ThemeConfig.AppColors.study
        1 -> ThemeConfig.AppColors.study.copy(alpha = 0.9f)
        2 -> ThemeConfig.AppColors.study.copy(alpha = 0.8f)
        3 -> ThemeConfig.AppColors.study.copy(alpha = 0.7f)
        else -> ThemeConfig.AppColors.study.copy(alpha = 0.6f)
    }
}