package com.example.upscmate.ui.screens.syllabus

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.ui.components.common.CollapsibleSection
import com.example.upscmate.ui.components.common.buttons.PrimaryButton
import com.example.upscmate.ui.components.common.content.EmptyStateMessage
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import com.example.upscmate.util.syllabus.SyllabusConstants
import timber.log.Timber

private fun topicProgressFor(topic: TopicWithProgress): Float {
    val raw = when (topic.topic.subjectId) {
        in 1L..10L -> topic.prelimsProgress
        in 11L..20L -> topic.mainsProgress
        else -> (topic.prelimsProgress + topic.mainsProgress) / 2f
    }
    return if (raw.isFinite()) raw.coerceIn(0f, 1f) else 0f
}

@Composable
private fun TopicHierarchyCard(
    level: Int,
    topic: TopicWithProgress,
    subjectColor: Color,
    onTopicClick: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeLevel = level.coerceIn(1, 4)
    val indentation = 12.dp * (safeLevel - 1)
    val progress = topicProgressFor(topic)
    val isCompleted = topic.topic.status == TopicStatus.COMPLETED

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = indentation, bottom = 8.dp)
            .clickable(onClick = onTopicClick),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.08f * (1f / safeLevel))
        ),
        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Mark incomplete" else "Mark complete",
                        tint = if (isCompleted) subjectColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = topic.topic.name,
                    style = when (safeLevel) {
                        1 -> MaterialTheme.typography.titleMedium
                        2 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.bodyMedium
                    }.copy(fontWeight = FontWeight.Medium),
                    color = subjectColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = subjectColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = subjectColor
                    )
                }
            }

            if (topic.topic.description?.isNotBlank() == true) {
                Text(
                    text = topic.topic.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp, start = 36.dp)
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = subjectColor,
                trackColor = subjectColor.copy(alpha = 0.1f)
            )
        }
    }
}

private fun flattenHierarchy(topics: List<TopicWithProgress>): List<Pair<TopicWithProgress, Int>> {
    if (topics.isEmpty()) return emptyList()
    val byId = topics.associateBy { it.topic.id }
    val childrenByParent = topics.groupBy { it.topic.parentId }
    val visited = mutableSetOf<Long>()
    val result = mutableListOf<Pair<TopicWithProgress, Int>>()

    fun visit(item: TopicWithProgress, depth: Int) {
        if (!visited.add(item.topic.id)) return
        result.add(item to depth.coerceIn(1, 4))
        childrenByParent[item.topic.id]
            .orEmpty()
            .sortedBy { it.topic.id }
            .forEach { child -> visit(child, depth + 1) }
    }

    val roots = topics
        .filter { it.topic.parentId == null || it.topic.parentId !in byId }
        .sortedWith(compareBy({ it.topic.level }, { it.topic.id }))
    roots.forEach { visit(it, it.topic.level.coerceAtLeast(1)) }

    // Safety net for any disconnected cycles/orphans
    topics.forEach { item ->
        if (item.topic.id !in visited) visit(item, item.topic.level.coerceAtLeast(1))
    }
    return result
}

@Composable
private fun displayTopicHierarchy(
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onTopicClick: (Long) -> Unit,
    onToggleComplete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val flattened = remember(topics) { flattenHierarchy(topics) }

    Column(modifier = modifier) {
        flattened.forEach { (item, depth) ->
            TopicHierarchyCard(
                level = depth,
                topic = item,
                subjectColor = subjectColor,
                onTopicClick = { onTopicClick(item.topic.id) },
                onToggleComplete = { onToggleComplete(item.topic.id) }
            )
        }
    }
}

@Composable
fun TopicHierarchyList(
    subjectName: String,
    subjectProgress: Float,
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onSubjectClick: () -> Unit,
    onTopicClick: (Long) -> Unit,
    onToggleComplete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeProgress = if (subjectProgress.isFinite()) subjectProgress.coerceIn(0f, 1f) else 0f
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.5.dp, subjectColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSubjectClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subjectName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = subjectColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${topics.size} topics • ${(safeProgress * 100).toInt()}% done",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            displayTopicHierarchy(
                topics = topics,
                subjectColor = subjectColor,
                onTopicClick = onTopicClick,
                onToggleComplete = onToggleComplete
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    var isPreliminaryExpanded by remember { mutableStateOf(false) }
    var isMainsExpanded by remember { mutableStateOf(false) }
    var isOptionalExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        Timber.d("SyllabusScreen launched - loading all syllabus subjects")
        viewModel.loadAllSubjectsTopics()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.message) {
        val message = uiState.message
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    val searchResults = remember(searchQuery, uiState.topics) {
        val trimmed = searchQuery.trim()
        if (trimmed.isNotEmpty()) {
            uiState.topics.filter {
                it.topic.name.contains(trimmed, ignoreCase = true) ||
                    it.topic.description?.contains(trimmed, ignoreCase = true) == true
            }
        } else {
            emptyList()
        }
    }

    val (prelimsProgress, mainsProgress, optionalProgress) = remember(uiState.topics) {
        val prelimsTopics = uiState.topics.filter { it.topic.subjectId in 1L..10L }
        val mainsTopics = uiState.topics.filter { it.topic.subjectId in 11L..20L }
        val optionalTopics = uiState.topics.filter { it.topic.subjectId in 21L..30L }

        val prelimsPct = if (prelimsTopics.isNotEmpty()) prelimsTopics.map(::topicProgressFor).average().toFloat() else 0f
        val mainsPct = if (mainsTopics.isNotEmpty()) mainsTopics.map(::topicProgressFor).average().toFloat() else 0f
        val optionalPct = if (optionalTopics.isNotEmpty()) optionalTopics.map(::topicProgressFor).average().toFloat() else 0f

        Triple(prelimsPct, mainsPct, optionalPct)
    }

    val subjectColors = remember {
        mapOf(
            "History" to ThemeConfig.AppColors.history,
            "Geography" to ThemeConfig.AppColors.geography,
            "Polity" to ThemeConfig.AppColors.polity,
            "Economy" to ThemeConfig.AppColors.economy,
            "Environment" to ThemeConfig.AppColors.practice,
            "Science & Technology" to ThemeConfig.AppColors.research,
            "Current Affairs" to ThemeConfig.AppColors.memory,
            "CSAT" to ThemeConfig.AppColors.focus,
            "General Studies Paper I" to ThemeConfig.AppColors.history,
            "General Studies Paper II" to ThemeConfig.AppColors.polity,
            "General Studies Paper III" to ThemeConfig.AppColors.economy,
            "General Studies Paper IV" to ThemeConfig.AppColors.important,
            "Essay Paper" to ThemeConfig.AppColors.reading,
            "Governance" to ThemeConfig.AppColors.practice,
            "Psychology Paper I" to ThemeConfig.AppColors.focus,
            "Psychology Paper II" to ThemeConfig.AppColors.focus
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search Syllabus") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() })
                        )
                        LaunchedEffect(Unit) {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        }
                    } else {
                        Text("UPSC Syllabus")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSearchActive) {
                            keyboardController?.hide()
                            isSearchActive = false
                            searchQuery = ""
                        } else {
                            navController.navigateUp()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                actions = {
                    if (isSearchActive) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    } else {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = ThemeConfig.AppColors.study
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Update Syllabus",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.study,
                    navigationIconContentColor = ThemeConfig.AppColors.study
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.isLoading && uiState.topics.isEmpty()) {
                LoadingSpinner(message = "Loading syllabus data...")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
                ) {
                    if (uiState.error != null) {
                        item {
                            ErrorMessageCard(
                                errorMessage = uiState.error ?: "Unknown error",
                                onDismiss = { viewModel.onEvent(SyllabusEvent.ClearError) }
                            )
                        }
                    }

                    if (uiState.topics.isEmpty() && !uiState.isLoading) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                EmptyStateMessage(
                                    icon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            tint = ThemeConfig.AppColors.study,
                                            modifier = Modifier.size(64.dp)
                                        )
                                    },
                                    title = "No Syllabus Data Found",
                                    message = "Initialize your syllabus to start tracking your UPSC preparation"
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                PrimaryButton(
                                    text = "Initialize Syllabus",
                                    onClick = { viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson) },
                                    color = ThemeConfig.AppColors.study
                                )
                            }
                        }
                    } else {
                        item {
                            ProgressOverviewWidget(
                                onViewDetailsClick = { navController.navigate("syllabus_progress") }
                            )
                        }

                        item {
                            CollapsibleSection(
                                title = "Preliminary Examination",
                                icon = Icons.Default.School,
                                color = ThemeConfig.AppColors.study,
                                isExpanded = isPreliminaryExpanded,
                                onToggle = { isPreliminaryExpanded = !isPreliminaryExpanded },
                                progress = prelimsProgress,
                                onHeaderClick = {
                                    viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
                                    navController.navigate(Screen.Preliminary.route)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val prelimsSubjects = uiState.topics
                                        .filter { it.topic.subjectId in 1L..10L }
                                        .groupBy { it.topic.subjectId }
                                        .toSortedMap()
                                    if (prelimsSubjects.isEmpty() && uiState.error == null) {
                                        Text(
                                            text = "No preliminary topics loaded yet.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        prelimsSubjects.forEach { (subjectId, topics) ->
                                            val subjectName = SyllabusConstants.SUBJECT_ID_TO_NAME[subjectId] ?: "Subject $subjectId"
                                            val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.study
                                            val pct = topics.map(::topicProgressFor).average().toFloat()
                                            TopicHierarchyList(
                                                subjectName = subjectName,
                                                subjectProgress = pct,
                                                topics = topics,
                                                subjectColor = subjectColor,
                                                onSubjectClick = { navController.navigate("subject_detail/$subjectId") },
                                                onTopicClick = { navController.navigate("topic_detail/$it") },
                                                onToggleComplete = { viewModel.onEvent(SyllabusEvent.MarkTopicCompleted(it)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            CollapsibleSection(
                                title = "Mains Examination",
                                icon = Icons.AutoMirrored.Filled.MenuBook,
                                color = ThemeConfig.AppColors.practice,
                                isExpanded = isMainsExpanded,
                                onToggle = { isMainsExpanded = !isMainsExpanded },
                                progress = mainsProgress,
                                onHeaderClick = {
                                    viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
                                    navController.navigate(Screen.Mains.route)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val mainsSubjects = uiState.topics
                                        .filter { it.topic.subjectId in 11L..20L }
                                        .groupBy { it.topic.subjectId }
                                        .toSortedMap()
                                    if (mainsSubjects.isEmpty() && uiState.error == null) {
                                        Text(
                                            text = "No mains topics loaded yet.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        mainsSubjects.forEach { (subjectId, topics) ->
                                            val subjectName = SyllabusConstants.SUBJECT_ID_TO_NAME[subjectId] ?: "GS Paper ${subjectId - 10}"
                                            val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.practice
                                            val pct = topics.map(::topicProgressFor).average().toFloat()
                                            TopicHierarchyList(
                                                subjectName = subjectName,
                                                subjectProgress = pct,
                                                topics = topics,
                                                subjectColor = subjectColor,
                                                onSubjectClick = { navController.navigate("subject_detail/$subjectId") },
                                                onTopicClick = { navController.navigate("topic_detail/$it") },
                                                onToggleComplete = { viewModel.onEvent(SyllabusEvent.MarkTopicCompleted(it)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            CollapsibleSection(
                                title = "Optional Papers",
                                icon = Icons.Default.AutoStories,
                                color = ThemeConfig.AppColors.focus,
                                isExpanded = isOptionalExpanded,
                                onToggle = { isOptionalExpanded = !isOptionalExpanded },
                                progress = optionalProgress,
                                onHeaderClick = {
                                    viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.BOTH))
                                    navController.navigate(Screen.Optional.route)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val optionalSubjects = uiState.topics
                                        .filter { it.topic.subjectId in 21L..30L }
                                        .groupBy { it.topic.subjectId }
                                        .toSortedMap()
                                    if (optionalSubjects.isEmpty() && uiState.error == null) {
                                        Text(
                                            text = "No optional topics loaded yet.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        optionalSubjects.forEach { (subjectId, topics) ->
                                            val subjectName = SyllabusConstants.SUBJECT_ID_TO_NAME[subjectId] ?: "Optional Paper ${subjectId - 20}"
                                            val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.focus
                                            val pct = topics.map(::topicProgressFor).average().toFloat()
                                            TopicHierarchyList(
                                                subjectName = subjectName,
                                                subjectProgress = pct,
                                                topics = topics,
                                                subjectColor = subjectColor,
                                                onSubjectClick = { navController.navigate("subject_detail/$subjectId") },
                                                onTopicClick = { navController.navigate("topic_detail/$it") },
                                                onToggleComplete = { viewModel.onEvent(SyllabusEvent.MarkTopicCompleted(it)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isSearchActive && searchQuery.isNotBlank()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    if (searchResults.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No topics found matching \"${searchQuery.trim()}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(items = searchResults, key = { it.topic.id }) { topicWithProgress ->
                            val subjectName = SyllabusConstants.SUBJECT_ID_TO_NAME[topicWithProgress.topic.subjectId]
                                ?: "Subject ${topicWithProgress.topic.subjectId}"
                            val progressPct = (topicProgressFor(topicWithProgress) * 100).toInt()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        keyboardController?.hide()
                                        navController.navigate("topic_detail/${topicWithProgress.topic.id}")
                                        isSearchActive = false
                                        searchQuery = ""
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = topicWithProgress.topic.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$progressPct%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ThemeConfig.AppColors.study,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                                Text(
                                    text = subjectName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressBreakdownItem(
    label: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${(safeProgress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { safeProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f),
        )
    }
}

@Composable
fun ErrorMessageCard(
    errorMessage: String,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Error",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}