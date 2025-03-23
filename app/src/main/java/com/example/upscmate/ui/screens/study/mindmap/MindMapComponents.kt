package com.example.upscmate.ui.screens.study.mindmap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.ui.components.common.SelectableChip
import com.example.upscmate.ui.theme.ThemeConfig
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MindMapList(
    mindMaps: List<MindMap>,
    onMapSelected: (MindMap) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Your Mind Maps",
            style = MaterialTheme.typography.headlineMedium,
            color = ThemeConfig.AppColors.study,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mindMaps) { mindMap ->
                MindMapCard(mindMap = mindMap, onClick = { onMapSelected(mindMap) })
            }
        }
        
        if (mindMaps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No mind maps yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Create one to get started",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapCard(
    mindMap: MindMap,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = mindMap.title,
                style = MaterialTheme.typography.titleMedium,
                color = ThemeConfig.AppColors.study
            )
            Text(
                text = "${mindMap.subject} - ${mindMap.topic}",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Node count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${countNodes(mindMap.rootNode)} nodes",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                )
            }
        }
    }
}

private fun countNodes(node: MindMapNode): Int {
    return 1 + node.children.sumOf { countNodes(it) }
}

@Composable
fun MindMapContent(
    state: MindMapState,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier,
    layout: String = "tree",
    onLayoutChange: (String) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Let user select layout type
        state.currentMap?.let {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                SelectableChip(
                    selected = layout == "tree",
                    onClick = { onLayoutChange("tree") },
                    label = "Tree View",
                    color = ThemeConfig.AppColors.study
                )
                Spacer(modifier = Modifier.width(8.dp))
                SelectableChip(
                    selected = layout == "radial",
                    onClick = { onLayoutChange("radial") },
                    label = "Radial View",
                    color = ThemeConfig.AppColors.study
                )
                Spacer(modifier = Modifier.width(8.dp))
                SelectableChip(
                    selected = layout == "hierarchical",
                    onClick = { onLayoutChange("hierarchical") },
                    label = "Hierarchical",
                    color = ThemeConfig.AppColors.study
                )
            }
        }

        // Display the root node and its children in a tree structure
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            state.currentMap?.rootNode?.let { node ->
                when (layout.lowercase()) {
                    "radial" -> RadialMindMapNode(
                        node = node,
                        isSelected = node.id == state.selectedNode?.id,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )

                    "hierarchical" -> HierarchicalMindMapNode(
                        node = node,
                        isSelected = node.id == state.selectedNode?.id,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )

                    else -> MindMapNode(
                        node = node,
                        isSelected = node.id == state.selectedNode?.id,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Card(
            onClick = { onNodeClick(node) },
            modifier = Modifier
                .padding(8.dp)
                .size(width = 200.dp, height = 80.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                    ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                else
                    ThemeConfig.AppColors.study.copy(alpha = 0.1f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Children
        if (node.isExpanded && node.children.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 24.dp)
            ) {
                node.children.forEach { childNode ->
                    MindMapNode(
                        node = childNode,
                        isSelected = childNode.id == node.id,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadialMindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(0.8f) }
    var offset by remember { mutableStateOf(Offset(0f, 0f)) }

    LaunchedEffect(node) {
        scale = 0.8f
        offset = Offset(0f, 0f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.4f, 3f)

                    val maxX = size.width * (scale - 0.4f) * 2f
                    val maxY = size.height * (scale - 0.4f) * 2f
                    val newOffset = Offset(
                        x = (offset.x + pan.x * 1.2f),
                        y = (offset.y + pan.y * 1.2f)
                    )
                    offset = Offset(
                        x = newOffset.x.coerceIn(-maxX, maxX),
                        y = newOffset.y.coerceIn(-maxY, maxY)
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Root node
            Card(
                onClick = { onNodeClick(node) },
                modifier = Modifier
                    .padding(8.dp)
                    .size(width = 200.dp, height = 80.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected)
                        ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                    else
                        ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = node.content,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            IconButton(
                onClick = { onNodeEdit(node) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = ThemeConfig.AppColors.study
                )
            }
            IconButton(
                onClick = { onAddChild(node) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Child",
                    tint = ThemeConfig.AppColors.study
                )
            }
            if (node.children.isNotEmpty()) {
                IconButton(
                    onClick = { onNodeExpand(node) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (node.isExpanded)
                        Icons.Default.ExpandLess
                        else
                        Icons.Default.ExpandMore,
                        contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                        tint = ThemeConfig.AppColors.study
                    )
                }
            }
        }

        // Children nodes in visual radial arrangement
        if (node.isExpanded && node.children.isNotEmpty()) {
            val childColors = listOf(
                ThemeConfig.AppColors.study,
                ThemeConfig.AppColors.focus,
                ThemeConfig.AppColors.success,
                ThemeConfig.AppColors.warning,
                ThemeConfig.AppColors.error
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(550.dp)
                    .padding(vertical = 16.dp)
            ) {
                // Center position for the parent node (to draw lines from)
                val centerX = 0.5f
                val centerY = 0.1f

                // Draw children nodes in a semi-circle with more spacing
                node.children.forEachIndexed { index, childNode ->
                    val totalChildren = node.children.size
                    val arcSize = if (totalChildren > 4) 180f else 140f
                    val angleStep = arcSize / (totalChildren + 1)
                    val startAngle = -arcSize / 2f
                    val angle = startAngle + angleStep * (index + 1)

                    val distanceRatio = if (totalChildren > 5) 0.5f else 0.4f

                    val childX =
                        centerX + distanceRatio * cos(Math.toRadians(angle.toDouble())).toFloat()
                    val childY =
                        centerY + distanceRatio * sin(Math.toRadians(angle.toDouble())).toFloat()

                    val screenX = (childX * 420).toInt().dp - 75.dp
                    val screenY = (childY * 500).toInt().dp - 35.dp

                    // Draw connection line
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        drawLine(
                            color = childColors[index % childColors.size].copy(alpha = 0.5f),
                            start = Offset(size.width * centerX, size.height * centerY),
                            end = Offset(size.width * childX, size.height * childY),
                            strokeWidth = 3f
                        )
                    }

                    // Child node
                    Box(
                        modifier = Modifier
                            .size(150.dp, 70.dp)
                            .absoluteOffset(
                                x = screenX,
                                y = screenY
                            )
                    ) {
                        VisualChildNode(
                            node = childNode,
                            color = childColors[index % childColors.size],
                            isSelected = childNode.id == node.id,
                            onNodeClick = onNodeClick,
                            onNodeEdit = onNodeEdit,
                            onNodeExpand = onNodeExpand,
                            onAddChild = onAddChild
                        )
                    }
                }
            }
        }

        // Add reset zoom/pan button
        FloatingActionButton(
            onClick = {
                scale = 0.8f
                offset = Offset(0f, 0f)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = ThemeConfig.AppColors.study
        ) {
            Icon(
                imageVector = Icons.Default.ZoomOutMap,
                contentDescription = "Reset View",
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }

        if (node.isExpanded) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tap nodes to navigate | Double-tap to expand",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualChildNode(
    node: MindMapNode,
    color: Color,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit
) {
    Card(
        onClick = { onNodeClick(node) },
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                color.copy(alpha = 0.3f)
            else
                color.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = color.copy(alpha = 0.8f)
                )

                if (node.children.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${node.children.size}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 2.dp),
                            color = color
                        )
                        Icon(
                            imageVector = Icons.Default.AccountTree,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = color
                        )
                    }
                }

                // Add small control buttons if expanded
                if (node.isExpanded) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = { onNodeEdit(node) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                modifier = Modifier.size(10.dp),
                                tint = color
                            )
                        }
                        IconButton(
                            onClick = { onAddChild(node) },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Child",
                                modifier = Modifier.size(10.dp),
                                tint = color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HierarchicalMindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    // A top-down hierarchical view
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Root node
        Card(
            onClick = { onNodeClick(node) },
            modifier = Modifier.padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                    ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                else
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )

                Row {
                    IconButton(
                        onClick = { onNodeEdit(node) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = ThemeConfig.AppColors.study,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onAddChild(node) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Child",
                            tint = ThemeConfig.AppColors.study,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (node.children.isNotEmpty()) {
                        IconButton(
                            onClick = { onNodeExpand(node) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (node.isExpanded)
                                    Icons.Default.ExpandLess
                                else
                                    Icons.Default.ExpandMore,
                                contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Vertical line connecting to children
        if (node.isExpanded && node.children.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(16.dp)
                    .background(ThemeConfig.AppColors.study.copy(alpha = 0.3f))
            )

            // Children nodes in horizontal row
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                node.children.forEach { childNode ->
                    // Horizontal line to child
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(8.dp)
                            .background(ThemeConfig.AppColors.study.copy(alpha = 0.3f))
                    )

                    // Child node
                    HierarchicalChildNode(
                        node = childNode,
                        isSelected = childNode.id == node.id,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )
                }
            }
        }

        if (node.isExpanded) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tap nodes to navigate | Double-tap to expand",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HierarchicalChildNode(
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
        Card(
            onClick = { onNodeClick(node) },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                    ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                else
                    MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )

                Row {
                    IconButton(
                        onClick = { onNodeEdit(node) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = ThemeConfig.AppColors.study,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = { onAddChild(node) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Child",
                            tint = ThemeConfig.AppColors.study,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (node.children.isNotEmpty()) {
                        IconButton(
                            onClick = { onNodeExpand(node) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (node.isExpanded)
                                    Icons.Default.ExpandLess
                                else
                                    Icons.Default.ExpandMore,
                                contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Show children if expanded
        if (node.isExpanded && node.children.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(8.dp)
                    .background(ThemeConfig.AppColors.study.copy(alpha = 0.3f))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                node.children.forEach { grandchildNode ->
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(4.dp)
                            .background(ThemeConfig.AppColors.study.copy(alpha = 0.3f))
                    )

                    Card(
                        onClick = { onNodeClick(grandchildNode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
                    ) {
                        Text(
                            text = grandchildNode.content,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        if (node.isExpanded) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tap nodes to navigate | Double-tap to expand",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}