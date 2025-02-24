package com.example.upscmate.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.screens.study.mindmap.MindMapNode
import com.example.upscmate.ui.screens.study.mindmap.MindMapState
import kotlinx.coroutines.launch

@Composable
fun MindMapView(
    state: MindMapState,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMap = state.currentMap ?: return
    
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Zoomable and pannable content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 2.5f)
                        offset = Offset(
                            x = offset.x + pan.x * scale,
                            y = offset.y + pan.y * scale
                        )
                    }
                }
        ) {
            // Mind map content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                MindMapNodeView(
                    node = currentMap.rootNode,
                    selected = state.selectedNode?.id == currentMap.rootNode.id,
                    onNodeClick = onNodeClick,
                    onNodeEdit = onNodeEdit,
                    onNodeExpand = onNodeExpand,
                    onAddChild = onAddChild
                )
            }
        }

        // Zoom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = { 
                    coroutineScope.launch {
                        scale = (scale * 1.2f).coerceIn(0.5f, 2.5f)
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Zoom In"
                )
            }
            
            FloatingActionButton(
                onClick = { 
                    coroutineScope.launch {
                        scale = (scale / 1.2f).coerceIn(0.5f, 2.5f)
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Zoom Out"
                )
            }
        }

        // Reset view button
        FloatingActionButton(
            onClick = { 
                coroutineScope.launch {
                    scale = 1f
                    offset = Offset.Zero
                }
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CenterFocusStrong,
                contentDescription = "Reset View"
            )
        }
    }
}