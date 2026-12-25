package com.example.upscmate.ui.screens.syllabus.topic

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.example.upscmate.data.model.syllabus.ResourceData
import com.example.upscmate.ui.components.common.buttons.IconButton
import com.example.upscmate.ui.components.common.content.ContentRendererFactory
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.EnhancedSubtopicContent
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusTopicViewModel
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    topicId: Long,
    onBackClick: () -> Unit,
    onTopicClick: (Long) -> Unit = {},
    viewModel: SyllabusTopicViewModel = hiltViewModel()
) {
    // Load topic data when screen is displayed
    LaunchedEffect(topicId) {
        viewModel.loadTopicDetails(topicId)
    }

    // Collect UI state
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topic = uiState.currentTopic
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        val message = uiState.feedbackMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    val safeProgress = (uiState.progress ?: 0f).let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
    var sliderProgress by remember(topicId) { mutableFloatStateOf(safeProgress) }
    LaunchedEffect(safeProgress) {
        sliderProgress = safeProgress
    }

    // Revision dialog state
    var showRevisionDialog by remember { mutableStateOf(false) }
    var confidenceLevel by remember { mutableFloatStateOf(0.5f) }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = topic?.name ?: "Topic Details",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    if (topic != null) {
                        androidx.compose.material3.IconButton(onClick = { viewModel.toggleFlag() }) {
                            Icon(
                                imageVector = if (uiState.isFlagged) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (uiState.isFlagged) "Remove bookmark" else "Bookmark topic",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = if (topic != null && !uiState.isLoading) Alignment.TopCenter else Alignment.Center
        ) {
            if (uiState.isLoading) {
                LoadingSpinner(message = "Loading topic details...")
            } else if (topic != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(16.dp)
                ) {
                    // Topic Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = topic.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            if (!topic.description.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = topic.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Progress indicator & interactive slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progress: ${(sliderProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (uiState.isCompleted) "Completed" else if (safeProgress > 0f) "In Progress" else "Not Started",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (uiState.isCompleted) ThemeConfig.AppColors.study else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { sliderProgress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Slider(
                                value = sliderProgress,
                                onValueChange = { sliderProgress = it.coerceIn(0f, 1f) },
                                onValueChangeFinished = {
                                    viewModel.updateTopicProgress(sliderProgress)
                                },
                                valueRange = 0f..1f,
                                steps = 9,
                                enabled = !uiState.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Mark complete toggle button
                            if (uiState.isCompleted) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleCompleted() },
                                    enabled = !uiState.isSaving,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = ThemeConfig.AppColors.study,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text("Completed (Tap to Undo)")
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.toggleCompleted() },
                                    enabled = !uiState.isSaving,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ThemeConfig.AppColors.study
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text("Mark as Complete")
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Add revision button
                            Button(
                                onClick = { showRevisionDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThemeConfig.AppColors.memory
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text("Schedule for Revision")
                            }
                        }
                    }

                    if (uiState.childTopics.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Subtopics (${uiState.childTopics.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                uiState.childTopics.forEachIndexed { index, child ->
                                    val childCompleted = child.status == TopicStatus.COMPLETED
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onTopicClick(child.id) }
                                            .padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (childCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (childCompleted) ThemeConfig.AppColors.study else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = child.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (index < uiState.childTopics.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Content Section
                    val contentBlocks = remember(topic.contentJson) { parseContentBlocks(topic.contentJson) }
                    val resources = remember(topic.resourcesJson) { parseResources(topic.resourcesJson) }
                    val rendererFactory = remember { ContentRendererFactory() }
                    val uriHandler = LocalUriHandler.current

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Content",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Convert topic data to JSON for EnhancedSubtopicContent
                            val topicJson = remember(topic) { convertTopicToJson(topic) }

                            when {
                                contentBlocks.isNotEmpty() -> {
                                    contentBlocks.forEachIndexed { index, block ->
                                        rendererFactory.RenderContent(
                                            contentBlock = block,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (index < contentBlocks.lastIndex) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                        }
                                    }
                                }
                                !topic.subSubtopics.isNullOrEmpty() -> {
                                    EnhancedSubtopicContent(
                                        subtopicJson = topicJson,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                !topic.content.isNullOrBlank() -> {
                                    Text(text = topic.content)
                                }
                                else -> {
                                    Text(
                                        text = "No detailed content available for this topic",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (resources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Resources",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                resources.forEachIndexed { index, resource ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = resource.url.isNotBlank()) {
                                                runCatching { uriHandler.openUri(resource.url) }
                                            }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = resource.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            resource.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = notes,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (resource.url.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = "Open resource",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    if (index < resources.lastIndex) {
                                        HorizontalDivider()
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (uiState.error != null) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.error ?: "Failed to load topic details",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadTopicDetails(topicId) }) {
                        Text("Retry")
                    }
                }
            } else {
                Text(
                    text = "No topic found with ID: $topicId",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }

    // Revision scheduling dialog
    if (showRevisionDialog && topic != null) {
        AlertDialog(
            onDismissRequest = { showRevisionDialog = false },
            title = {
                Text(
                    text = "Schedule for Revision",
                    color = ThemeConfig.AppColors.memory
                )
            },
            text = {
                Column {
                    Text("How confident are you with this topic?")

                    Slider(
                        value = confidenceLevel,
                        onValueChange = { confidenceLevel = it },
                        valueRange = 0f..1f,
                        steps = 9,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Not confident", style = MaterialTheme.typography.bodySmall)
                        Text("Very confident", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.scheduleTopicRevision(topic.id, confidenceLevel)
                        showRevisionDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.memory
                    )
                ) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevisionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/**
 * Helper function to convert a topic entity to JSON string format
 * that can be used by EnhancedSubtopicContent
 */
private fun convertTopicToJson(topic: com.example.upscmate.domain.model.syllabus.Topic): String {
    val jsonObject = JSONObject()

    // First check if topic has attributes (new format)
    val subSubtopics = topic.subSubtopics

    if (subSubtopics != null && subSubtopics.isNotEmpty()) {
        val subSubtopicsArray = org.json.JSONArray()

        // Convert each subSubtopic with attributes
        subSubtopics.forEach { subSubtopic ->
            val subSubtopicJson = JSONObject()
            subSubtopicJson.put("name", subSubtopic.name)

            if (subSubtopic.attributes != null && subSubtopic.attributes.isNotEmpty()) {
                val attributesArray = org.json.JSONArray()
                subSubtopic.attributes.forEach { attribute ->
                    attributesArray.put(attribute)
                }
                subSubtopicJson.put("attributes", attributesArray)
            }

            subSubtopicsArray.put(subSubtopicJson)
        }

        jsonObject.put("subSubtopics", subSubtopicsArray)
    } // Fallback to legacy format
    else if (topic.content != null) {
        jsonObject.put("content", topic.content)
    }

    return jsonObject.toString()
}

private val topicDetailMoshi: Moshi by lazy {
    Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
}

private val contentBlocksAdapter by lazy {
    val type = Types.newParameterizedType(List::class.java, ContentBlock::class.java)
    topicDetailMoshi.adapter<List<ContentBlock>>(type)
}

private val resourcesAdapter by lazy {
    val type = Types.newParameterizedType(List::class.java, ResourceData::class.java)
    topicDetailMoshi.adapter<List<ResourceData>>(type)
}

internal fun parseContentBlocks(json: String?): List<ContentBlock> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { contentBlocksAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
}

internal fun parseResources(json: String?): List<ResourceData> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { resourcesAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
}
