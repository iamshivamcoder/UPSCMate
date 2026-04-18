package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.min
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Advanced radial mind map layout that positions nodes in a circular arrangement
 * around their parent node, creating a beautiful and intuitive mind map visualization.
 */
@Composable
fun RadialMindMapLayout(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    // Use a large enough container to hold all nodes without overlapping
    val totalChildren = node.children.size
    val mapSize = max(800, 400 + totalChildren * 200).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(mapSize)
        ) {
            // Create a canvas for decorative background
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.4f)
            ) {
                val centerX = size.width / 2
                val centerY = size.height / 2

                for (i in 1..3) {
                    val radius = min(centerX, centerY) * 0.2f * i
                    drawCircle(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.05f * (4 - i)),
                        center = Offset(centerX, centerY),
                        radius = radius,
                        style = Stroke(
                            width = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )
                    )
                }
            }

            // Position the root node at the center
            RadialMindMapNode(
                node = node,
                isSelected = isSelected,
                onNodeClick = onNodeClick,
                onNodeEdit = onNodeEdit,
                onNodeExpand = onNodeExpand,
                onAddChild = onAddChild,
                modifier = Modifier.zIndex(10f)
            )
        }
    }
}

/**
 * Single node in a radial mind map layout with advanced visual styling and positioning
 */
@Composable
fun RadialMindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier,
    level: Int = 0,
    angle: Float = 0f,
    parentPosition: Offset? = null,
    colorScheme: Color = ThemeConfig.AppColors.study
) {
    val density = LocalDensity.current
    
    // Calculate node size based on level
    val nodeSize = when (level) {
        0 -> 180.dp
        1 -> 120.dp
        else -> 100.dp
    }
    
    // Apply colors based on depth to create a visual hierarchy
    val nodeColor = when (level) {
        0 -> colorScheme
        1 -> colorScheme.copy(alpha = 0.85f)
        2 -> colorScheme.copy(alpha = 0.7f)
        else -> colorScheme.copy(alpha = 0.6f)
    }
    
    // Calculate scale animation for selection
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = spring(stiffness = 300f),
        label = "node_scale"
    )
    
    // Keep track of this node's position for drawing connections
    var nodePosition by remember { mutableStateOf(Offset.Zero) }
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // Draw connectors to parent if not root node
        if (level > 0 && parentPosition != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = nodeColor,
                    start = parentPosition,
                    end = nodePosition,
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(8f, 4f),
                        phase = 0f
                    ),
                    cap = StrokeCap.Round
                )
            }
        }
        
        // Main node content
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .size(nodeSize)
                .scale(scale)
                .onGloballyPositioned { coordinates ->
                    // Store position for connection lines
                    nodePosition = coordinates.positionInRoot()
                }
                .offset(
                    x = if (level > 0) {
                        with(density) {
                            (cos(angle) * 220 * level).dp
                        }
                    } else 0.dp,
                    y = if (level > 0) {
                        with(density) {
                            (sin(angle) * 220 * level).dp
                        }
                    } else 0.dp
                )
                .shadow(
                    elevation = if (isSelected) 8.dp else 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = nodeColor
                )
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = nodeColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .pointerInput(node) {
                    detectTapGestures(onTap = { onNodeClick(node) })
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            // Node content
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                nodeColor.copy(alpha = 0.1f),
                                MaterialTheme.colorScheme.surface
                            ),
                            radius = with(density) { nodeSize.toPx() / 1.5f }
                        )
                    )
                    .padding(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Text content
                    Text(
                        text = node.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = when (level) {
                                0 -> FontWeight.Bold
                                1 -> FontWeight.SemiBold
                                else -> FontWeight.Medium
                            },
                            fontSize = when (level) {
                                0 -> 16.sp
                                else -> 14.sp
                            }
                        ),
                        color = nodeColor,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    )
                    
                    // Action buttons
                    if (level < 3) {  // Limit buttons to first 3 levels
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Edit button
                            IconButton(
                                onClick = { onNodeEdit(node) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(nodeColor.copy(alpha = 0.1f))
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = nodeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            
                            // Add child button
                            IconButton(
                                onClick = { onAddChild(node) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(nodeColor.copy(alpha = 0.1f))
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Add Child",
                                    tint = nodeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Draw children nodes if expanded (limit to 3 levels to prevent layout explosion)
        if (node.isExpanded && node.children.isNotEmpty() && level < 3) {
            val childCount = node.children.size
            node.children.forEachIndexed { index, childNode ->
                // Calculate position in a circular pattern
                val childAngle = angle + 2 * PI.toFloat() * index / childCount
                
                // Create child node
                RadialMindMapNode(
                    node = childNode,
                    isSelected = childNode.id == node.id && isSelected,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild,
                    level = level + 1,
                    angle = childAngle,
                    parentPosition = nodePosition,
                    colorScheme = calculateNodeColor(colorScheme, level + 1, index)
                )
            }
        }
    }
}

/**
 * Calculate a color for a node based on its level and position
 */
private fun calculateNodeColor(baseColor: Color, level: Int, index: Int): Color {
    // For root or first level, use the base color
    if (level < 2) return baseColor
    
    // For deeper levels, create variations
    val hue = (index * 20f) % 360f
    val saturation = 0.7f
    val lightness = 0.5f
    
    return Color.hsl(
        hue = hue,
        saturation = saturation,
        lightness = lightness
    )
}