package com.example.upscmate.ui.screens.study.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
fun MindMapTopAppBar(
    title: String,
    isFlowchart: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (isFlowchart) ThemeConfig.AppColors.creativity else ThemeConfig.AppColors.study
    
    TopAppBar(
        title = { 
            Text(
                text = title,
                color = color,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, 
                    contentDescription = "Back",
                    tint = color
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(0),
            titleContentColor = color
        ),
        actions = {
            // Mind Map/Flowchart Icon
            IconButton(
                onClick = { /* Optional info dialog */ },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = if (isFlowchart) "Flowchart" else "Mind Map",
                    tint = color
                )
            }
        }
    )
}

@Composable
fun EmptyMindMapStateContent(
    onCreateMapClick: () -> Unit,
    onGenerateFromTextClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(ThemeConfig.AppColors.study.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountTree,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = ThemeConfig.AppColors.study
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No Mind Maps Yet",
            style = MaterialTheme.typography.titleLarge,
            color = ThemeConfig.AppColors.study
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create Your First Mind Map",
            style = MaterialTheme.typography.titleLarge,
            color = ThemeConfig.AppColors.study,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onGenerateFromTextClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Icon(
                    imageVector = Icons.Default.TextSnippet,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Mind Map")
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

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "AI-powered mind maps help you visualize complex topics with hierarchical structure",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color = ThemeConfig.AppColors.study.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun EnhancedEmptyMindMapState(
    modifier: Modifier = Modifier,
    onCreateMapClick: () -> Unit = {},
    onGenerateFromTextClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyMindMapStateContent(
                onCreateMapClick = onCreateMapClick,
                onGenerateFromTextClick = onGenerateFromTextClick
            )
        }
    }
}

@Composable
fun EmptyMindMapState(
    modifier: Modifier = Modifier,
    onCreateMapClick: () -> Unit = {},
) {
    Card(
        modifier = modifier
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyMindMapStateContent(
                onCreateMapClick = onCreateMapClick,
                onGenerateFromTextClick = {}
            )
        }
    }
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

    // Track layout type with radio options
    var selectedLayout by remember { mutableStateOf(if (initialText != null) "tree" else "radial") } // tree, radial, or hierarchical

    // Track color scheme for the mind map
    var selectedColorScheme by remember { mutableStateOf("default") } // default, vibrant, pastels, monochrome

    // Track text input for the text analysis feature
    var showTextInputDialog by remember { mutableStateOf(initialText != null) }
    var textInput by remember { mutableStateOf(initialText ?: "") }
    var isGenerating by remember { mutableStateOf(initialText != null) }

    // Options for customizing mind map generation
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var maxDepth by remember { mutableStateOf(4) }
    var maxNodesPerLevel by remember { mutableStateOf(7) }
    var summarizeText by remember { mutableStateOf(true) }
    var isFlowchart by remember { mutableStateOf(false) }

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
                    "layout" to selectedLayout,
                    "isFlowchart" to isFlowchart
                )

                val result = aiRepository.generateMindMapFromText(textInput, options)
                when (result) {
                    is Result.Success -> {
                        val responseText = result.data

                        // Extract JSON from the response if it's not already in pure JSON format
                        val jsonString = extractJsonFromResponse(responseText)

                        // Parse the JSON and create a mind map
                        val rootNode = parseMindMapFromJson(jsonString)

                        if (rootNode != null) {
                            // Use first line as title, but clean it up
                            val firstLine = textInput.lines().firstOrNull() ?: "Generated Mind Map"
                            val title = when {
                                firstLine.length > 60 -> firstLine.substring(0, 57) + "..."
                                firstLine.length < 10 -> "Mind Map: $firstLine"
                                else -> firstLine
                            }

                            // Get topic from the content of the root node
                            val topic = rootNode.content

                            val generatedMap = MindMap(
                                id = System.currentTimeMillis(),
                                title = title,
                                subject = "AI Generated",
                                topic = topic,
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

    // Extract flowchart parameter from navController and auto-generate mind map if initialText is provided
    LaunchedEffect(Unit) {
        val isFlowchartType =
            navController.currentBackStackEntry?.arguments?.getString("type") == "flowchart"
        isFlowchart = isFlowchartType

        if (isFlowchartType) {
            selectedLayout = "hierarchical"
        }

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
            onDismissRequest = { if (!isGenerating) onDismiss() },
            title = { 
                Text(
                    text = "Generate Mind Map from Text",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Enter text to analyze and generate a visual mind map structure:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Paste your study material, notes, or any text content below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeConfig.AppColors.textSecondary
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

                    if (text.length > 1000) {
                        Text(
                            text = "Note: Large amounts of text may take longer to process",
                            style = MaterialTheme.typography.bodySmall,
                            color = ThemeConfig.AppColors.warning
                        )
                    }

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
                            ),
                            modifier = Modifier.size(36.dp)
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
                                ),
                                modifier = Modifier.fillMaxWidth()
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
                                ),
                                modifier = Modifier.fillMaxWidth()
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
                                    color = ThemeConfig.AppColors.study,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                SelectableChip(
                                    selected = selectedLayout == "radial",
                                    onClick = { selectedLayout = "radial" },
                                    label = "Radial",
                                    color = ThemeConfig.AppColors.study,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                SelectableChip(
                                    selected = selectedLayout == "hierarchical",
                                    onClick = { selectedLayout = "hierarchical" },
                                    label = "Hierarchical",
                                    color = ThemeConfig.AppColors.study,
                                    modifier = Modifier.padding(horizontal = 4.dp)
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
                                    ),
                                    modifier = Modifier.size(36.dp)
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
                        containerColor = ThemeConfig.AppColors.study,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isGenerating) "Generating..." else "Generate Visual Mind Map")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text(if (isGenerating) "Generating..." else "Cancel")
                }
            }
        )
    }

    val colorScheme = when (selectedColorScheme) {
        "vibrant" -> ThemeConfig.AppColors.important
        "pastels" -> ThemeConfig.AppColors.creativity
        else -> ThemeConfig.AppColors.study
    }

    Scaffold(
        topBar = {
            MindMapTopAppBar(
                title = if (isFlowchart) "${state.currentMap?.title ?: "Flowchart"}" else state.currentMap?.title ?: "Mind Maps",
                isFlowchart = isFlowchart,
                onBackClick = { 
                    if (state.currentMap == null) navController.navigateUp()
                    else viewModel.exitMap()
                }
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

                // Main FAB - differs based on context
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
                } else {
                    // When viewing a mind map, show a FAB to add nodes
                    FloatingActionButton(
                        onClick = {
                        state.selectedNode?.let { viewModel.showAddNodeDialog(it) }
                                ?: state.currentMap?.rootNode?.let { viewModel.showAddNodeDialog(it) }
                        },
                        containerColor = ThemeConfig.AppColors.study
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add Node",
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
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    Text(
                        text = "Your Mind Maps",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.study,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                    )

                    MindMapComponents.MindMapList(
                        mindMaps = maps,
                        onMapSelected = viewModel::selectMap,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeConfig.AppColors.getSurfaceColor(1))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, top = 4.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        SelectableChip(
                            selected = selectedLayout == "tree",
                            onClick = { selectedLayout = "tree" },
                            label = "Tree View",
                            color = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        SelectableChip(
                            selected = selectedLayout == "radial",
                            onClick = { selectedLayout = "radial" },
                            label = "Radial View",
                            color = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        SelectableChip(
                            selected = selectedLayout == "hierarchical",
                            onClick = { selectedLayout = "hierarchical" },
                            label = "Hierarchical",
                            color = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    Text(
                        text = if (isFlowchart) "Flowchart Visualization Mode" else "Mind Map Visualization Mode",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isFlowchart) ThemeConfig.AppColors.creativity else ThemeConfig.AppColors.study,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 4.dp, bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelectableChip(
                            selected = selectedColorScheme == "default",
                            onClick = { selectedColorScheme = "default" },
                            label = "Default Colors",
                            color = ThemeConfig.AppColors.study,
                            modifier = Modifier.padding(end = 4.dp)
                        )

                        SelectableChip(
                            selected = selectedColorScheme == "vibrant",
                            onClick = { selectedColorScheme = "vibrant" },
                            label = "Vibrant",
                            color = ThemeConfig.AppColors.important,
                            modifier = Modifier.padding(end = 4.dp)
                        )

                        SelectableChip(
                            selected = selectedColorScheme == "pastels",
                            onClick = { selectedColorScheme = "pastels" },
                            label = "Pastels",
                            color = ThemeConfig.AppColors.creativity,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    val scrollState = rememberScrollState()
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .verticalScroll(scrollState)
                    ) {
                        state.currentMap?.rootNode?.let { node ->
                            when (selectedLayout.lowercase()) {
                                "radial" -> RadialMindMapNode(
                                    node = node,
                                    isSelected = node.id == state.selectedNode?.id,
                                    onNodeClick = { n -> viewModel.selectNode(n) },
                                    onNodeEdit = { n -> viewModel.showNodeEditDialog() },
                                    onNodeExpand = { n -> viewModel.toggleNode(n) },
                                    onAddChild = { n -> viewModel.showAddNodeDialog(n) }
                                )

                                "hierarchical" -> HierarchicalMindMapNode(
                                    node = node,
                                    isSelected = node.id == state.selectedNode?.id,
                                    onNodeClick = { n -> viewModel.selectNode(n) },
                                    onNodeEdit = { n -> viewModel.showNodeEditDialog() },
                                    onNodeExpand = { n -> viewModel.toggleNode(n) },
                                    onAddChild = { n -> viewModel.showAddNodeDialog(n) }
                                )

                                else -> MindMapNode(
                                    node = node,
                                    isSelected = node.id == state.selectedNode?.id,
                                    onNodeClick = { n -> viewModel.selectNode(n) },
                                    onNodeEdit = { n -> viewModel.showNodeEditDialog() },
                                    onNodeExpand = { n -> viewModel.toggleNode(n) },
                                    onAddChild = { n -> viewModel.showAddNodeDialog(n) }
                                )
                            }
                        }
                    }
                }
            }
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