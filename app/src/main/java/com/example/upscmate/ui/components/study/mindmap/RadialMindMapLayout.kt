package com.example.upscmate.ui.components.study.mindmap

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.cos
import kotlin.math.sin

/**
 * Component for displaying a mind map in radial layout 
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
    // Enhanced radial layout with improved positioning
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        RadialMindMapNode(
            node = node,
            isSelected = isSelected,
            onNodeClick = onNodeClick,
            onNodeEdit = onNodeEdit,
            onNodeExpand = onNodeExpand,
            onAddChild = onAddChild,
            level = 0,
            angle = 0f,
            parentPosition = null,
            colorScheme = ThemeConfig.AppColors.study
        )
    }
}

/**
 * Component for displaying a mind map node in radial layout with enhanced zoom and pan support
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
    val nodeSize = when (level) {
        0 -> 180.dp
        1 -> 120.dp
        else -> 100.dp
    }
    
    val distance = when (level) {
        0 -> 0.dp
        1 -> 200.dp
        2 -> 160.dp
        else -> 140.dp
    }
    
    val centerX = if (level == 0) 0f else cos(angle) * distance.value
    val centerY = if (level == 0) 0f else sin(angle) * distance.value
    
    val nodePosition = remember { Offset(centerX, centerY) }
    
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Draw connection line to parent if not root
        if (level > 0 && parentPosition != null) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val startX = size.width / 2 + parentPosition.x
                val startY = size.height / 2 + parentPosition.y
                val endX = size.width / 2 + nodePosition.x
                val endY = size.height / 2 + nodePosition.y
                
                drawLine(
                    color = colorScheme.copy(alpha = 0.6f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = (3 - level * 0.5f).coerceAtLeast(1f),
                    cap = StrokeCap.Round
                )
            }
        }
        
        // Node itself
        Card(
            modifier = Modifier
                .size(nodeSize)
                .offset(x = nodePosition.x.dp, y = nodePosition.y.dp)
                .shadow(
                    elevation = if (isSelected) 8.dp else 2.dp,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) colorScheme else colorScheme.copy(alpha = 0.3f),
                    shape = CircleShape
                )
                .background(
                    color = if (isSelected) 
                        colorScheme.copy(alpha = 0.15f) 
                    else 
                        MaterialTheme.colorScheme.surface
                )
                .pointerInput(node) {
                    detectTapGestures(
                        onTap = { onNodeClick(node) }
                    )
                },
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (level == 0) FontWeight.Bold else FontWeight.Normal
                    ),
                    textAlign = TextAlign.Center,
                    color = colorScheme,
                    maxLines = if (level == 0) 3 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(4.dp)
                )
                
                if (level <= 1) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        IconButton(
                            onClick = { onNodeEdit(node) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = colorScheme,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        IconButton(
                            onClick = { onAddChild(node) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add Child",
                                tint = colorScheme,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        if (node.children.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            
                            IconButton(
                                onClick = { onNodeExpand(node) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                                    tint = colorScheme,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                
                if (level > 1 && node.children.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${node.children.size}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 2.dp),
                            color = colorScheme
                        )
                        Icon(
                            imageVector = Icons.Default.AccountTree,
                            contentDescription = null,
                            modifier = Modifier.size(10.dp),
                            tint = colorScheme
                        )
                    }
                }
            }
        }
        
        // Draw children nodes if expanded
        if (node.isExpanded && node.children.isNotEmpty()) {
            node.children.forEachIndexed { index, childNode ->
                val childAngle = calculateChildAngle(index, node.children.size, level)
                RadialMindMapNode(
                    node = childNode,
                    isSelected = childNode.id == node.id,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild,
                    level = level + 1,
                    angle = childAngle,
                    parentPosition = nodePosition,
                    colorScheme = calculateChildColor(colorScheme, level, index)
                )
            }
        }
    }
}

// Helper function to calculate angle for child nodes in radial layout
private fun calculateChildAngle(index: Int, totalChildren: Int, level: Int): Float {
    val baseAngle = when (level) {
        0 -> 0f
        else -> -90f // Start from top
    }
    
    val angleStep = 360f / totalChildren.coerceAtLeast(1)
    return Math.toRadians((baseAngle + index * angleStep).toDouble()).toFloat()
}

// Helper function to calculate colors for nodes at different levels
private fun calculateChildColor(baseColor: Color, level: Int, index: Int): Color {
    return when (level) {
        0 -> baseColor
        1 -> baseColor
        else -> {
            val hslValues = baseColor.toHsl()
            val newHue = (hslValues[0] + index * 30f) % 360f
            hslFromValues(newHue, hslValues[1], hslValues[2])
        }
    }
}

// Convert Color to HSL
private fun Color.toHsl(): FloatArray {
    val r = red
    val g = green
    val b = blue
    
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    
    var h = 0f
    val s: Float
    val l = (max + min) / 2
    
    if (delta == 0f) {
        h = 0f
        s = 0f
    } else {
        s = if (l < 0.5f) delta / (max + min) else delta / (2f - max - min)
        
        h = when {
            r == max -> (g - b) / delta + (if (g < b) 6f else 0f)
            g == max -> (b - r) / delta + 2f
            else -> (r - g) / delta + 4f
        }
        
        h *= 60f
    }
    
    return floatArrayOf(h, s, l)
}

// Create color from HSL values
private fun hslFromValues(h: Float, s: Float, l: Float): Color {
    val c = (1f - kotlin.math.abs(2 * l - 1f)) * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    
    val (r, g, b) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
        alpha = 1f
    )
}

/**
 * Extension function to apply x, y offset to a modifier
 */
private fun Modifier.offset(x: androidx.compose.ui.unit.Dp, y: androidx.compose.ui.unit.Dp): Modifier {
    return this.then(androidx.compose.ui.Modifier.padding(start = x, top = y))
}