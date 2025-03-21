package com.example.upscmate.ui.screens.study.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.domain.util.Result
import com.example.upscmate.ui.components.common.SelectableChip
import com.example.upscmate.ui.components.study.MindMapComponents
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.MindMapViewModel
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.launch
import org.json.JSONObject

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AIRepositoryEntryPoint {
    fun getAIRepository(): AIRepository
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapScreen(
    navController: NavController,
    viewModel: MindMapViewModel = hiltViewModel(),
    initialText: String? = null
) {
    val context = LocalContext.current
    val aiRepository: AIRepository = remember {
        EntryPointAccessors.fromApplication(
            context,
            AIRepositoryEntryPoint::class.java
        ).getAIRepository()
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val maps by viewModel.maps.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Track text input for the text analysis feature
    var showTextInputDialog by remember { mutableStateOf(initialText != null) }
    var textInput by remember { mutableStateOf(initialText ?: "") }
    var isGenerating by remember { mutableStateOf(initialText != null) }

    // Options for customizing mind map generation
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var maxDepth by remember { mutableStateOf(4) }
    var maxNodesPerLevel by remember { mutableStateOf(7) }
    var summarizeText by remember { mutableStateOf(true) }
    var selectedLayout by remember { mutableStateOf("radial") } // tree, radial, or hierarchical

    // Helper function to extract JSON from a response that might contain explanatory text
    fun extractJsonFromResponse(response: String): String {
        // Try to find JSON within the response
        val jsonStartIndex = response.indexOf("{")
        val jsonEndIndex = response.lastIndexOf("}")

        if (jsonStartIndex >= 0 && jsonEndIndex > jsonStartIndex) {
            return response.substring(jsonStartIndex, jsonEndIndex + 1)
        }

        // If no JSON structure is found, create a basic one
        return """
            {
              "content": "Generated Topic",
              "children": [
                {
                  "content": "Could not parse response properly",
                  "children": []
                }
              ]
            }
        """.trimIndent()
    }

    // Helper function to parse a node and its children from JSON
    fun parseNodeFromJson(jsonNode: JSONObject): MindMapNode {
        val content = jsonNode.getString("content")
        val nodeId = System.currentTimeMillis()

        val childrenArray =
            if (jsonNode.has("children")) jsonNode.getJSONArray("children") else null
        val children = mutableListOf<MindMapNode>()

        if (childrenArray != null && childrenArray.length() > 0) {
            for (i in 0 until childrenArray.length()) {
                val childJson = childrenArray.getJSONObject(i)
                val childNode = parseNodeFromJson(childJson)
                children.add(childNode.copy(parentId = nodeId))
            }
        }

        return MindMapNode(
            id = nodeId,
            content = content,
            children = children,
            isExpanded = true
        )
    }

    // Function to parse AI-generated mind map content
    fun parseMindMapFromJson(jsonString: String): MindMapNode? {
        try {
            // Create a root node from the JSON content
            val jsonObject = JSONObject(jsonString)
            return parseNodeFromJson(jsonObject)
        } catch (e: Exception) {
            // Fall back to simple parsing if JSON parsing fails
            return MindMapNode(
                id = System.currentTimeMillis(),
                content = "Main Topic",
                children = listOf(
                    MindMapNode(
                        id = System.currentTimeMillis() + 1,
                        content = "Failed to parse AI response properly. Please try again."
                    )
                )
            )
        }
    }

    // Function to generate a mind map from text input using AI
    fun generateMindMapFromText() {
        if (textInput.isBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Please enter some text to analyze")
            }
            return
        }

        isGenerating = true

        scope.launch {
            try {
                // Create options map based on user selections
                val options = mapOf(
                    "maxDepth" to maxDepth,
                    "maxNodesPerLevel" to maxNodesPerLevel,
                    "summarize" to summarizeText,
                    "layout" to selectedLayout
                )

                val prompt = """
                    Create a detailed hierarchical mind map from the following text. The mind map should:
                    1. Identify the main topic/concept
                    2. Create logical branches and sub-branches that organize the information
                    3. Use precise, concise language (max 5-6 words per node)
                    4. Include important facts, dates, and concepts from the text
                    5. Return the mind map as a JSON structure with "content" and "children" fields
                    
                    IMPORTANT: Your response must be in valid JSON format with the following structure:
                    {
                      "content": "Main Topic",
                      "children": [
                        {
                          "content": "Subtopic 1",
                          "children": [
                            { "content": "Point 1" },
                            { "content": "Point 2" }
                          ]
                        },
                        {
                          "content": "Subtopic 2",
                          "children": []
                        }
                      ]
                    }
                    
                    Don't include any explanatory text or markdown formatting - ONLY the JSON mind map structure.
                    
                    Text to analyze:
                    $textInput
                    
                    Options:
                    maxDepth: $maxDepth
                    maxNodesPerLevel: $maxNodesPerLevel
                    summarize: $summarizeText
                    layout: $selectedLayout
                """.trimIndent()

                // Use AIRepository instead of direct Gemini model
                val result = aiRepository.askUPSCQuestion(prompt)
                when (result) {
                    is Result.Success -> {
                        val responseText = result.data
                        
                        // Extract JSON from the response if it's not already in pure JSON format
                        val jsonString = extractJsonFromResponse(responseText)
                        
                        // Parse the JSON and create a mind map
                        val rootNode = parseMindMapFromJson(jsonString)

                        if (rootNode != null) {
                            val title = textInput.lines().firstOrNull() ?: "Generated Mind Map"
                            val shortTitle =
                                if (title.length > 40) title.substring(0, 37) + "..." else title

                            val generatedMap = MindMap(
                                id = System.currentTimeMillis(),
                                title = shortTitle,
                                subject = "AI Generated",
                                topic = "Mind Map",
                                rootNode = rootNode
                            )

                            viewModel.createFromTextAnalysis(generatedMap)

                            // Close the dialog and reset input
                            showTextInputDialog = false
                            textInput = ""
                            showAdvancedOptions = false

                            // Show success message
                            snackbarHostState.showSnackbar("Mind map successfully created!")
                        } else {
                            snackbarHostState.showSnackbar("Failed to generate mind map. Please try again.")
                        }
                    }
                    is Result.Error -> {
                        snackbarHostState.showSnackbar("Error: ${result.message}")
                    }
                    else -> {
                        snackbarHostState.showSnackbar("Unexpected error occurred")
                    }
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Error: ${e.message ?: "Unknown error occurred"}")
            } finally {
                isGenerating = false
            }
        }
    }

    // Auto-generate mind map if initialText is provided
    LaunchedEffect(initialText) {
        if (initialText != null && initialText.isNotBlank()) {
            generateMindMapFromText()
        }
    }

    // Text Analysis Dialog composable
    @Composable
    fun TextAnalysisDialog(
        text: String,
        onTextChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onAnalyze: () -> Unit,
        isGenerating: Boolean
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
                        text = "Enter text to analyze and generate a visual mind map structure:",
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

                    Spacer(modifier = Modifier.height(8.dp))

                    // Advanced options section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Advanced Options",
                            style = MaterialTheme.typography.titleSmall,
                            color = ThemeConfig.AppColors.study
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = showAdvancedOptions,
                            onCheckedChange = { showAdvancedOptions = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ThemeConfig.AppColors.study,
                                checkedTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                            )
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedOptions) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Mind map depth slider
                            Text(
                                "Maximum Hierarchy Depth: $maxDepth",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = maxDepth.toFloat(),
                                onValueChange = { maxDepth = it.toInt() },
                                valueRange = 2f..6f,
                                steps = 3,
                                colors = SliderDefaults.colors(
                                    thumbColor = ThemeConfig.AppColors.study,
                                    activeTrackColor = ThemeConfig.AppColors.study
                                )
                            )

                            // Nodes per level slider
                            Text(
                                "Max Nodes Per Level: $maxNodesPerLevel",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Slider(
                                value = maxNodesPerLevel.toFloat(),
                                onValueChange = { maxNodesPerLevel = it.toInt() },
                                valueRange = 3f..10f,
                                steps = 6,
                                colors = SliderDefaults.colors(
                                    thumbColor = ThemeConfig.AppColors.study,
                                    activeTrackColor = ThemeConfig.AppColors.study
                                )
                            )

                            // Layout selection
                            Text("Mind Map Layout:", style = MaterialTheme.typography.bodySmall)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SelectableChip(
                                    selected = selectedLayout == "tree",
                                    onClick = { selectedLayout = "tree" },
                                    label = "Tree",
                                    color = ThemeConfig.AppColors.study
                                )
                                SelectableChip(
                                    selected = selectedLayout == "radial",
                                    onClick = { selectedLayout = "radial" },
                                    label = "Radial",
                                    color = ThemeConfig.AppColors.study
                                )
                                SelectableChip(
                                    selected = selectedLayout == "hierarchical",
                                    onClick = { selectedLayout = "hierarchical" },
                                    label = "Hierarchical",
                                    color = ThemeConfig.AppColors.study
                                )
                            }

                            // Text summarization toggle
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Smart Summarization",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = summarizeText,
                                    onCheckedChange = { summarizeText = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ThemeConfig.AppColors.study,
                                        checkedTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onAnalyze,
                    enabled = !isGenerating && text.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isGenerating) "Generating..." else "Generate Mind Map")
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
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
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
                            Icons.AutoMirrored.Filled.TextSnippet,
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
            if (maps.isEmpty()) {
                EmptyMindMapState(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize(),
                    onCreateMapClick = viewModel::showCreateMapDialog,
                    onGenerateFromTextClick = { showTextInputDialog = true }
                )
            } else {
                MindMapComponents.MindMapList(
                    mindMaps = maps,
                    onMapSelected = viewModel::selectMap,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        } else {
            MindMapComponents.MindMapContent(
                state = state,
                onNodeClick = { node -> viewModel.selectNode(node) },
                onNodeEdit = { node -> viewModel.showNodeEditDialog() },
                onNodeExpand = { node -> viewModel.toggleNode(node) },
                onAddChild = { node -> viewModel.showAddNodeDialog(node) },
                modifier = Modifier.padding(paddingValues),
                layout = selectedLayout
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
                onAnalyze = { generateMindMapFromText() },
                isGenerating = isGenerating
            )
        }
    }
}

@Composable
private fun EmptyMindMapState(
    modifier: Modifier = Modifier,
    onCreateMapClick: () -> Unit = {},
    onGenerateFromTextClick: () -> Unit = {}
) {
    Box(
        modifier = modifier.padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountTree,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No Mind Maps Yet",
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.study
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Create your first mind map or generate one from text",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = ThemeConfig.AppColors.getTextColor(false)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onGenerateFromTextClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    ),
                    border = BorderStroke(1.dp, ThemeConfig.AppColors.study)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextSnippet,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate from Text")
                }

                OutlinedButton(
                    onClick = onCreateMapClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    ),
                    border = BorderStroke(1.dp, ThemeConfig.AppColors.study)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create Mind Map")
                }
            }
        }
    }
}