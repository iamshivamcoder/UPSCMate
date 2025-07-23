package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.abs

/**
 * Component for displaying a mind map node in hierarchical layout
 */
@Composable
fun HierarchicalMindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier,
    level: Int = 0
) {
    val colorScheme = ThemeConfig.AppColors.study
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(start = (level * 40).dp)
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
            Spacer(modifier = Modifier.height(16.dp))
            
            node.children.forEach { childNode ->
                HierarchicalMindMapNode(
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
    colorScheme: Color,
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

/**
 * Simple MindMapNode for use in tree format layouts
 */
@Composable
fun BasicMindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp)
            .pointerInput(node) {
                detectTapGestures(
                    onTap = { onNodeClick(node) }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                ThemeConfig.AppColors.study.copy(alpha = 0.15f)
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Text(
            text = node.content,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp)
        )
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
    
    var h: Float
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
    val c = (1f - abs(2 * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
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