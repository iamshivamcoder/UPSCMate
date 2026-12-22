package com.example.upscmate.ui.screens.study.mindmap

import timber.log.Timber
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.upscmate.data.model.Result.Error
import com.example.upscmate.data.model.Result.Success
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.ui.components.common.chips.SelectableChip
import com.example.upscmate.ui.components.study.mindmap.HierarchicalMindMapLayout
import com.example.upscmate.ui.components.study.mindmap.MindMapComponents
import com.example.upscmate.ui.components.study.mindmap.MindMapInteractionArea
import com.example.upscmate.ui.components.study.mindmap.RadialMindMapLayout
import com.example.upscmate.ui.components.study.mindmap.TreeMindMapLayout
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
    onBackClick: () -> Unit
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
                    contentDescription = if (isFlowchart) "View Flowchart Information" else "View Mind Map Information",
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
                contentDescription = "Mind Map Icon",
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

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGenerateFromTextClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TextSnippet,
                    contentDescription = "Generate AI Mind Map",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Mind Map")
            }

            OutlinedButton(
                onClick = onCreateMapClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                ),
                border = BorderStroke(1.dp, ThemeConfig.AppColors.study)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Mind Map",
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
fun EmptyMindMapState(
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

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState.state
    val maps = uiState.maps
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
    var maxDepth by remember { mutableIntStateOf(4) }
    var maxNodesPerLevel by remember { mutableIntStateOf(7) }
    var summarizeText by remember { mutableStateOf(true) }
    var isFlowchart by remember { mutableStateOf(false) }

    // Helper function to extract JSON from a response that might contain explanatory text
    fun extractJsonFromResponse(response: String): String {
        // Clean up the response - remove markdown code blocks if present
        var cleanedResponse = response.trim()
        if (cleanedResponse.startsWith("```json")) {
            cleanedResponse = cleanedResponse.removePrefix("```json")
        } else if (cleanedResponse.startsWith("```")) {
            cleanedResponse = cleanedResponse.removePrefix("```")
        }
        if (cleanedResponse.endsWith("```")) {
            cleanedResponse = cleanedResponse.removeSuffix("```")
        }
        cleanedResponse = cleanedResponse.trim()

        // Try to find JSON within the response
        val jsonStartIndex = cleanedResponse.indexOf("{")
        val jsonEndIndex = cleanedResponse.lastIndexOf("}")

        if (jsonStartIndex >= 0 && jsonEndIndex > jsonStartIndex) {
            val extractedJson = cleanedResponse.substring(jsonStartIndex, jsonEndIndex + 1)
            // Validate that it's balanced JSON
            if (extractedJson.count { it == '{' } == extractedJson.count { it == '}' }) {
                return extractedJson
            }
        }

        // If no valid JSON structure is found, create a basic one
        timber.log.Timber.w("Could not extract valid JSON from AI response, using fallback")
        return """
            {
              "content": "Generated Topic",
              "children": [
                {
                  "content": "Could not parse AI response. Please try again with different text.",
                  "children": []
                }
              ]
            }
        """.trimIndent()
    }

    // Helper function to parse a node and its children from JSON
    fun parseNodeFromJson(jsonNode: JSONObject): MindMapNode {
        // Safely get content with fallback
        val content = try {
            if (jsonNode.has("content")) {
                jsonNode.getString("content")
            } else if (jsonNode.has("title")) {
                jsonNode.getString("title")
            } else if (jsonNode.has("text")) {
                jsonNode.getString("text")
            } else {
                "Unnamed Node"
            }
        } catch (e: Exception) {
            timber.log.Timber.w(e, "Error parsing node content")
            "Unnamed Node"
        }

        val nodeId = System.currentTimeMillis() + (0..999).random() // Add randomness to avoid ID collisions

        val childrenArray = try {
            when {
                jsonNode.has("children") -> jsonNode.getJSONArray("children")
                jsonNode.has("nodes") -> jsonNode.getJSONArray("nodes")
                jsonNode.has("subtopics") -> jsonNode.getJSONArray("subtopics")
                else -> null
            }
        } catch (e: Exception) {
            timber.log.Timber.w(e, "Error parsing children array")
            null
        }

        val children = mutableListOf<MindMapNode>()

        if (childrenArray != null && childrenArray.length() > 0) {
            for (i in 0 until childrenArray.length()) {
                try {
                    val childJson = childrenArray.getJSONObject(i)
                    val childNode = parseNodeFromJson(childJson)
                    children.add(childNode.copy(parentId = nodeId))
                } catch (e: Exception) {
                    timber.log.Timber.w(e, "Error parsing child node at index $i")
                    // Skip malformed child nodes instead of failing completely
                }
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
        return try {
            // Create a root node from the JSON content
            val jsonObject = JSONObject(jsonString)
            parseNodeFromJson(jsonObject)
        } catch (e: org.json.JSONException) {
            timber.log.Timber.e(e, "JSON parsing error: ${e.message}")
            // Return a meaningful fallback node
            MindMapNode(
                id = System.currentTimeMillis(),
                content = "Mind Map",
                children = listOf(
                    MindMapNode(
                        id = System.currentTimeMillis() + 1,
                        content = "The AI response couldn't be parsed into a mind map. This might be due to an unusual response format. Please try again."
                    )
                )
            )
        } catch (e: Exception) {
            timber.log.Timber.e(e, "Unexpected error parsing mind map: ${e.message}")
            MindMapNode(
                id = System.currentTimeMillis(),
                content = "Main Topic",
                children = listOf(
                    MindMapNode(
                        id = System.currentTimeMillis() + 1,
                        content = "An error occurred while creating the mind map. Please try again with different text."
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
                    is Success -> { // Now uses imported Success
                        val responseText = result.data // Now uses imported data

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
                    is Error -> { // Now uses imported Error
                        snackbarHostState.showSnackbar("Error: ${(result).exception.message ?: "Unknown error"}") // Access exception.message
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
                    onGenerateFromTextClick = { showTextInputDialog = true }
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Tree view button
                            OutlinedButton(
                                onClick = { selectedLayout = "tree" },
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedLayout == "tree") 
                                        ThemeConfig.AppColors.study 
                                    else 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = ThemeConfig.AppColors.study,
                                    containerColor = if (selectedLayout == "tree") 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.1f) 
                                    else 
                                        MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                            ) {
                                Text(
                                    text = "Tree",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            
                            // Radial view button
                            OutlinedButton(
                                onClick = { selectedLayout = "radial" },
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedLayout == "radial") 
                                        ThemeConfig.AppColors.study 
                                    else 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = ThemeConfig.AppColors.study,
                                    containerColor = if (selectedLayout == "radial") 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.1f) 
                                    else 
                                        MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                            ) {
                                Text(
                                    text = "Radial",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            
                            // Hierarchical view button
                            OutlinedButton(
                                onClick = { selectedLayout = "hierarchical" },
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedLayout == "hierarchical") 
                                        ThemeConfig.AppColors.study 
                                    else 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = ThemeConfig.AppColors.study,
                                    containerColor = if (selectedLayout == "hierarchical") 
                                        ThemeConfig.AppColors.study.copy(alpha = 0.1f) 
                                    else 
                                        MaterialTheme.colorScheme.surface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                            ) {
                                Text(
                                    text = "Hierarchy",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isFlowchart) "Flowchart Visualization Mode" else "Mind Map Visualization Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFlowchart) ThemeConfig.AppColors.creativity else ThemeConfig.AppColors.study,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SelectableChip(
                            selected = selectedColorScheme == "default",
                            onClick = { selectedColorScheme = "default" },
                            label = "Default",
                            color = ThemeConfig.AppColors.study,
                            modifier = Modifier.weight(1f)
                        )

                        SelectableChip(
                            selected = selectedColorScheme == "vibrant",
                            onClick = { selectedColorScheme = "vibrant" },
                            label = "Vibrant",
                            color = ThemeConfig.AppColors.important,
                            modifier = Modifier.weight(1f)
                        )

                        SelectableChip(
                            selected = selectedColorScheme == "pastels",
                            onClick = { selectedColorScheme = "pastels" },
                            label = "Pastels",
                            color = ThemeConfig.AppColors.creativity,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val currentMap = state.currentMap
                            if (currentMap != null) {
                                val node = currentMap.rootNode
                                MindMapInteractionArea(
                                    minScale = 0.5f,
                                    maxScale = 2.5f,
                                    initialScale = 1f
                                ) {
                                    when (selectedLayout.lowercase()) {
                                        "radial" -> {
                                            // Use radial layout with beautiful visualization
                                            RadialMindMapLayout(
                                                node = node,
                                                isSelected = node.id == state.selectedNode?.id,
                                                onNodeClick = { viewModel.selectNode(it) },
                                                onNodeEdit = { _ -> viewModel.showNodeEditDialog() },
                                                onNodeExpand = { viewModel.toggleNode(it) },
                                                onAddChild = { viewModel.showAddNodeDialog(it) }
                                            )
                                        }
                                        "hierarchical" -> {
                                            // Use enhanced hierarchical layout with better spacing
                                            HierarchicalMindMapLayout(
                                                node = node,
                                                isSelected = node.id == state.selectedNode?.id,
                                                onNodeClick = { viewModel.selectNode(it) },
                                                onNodeEdit = { _ -> viewModel.showNodeEditDialog() },
                                                onNodeExpand = { viewModel.toggleNode(it) },
                                                onAddChild = { viewModel.showAddNodeDialog(it) },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        else -> {
                                            // Use our new organic tree layout for better visualization
                                            TreeMindMapLayout(
                                                node = node,
                                                isSelected = node.id == state.selectedNode?.id,
                                                onNodeClick = { viewModel.selectNode(it) },
                                                onNodeEdit = { _ -> viewModel.showNodeEditDialog() },
                                                onNodeExpand = { viewModel.toggleNode(it) },
                                                onAddChild = { viewModel.showAddNodeDialog(it) },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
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
            MindMapComponents.AddNodeDialog(
                content = state.tempNodeContent,
                onContentChange = viewModel::updateTempNodeContent,
                onDismiss = viewModel::hideAddNodeDialog,
                onConfirm = viewModel::addChildNode
            )
        }

        // Text Analysis Dialog
        if (showTextInputDialog) {
            MindMapComponents.TextAnalysisDialog(
                text = textInput,
                onTextChange = { textInput = it },
                onDismiss = { showTextInputDialog = false },
                onAnalyze = { generateMindMapFromText() },
                isGenerating = isGenerating,
                maxDepth = maxDepth,
                maxNodesPerLevel = maxNodesPerLevel,
                summarizeText = summarizeText,
                selectedLayout = selectedLayout,
                onMaxDepthChanged = { maxDepth = it },
                onMaxNodesPerLevelChanged = { maxNodesPerLevel = it },
                onSummarizeTextChanged = { summarizeText = it },
                onSelectedLayoutChanged = { selectedLayout = it }
            )
        }
    }
}