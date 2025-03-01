package com.example.upscmate.ui.screens.study.mindmap

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.ui.theme.ThemeConfig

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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Display the root node and its children in a tree structure
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            state.currentMap?.rootNode?.let { node ->
                MindMapNode(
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
            modifier = Modifier.fillMaxWidth(),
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
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (node.children.isNotEmpty()) {
                    IconButton(
                        onClick = { onNodeExpand(node) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (node.isExpanded) 
                                Icons.Default.ExpandMore 
                            else 
                                Icons.Default.ChevronRight,
                            contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                            tint = ThemeConfig.AppColors.study,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.bodyLarge,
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
                }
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