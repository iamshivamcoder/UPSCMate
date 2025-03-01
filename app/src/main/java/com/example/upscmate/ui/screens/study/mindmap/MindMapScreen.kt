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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.MindMapViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
// Additional icon imports
import androidx.compose.material.icons.outlined.AutoGraph
// Import MindMapComponents 
import com.example.upscmate.ui.components.study.mindmap.MindMapComponents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapScreen(
    navController: NavController,
    viewModel: MindMapViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val maps by viewModel.maps.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    
    // Track text input for the text analysis feature
    var showTextInputDialog by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf("") }

    // Text Analysis Dialog composable
    @Composable
    fun TextAnalysisDialog(
        text: String,
        onTextChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onAnalyze: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { 
                Text(
                    text = "Generate Mind Map from Text",
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Enter text to analyze and generate a mind map structure:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    OutlinedTextField(
                        value = text,
                        onValueChange = onTextChange,
                        label = { Text("Text Content") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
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
                    onClick = onAnalyze,
                    enabled = text.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Generate")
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
                        onClick = viewModel::showCreateMapDialog,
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
            MindMapComponents.MindMapList(
                mindMaps = maps,
                onMapSelected = viewModel::selectMap,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            MindMapComponents.MindMapContent(
                state = state,
                onNodeClick = { node -> viewModel.selectNode(node) },
                onNodeEdit = { node -> viewModel.showNodeEditDialog() },
                onNodeExpand = { node -> viewModel.toggleNode(node) },
                onAddChild = { node -> viewModel.showAddNodeDialog(node) },
                modifier = Modifier.padding(paddingValues)
            )
        }

        // Create Map Dialog
        if (state.isCreatingMap) {
            MindMapComponents.CreateMapDialog(
                title = state.tempMapTitle,
                subject = state.tempMapSubject,
                topic = state.tempMapTopic,
                onTitleChange = viewModel::updateTempMapTitle,
                onSubjectChange = viewModel::updateTempMapSubject,
                onTopicChange = viewModel::updateTempMapTopic,
                onDismiss = viewModel::hideCreateMapDialog,
                onConfirm = viewModel::createNewMap
            )
        }

        // Edit Node Dialog
        if (state.isEditing) {
            MindMapComponents.EditNodeDialog(
                content = state.editingContent,
                onContentChange = viewModel::updateNodeContent,
                onDismiss = viewModel::hideNodeEditDialog,
                onConfirm = viewModel::saveNodeEdit
            )
        }

        // Add Node Dialog
        if (state.isAddingNode) {
            AlertDialog(
                onDismissRequest = viewModel::hideAddNodeDialog,
                title = { 
                    Text(
                        text = "Add New Node",
                        color = ThemeConfig.AppColors.study
                    )
                },
                text = {
                    OutlinedTextField(
                        value = state.tempNodeContent,
                        onValueChange = viewModel::updateTempNodeContent,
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
                        onClick = viewModel::addChildNode,
                        enabled = state.tempNodeContent.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.study
                        )
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::hideAddNodeDialog,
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
                        // Create a simple mind map with the text as the title
                        val rootNode = MindMapNode(
                            id = System.currentTimeMillis(),
                            content = textInput.lines().firstOrNull() ?: "Generated Map"
                        )
                        
                        val generatedMap = MindMap(
                            id = System.currentTimeMillis(),
                            title = textInput.lines().firstOrNull() ?: "Generated Map",
                            subject = "Generated",
                            topic = "Text Analysis",
                            rootNode = rootNode
                        )
                        
                        viewModel.createFromTextAnalysis(generatedMap)
                    }
                    
                    // Reset the text input
                    textInput = ""
                }
            )
        }
    }
}

// Removed MindMapList and MindMapContent definitions, they should be in MindMapComponents.kt