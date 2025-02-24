package com.example.upscmate.ui.screens.study.mindmap

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.launch
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
// Additional icon imports
import androidx.compose.material.icons.outlined.AutoGraph

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapScreen(
    navController: NavController,
    viewModel: MindMapViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val mindMaps by viewModel.mindMaps.collectAsState()
    val scope = rememberCoroutineScope()
    
    // Track text input for the text analysis feature
    var showTextInputDialog by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = state.currentMap?.title ?: "Mind Maps",
                        color = ThemeConfig.AppColors.study
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { 
                            if (state.currentMap == null) navController.navigateUp()
                            else viewModel.exitMap()
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.study
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Add the text analysis FAB when no map is selected
                if (state.currentMap == null) {
                    SmallFloatingActionButton(
                        onClick = { showTextInputDialog = true },
                        containerColor = ThemeConfig.AppColors.study,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.TextSnippet, 
                            contentDescription = "Analyze Text",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                
                // Main FAB for creating a new map
                if (state.currentMap == null) {
                    FloatingActionButton(
                        onClick = viewModel::showCreateDialog,
                        containerColor = ThemeConfig.AppColors.study
                    ) {
                        Icon(
                            Icons.Default.Add, 
                            contentDescription = "Create Mind Map",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (state.currentMap == null) {
            MindMapList(
                mindMaps = mindMaps,
                onMapSelected = viewModel::selectMap,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            MindMapContent(
                state = state,
                onNodeClick = viewModel::selectNode,
                onNodeEdit = viewModel::startEditing,
                onNodeExpand = viewModel::toggleNodeExpansion,
                onAddChild = viewModel::showNewNodeDialog,
                modifier = Modifier.padding(paddingValues)
            )
        }

        // Create Map Dialog
        if (state.isCreatingMap) {
            CreateMapDialog(
                title = state.tempMapTitle,
                subject = state.tempMapSubject,
                onTitleChange = viewModel::updateTempMapTitle,
                onSubjectChange = viewModel::updateTempMapSubject,
                onDismiss = viewModel::hideCreateDialog,
                onConfirm = viewModel::createNewMap
            )
        }

        // Edit Node Dialog
        if (state.isEditing) {
            EditNodeDialog(
                content = state.editingContent,
                onContentChange = viewModel::updateNodeContent,
                onDismiss = viewModel::hideNewNodeDialog,
                onConfirm = viewModel::finishEditing
            )
        }

        // Add Node Dialog
        if (state.showNewNodeDialog) {
            var newNodeContent by remember { mutableStateOf("") }
            
            AlertDialog(
                onDismissRequest = viewModel::hideNewNodeDialog,
                title = { 
                    Text(
                        text = "Add New Node",
                        color = ThemeConfig.AppColors.study
                    )
                },
                text = {
                    OutlinedTextField(
                        value = newNodeContent,
                        onValueChange = { newNodeContent = it },
                        label = { Text("Node Content") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            state.selectedNode?.let { 
                                viewModel.addChildNode(it, newNodeContent)
                            }
                        },
                        enabled = newNodeContent.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.study
                        )
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::hideNewNodeDialog,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = ThemeConfig.AppColors.study
                        )
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Text Analysis Dialog
        if (showTextInputDialog) {
            TextAnalysisDialog(
                text = textInput,
                onTextChange = { textInput = it },
                onDismiss = { showTextInputDialog = false },
                onAnalyze = {
                    // Close the dialog
                    showTextInputDialog = false
                    
                    // Generate a mind map from the text
                    if (textInput.isNotBlank()) {
                        scope.launch {
                            val generatedMap = generateMindMapFromText(textInput)
                            viewModel.createFromTextAnalysis(generatedMap)
                        }
                    }
                    
                    // Reset the text input
                    textInput = ""
                }
            )
        }
    }
}

@Composable
fun CreateMapDialog(
    title: String,
    subject: String,
    onTitleChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Create New Mind Map",
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = onSubjectChange,
                    label = { Text("Subject") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = title.isNotBlank() && subject.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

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
                        text = "Create one or paste text to generate",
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
        border = BorderStroke(1.dp, ThemeConfig.AppColors.study.copy(alpha = 0.2f)),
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
                text = mindMap.subject,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Visual node count indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Visual node count meter
                val nodeCount = countNodes(mindMap.rootNode)
                val nodeCountLevel = when {
                    nodeCount >= 30 -> 5
                    nodeCount >= 20 -> 4
                    nodeCount >= 15 -> 3
                    nodeCount >= 10 -> 2
                    nodeCount >= 5 -> 1
                    else -> 0
                }
                
                Row(
                    modifier = Modifier
                        .height(6.dp)
                        .width(60.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ThemeConfig.AppColors.study.copy(alpha = 0.1f)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .fillMaxWidth(nodeCountLevel / 5f)
                            .background(ThemeConfig.AppColors.study.copy(alpha = 0.7f))
                    )
                }
                
                Text(
                    text = "${nodeCount} nodes",
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                val lastModified = remember {
                    val date = mindMap.lastModified
                    val formatter = java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.US)
                    formatter.format(date)
                }
                
                Text(
                    text = lastModified,
                    style = MaterialTheme.typography.labelSmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                )
            }
            
            // Simple structure preview
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(top = 8.dp)
            ) {
                val childCount = mindMap.rootNode.children.size
                val width = size.width
                val height = size.height
                val centerX = width / 2
                val centerY = height / 2
                
                // Center node
                drawCircle(
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f),
                    radius = 4.dp.toPx(),
                    center = Offset(centerX, centerY)
                )
                
                // Draw up to 5 child nodes
                val maxChildren = minOf(childCount, 5)
                for (i in 0 until maxChildren) {
                    val angle = (i.toFloat() / maxChildren) * 2 * Math.PI
                    val radius = 40.dp.toPx()
                    val x = centerX + (radius * kotlin.math.cos(angle)).toFloat()
                    val y = centerY + (radius * kotlin.math.sin(angle)).toFloat()
                    
                    // Connection line
                    drawLine(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.3f),
                        start = Offset(centerX, centerY),
                        end = Offset(x, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    
                    // Child node
                    drawCircle(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                        radius = 3.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
                
                // If there are more than 5 children, draw an ellipsis indicator
                if (childCount > 5) {
                    val angle = (5.5f / 7) * 2 * Math.PI
                    val radius = 40.dp.toPx()
                    val x = centerX + (radius * kotlin.math.cos(angle)).toFloat()
                    val y = centerY + (radius * kotlin.math.sin(angle)).toFloat()
                    
                    drawCircle(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.4f),
                        radius = 1.5.dp.toPx(),
                        center = Offset(x, y)
                    )
                    
                    drawCircle(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.4f),
                        radius = 1.5.dp.toPx(),
                        center = Offset(
                            x + 4.dp.toPx(),
                            y
                        )
                    )
                    
                    drawCircle(
                        color = ThemeConfig.AppColors.study.copy(alpha = 0.4f),
                        radius = 1.5.dp.toPx(),
                        center = Offset(
                            x + 8.dp.toPx(),
                            y
                        )
                    )
                }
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
    val currentMap = state.currentMap ?: return
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Display the root node and its children in a flowchart style
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            FlowchartMindMapNode(
                node = currentMap.rootNode,
                selectedNodeId = state.selectedNode?.id,
                onNodeClick = onNodeClick,
                onNodeEdit = onNodeEdit,
                onNodeExpand = onNodeExpand,
                onAddChild = onAddChild
            )
        }
    }
}

@Composable
fun FlowchartMindMapNode(
    node: MindMapNode,
    selectedNodeId: String?,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (node.level == 0) 0.dp else 8.dp)
    ) {
        // Node container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = (node.level * 24).dp)
        ) {
            // Node card with enhanced styling
            Card(
                modifier = Modifier
                    .fillMaxWidth(if (node.level == 0) 1f else 0.9f)
                    .border(
                        width = if (selectedNodeId == node.id) 2.dp else 0.dp,
                        color = if (selectedNodeId == node.id) 
                            ThemeConfig.AppColors.study 
                        else 
                            Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = when (node.level) {
                        0 -> ThemeConfig.AppColors.study.copy(alpha = 0.15f)
                        1 -> ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                        2 -> ThemeConfig.AppColors.study.copy(alpha = 0.07f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = when (node.level) {
                        0 -> 4.dp
                        1 -> 2.dp
                        else -> 1.dp
                    }
                ),
                shape = RoundedCornerShape(
                    when (node.level) {
                        0 -> 12.dp
                        1 -> 10.dp
                        else -> 8.dp
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNodeClick(node) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (node.children.isNotEmpty()) {
                        IconButton(
                            onClick = { onNodeExpand(node) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (node.expanded) 
                                    Icons.Default.ExpandMore 
                                else 
                                    Icons.Default.ChevronRight,
                                contentDescription = if (node.expanded) "Collapse" else "Expand",
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        // Icon for leaf nodes
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Circle,
                                contentDescription = null,
                                tint = ThemeConfig.AppColors.study.copy(alpha = 0.5f),
                                modifier = Modifier.size(8.dp)
                            )
                        }
                    }
                    
                    Text(
                        text = node.content,
                        style = when (node.level) {
                            0 -> MaterialTheme.typography.titleMedium
                            1 -> MaterialTheme.typography.titleSmall
                            else -> MaterialTheme.typography.bodyLarge
                        },
                        fontWeight = if (node.level <= 1) FontWeight.SemiBold else FontWeight.Normal,
                        color = ThemeConfig.AppColors.study,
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
        }
        
        // Enhanced connector lines with animation
        AnimatedVisibility(
            visible = node.children.isNotEmpty() && node.expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                // Main vertical connector
                Box(
                    modifier = Modifier
                        .padding(start = (node.level * 24 + 14).dp)
                        .width(2.dp)
                        .height(12.dp)
                        .background(
                            ThemeConfig.AppColors.study.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(1.dp)
                        )
                )
                
                // Children nodes
                node.children.forEachIndexed { index, child ->
                    FlowchartMindMapNode(
                        node = child,
                        selectedNodeId = selectedNodeId,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )
                    
                    // Add connector between siblings
                    if (index < node.children.size - 1) {
                        Box(
                            modifier = Modifier
                                .padding(start = (node.level * 24 + 14).dp)
                                .width(2.dp)
                                .height(8.dp)
                                .background(
                                    ThemeConfig.AppColors.study.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(1.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditNodeDialog(
    content: String,
    onContentChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = "Edit Node",
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                label = { Text("Node Content") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeConfig.AppColors.study,
                    focusedLabelColor = ThemeConfig.AppColors.study,
                    cursorColor = ThemeConfig.AppColors.study
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun TextAnalysisDialog(
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onAnalyze: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Generate Mind Map from Text",
                    style = MaterialTheme.typography.titleLarge,
                    color = ThemeConfig.AppColors.study
                )
                
                Text(
                    text = "Paste a paragraph or article to automatically generate a mind map. The system will analyze the content and create a hierarchical structure.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.textPrimary
                )
                
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    label = { Text("Paste your text here") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
                
                // Text length indicator
                val textLength = text.length
                val minRequiredLength = 50
                val progress = (textLength.toFloat() / minRequiredLength).coerceIn(0f, 1f)
                
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp),
                            color = ThemeConfig.AppColors.study,
                            trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
                        )
                        
                        Text(
                            text = "$textLength/$minRequiredLength",
                            style = MaterialTheme.typography.labelSmall,
                            color = ThemeConfig.AppColors.study.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    
                    AnimatedVisibility(
                        visible = textLength < minRequiredLength,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Text(
                            text = "Please enter at least $minRequiredLength characters for better analysis",
                            style = MaterialTheme.typography.labelSmall,
                            color = ThemeConfig.AppColors.study.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = ThemeConfig.AppColors.study
                        )
                    ) {
                        Text("Cancel")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = onAnalyze,
                        enabled = text.length >= 50,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.study
                        ),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoGraph, 
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Generate Mind Map")
                        }
                    }
                }
            }
        }
    }
}

// This function would analyze text and create a hierarchical structure
// In a real implementation, you would use NLP or an AI service
// Here we'll use a simple approach for demonstration
private suspend fun generateMindMapFromText(text: String): MindMap {
    // Simple algorithm to extract topics and subtopics
    // In a real app, use NLP or AI services for better results
    
    // Split text into sentences
    val sentences = text.split(". ", "! ", "? ", ".\n", "!\n", "?\n")
        .filter { it.length > 10 }
        .map { it.trim() }
    
    if (sentences.isEmpty()) {
        return MindMap(
            title = "Generated Mind Map",
            subject = "Auto-generated",
            rootNode = MindMapNode(content = text.take(50) + "...")
        )
    }
    
    // Use the first sentence as title (limited to reasonable length)
    val title = sentences.first().take(50).let {
        if (it.length < sentences.first().length) "$it..." else it
    }
    
    // Create topic clusters by looking at keywords
    val commonKeywords = listOf(
        "therefore", "however", "moreover", "in addition", "furthermore",
        "first", "second", "third", "finally", "in conclusion",
        "important", "key", "main", "central", "critical"
    )
    
    // Keywords that might indicate a new section
    val sectionIndicators = listOf(
        "introduction", "background", "summary", "conclusion", "analysis", 
        "results", "findings", "method", "methodology", "discussion", 
        "recommendations", "overview", "context", "key points"
    )
    
    // Create a simple tree structure
    val topics = mutableListOf<MindMapNode>()
    
    var currentTopic: String = ""
    val currentSubtopics = mutableListOf<String>()
    
    sentences.drop(1).forEach { sentence ->
        // Check if this sentence looks like a main topic
        val startsWithKeyword = commonKeywords.any { 
            sentence.lowercase().startsWith(it) 
        }
        
        // Check if it contains section indicators
        val hasSectionIndicator = sectionIndicators.any {
            sentence.lowercase().contains(it)
        }
        
        val isShort = sentence.length < 100
        val couldBeHeading = sentence.length < 60 && !sentence.contains(",")
        
        if (startsWithKeyword || hasSectionIndicator || couldBeHeading) {
            // If we already have a topic with subtopics, add it to our list
            if (currentTopic.isNotBlank() && currentSubtopics.isNotEmpty()) {
                topics.add(
                    MindMapNode(
                        content = currentTopic,
                        children = currentSubtopics.map { subtopic -> 
                            MindMapNode(content = subtopic, level = 1) 
                        }
                    )
                )
                currentSubtopics.clear()
            }
            
            // This is our new topic
            currentTopic = sentence
        } else if (currentTopic.isNotBlank()) {
            // This is a subtopic of the current topic
            // For long sentences, try to split further
            if (sentence.length > 120 && sentence.contains(",")) {
                val parts = sentence.split(", ")
                if (parts.size > 1) {
                    // Use first part as subtopic and others as tertiary
                    val mainSubtopic = parts.first()
                    val tertiaryTopics = parts.drop(1).map { it.trim() }
                    
                    currentSubtopics.add(mainSubtopic)
                    
                    // Add tertiary topics as a separate structure
                    if (tertiaryTopics.isNotEmpty()) {
                        // Create multiple sibling nodes instead of hierarchical ones
                        tertiaryTopics.forEach { tertiary ->
                            currentSubtopics.add(tertiary)
                        }
                    }
                } else {
                    currentSubtopics.add(sentence)
                }
            } else {
                currentSubtopics.add(sentence)
            }
        } else {
            // No topic yet, so this becomes our first topic
            currentTopic = sentence
        }
    }
    
    // Add the last topic if it exists
    if (currentTopic.isNotBlank()) {
        topics.add(
            MindMapNode(
                content = currentTopic,
                children = currentSubtopics.map { 
                    if (it is String) MindMapNode(content = it, level = 1) 
                    else it as MindMapNode
                }
            )
        )
    }
    
    // Create the mind map with a root node and the topics as children
    return MindMap(
        title = "Analysis: ${title.take(40)}${if (title.length > 40) "..." else ""}",
        subject = "Auto-generated",
        rootNode = MindMapNode(
            content = title,
            children = topics,
            expanded = true
        )
    )
}