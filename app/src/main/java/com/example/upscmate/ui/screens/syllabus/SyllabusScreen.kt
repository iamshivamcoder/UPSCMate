package com.example.upscmate.ui.screens.syllabus

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

@Immutable
private data class FlattenedTopicItem(
    val topicWithProgress: TopicWithProgress,
    val depth: Int
)

@Immutable
private data class SubjectGroupData(
    val subjectId: Long,
    val subjectName: String,
    val color: Color,
    val progress: Float,
    val topicCount: Int,
    val flattenedTopics: List<FlattenedTopicItem>
)

@Immutable
private data class ExamStageData(
    val key: String,
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val progress: Float,
    val subjectCount: Int,
    val topicCount: Int,
    val emptyMessage: String,
    val subjects: List<SubjectGroupData>,
    val preparationType: PreparationType,
    val route: String
)

private fun topicProgressFor(topic: TopicWithProgress): Float {
    val raw = when (topic.topic.subjectId) {
        in 1L..10L -> topic.prelimsProgress
        in 11L..20L -> topic.mainsProgress
        else -> (topic.prelimsProgress + topic.mainsProgress) / 2f
    }
    return if (raw.isFinite()) raw.coerceIn(0f, 1f) else 0f
}

private fun flattenHierarchy(topics: List<TopicWithProgress>): List<FlattenedTopicItem> {
    if (topics.isEmpty()) return emptyList()
    val byId = topics.associateBy { it.topic.id }
    val childrenByParent = topics.groupBy { it.topic.parentId }
    val visited = HashSet<Long>(topics.size * 2)
    val result = ArrayList<FlattenedTopicItem>(topics.size)

    fun visit(item: TopicWithProgress, depth: Int) {
        if (!visited.add(item.topic.id)) return
        result.add(FlattenedTopicItem(item, depth.coerceIn(1, 4)))
        childrenByParent[item.topic.id]
            ?.sortedBy { it.topic.id }
            ?.forEach { child -> visit(child, depth + 1) }
    }

    val roots = topics
        .filter { it.topic.parentId == null || it.topic.parentId !in byId }
        .sortedWith(compareBy({ it.topic.level }, { it.topic.id }))
    roots.forEach { visit(it, it.topic.level.coerceAtLeast(1)) }

    topics.forEach { item ->
        if (item.topic.id !in visited) visit(item, item.topic.level.coerceAtLeast(1))
    }
    return result
}

@Composable
private fun StageHeaderCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    progress: Float,
    isExpanded: Boolean,
    onHeaderClick: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeProgress = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "stage_arrow_$title"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0.08f))
                )
            )
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.18f))
                    .clickable(onClick = onHeaderClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Open $title",
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { safeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp)),
                    color = color,
                    trackColor = color.copy(alpha = 0.15f)
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse $title" else "Expand $title",
                    tint = color,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotation)
                )
            }
        }
    }
}

@Composable
private fun SubjectHeaderRow(
    subject: SubjectGroupData,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onOpenSubject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeProgress = if (subject.progress.isFinite()) subject.progress.coerceIn(0f, 1f) else 0f
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "subject_arrow_${subject.subjectId}"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp)
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(
            containerColor = subject.color.copy(alpha = 0.08f)
        ),
        border = BorderStroke(1.dp, subject.color.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenSubject)
            ) {
                Text(
                    text = subject.subjectName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = subject.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${subject.topicCount} topics • ${(safeProgress * 100).toInt()}% done",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { safeProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = subject.color,
                    trackColor = subject.color.copy(alpha = 0.14f)
                )
            }

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (isExpanded) "Collapse ${subject.subjectName}" else "Expand ${subject.subjectName}",
                tint = subject.color,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation)
            )
        }
    }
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
    val indentation = 16.dp + (10.dp * (safeLevel - 1))
    val progress = topicProgressFor(topic)
    val isCompleted = topic.topic.status == TopicStatus.COMPLETED

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = indentation)
            .clickable(onClick = onTopicClick),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.06f * (1f / safeLevel))
        ),
        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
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
                        1 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.bodyMedium
                    }.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = subjectColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = subjectColor
                    )
                }
            }

            if (safeLevel <= 2 && topic.topic.description?.isNotBlank() == true) {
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
                    .padding(top = 6.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = subjectColor,
                trackColor = subjectColor.copy(alpha = 0.1f)
            )
        }
    }
}

private fun LazyListScope.examStageSection(
    stage: ExamStageData,
    isStageExpanded: Boolean,
    expandedSubjectIds: Set<Long>,
    onToggleStage: () -> Unit,
    onOpenStage: () -> Unit,
    onToggleSubject: (Long) -> Unit,
    onOpenSubject: (Long) -> Unit,
    onOpenTopic: (Long) -> Unit,
    onToggleTopicComplete: (Long) -> Unit
) {
    item(key = "stage_${stage.key}", contentType = "stage_header") {
        StageHeaderCard(
            title = stage.title,
            subtitle = "${stage.subjectCount} subjects • ${stage.topicCount} topics • ${(stage.progress * 100).toInt()}% done",
            icon = stage.icon,
            color = stage.color,
            progress = stage.progress,
            isExpanded = isStageExpanded,
            onHeaderClick = onOpenStage,
            onToggle = onToggleStage
        )
    }

    if (isStageExpanded) {
        if (stage.subjects.isEmpty()) {
            item(key = "stage_empty_${stage.key}", contentType = "empty_message") {
                Text(
                    text = stage.emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
                )
            }
        } else {
            stage.subjects.forEach { subject ->
                val isSubjectExpanded = subject.subjectId in expandedSubjectIds
                item(
                    key = "subject_${stage.key}_${subject.subjectId}",
                    contentType = "subject_header"
                ) {
                    SubjectHeaderRow(
                        subject = subject,
                        isExpanded = isSubjectExpanded,
                        onToggle = { onToggleSubject(subject.subjectId) },
                        onOpenSubject = { onOpenSubject(subject.subjectId) }
                    )
                }

                if (isSubjectExpanded) {
                    items(
                        items = subject.flattenedTopics,
                        key = { "topic_${it.topicWithProgress.topic.id}" },
                        contentType = { "topic_card" }
                    ) { flattened ->
                        TopicHierarchyCard(
                            level = flattened.depth,
                            topic = flattened.topicWithProgress,
                            subjectColor = subject.color,
                            onTopicClick = { onOpenTopic(flattened.topicWithProgress.topic.id) },
                            onToggleComplete = { onToggleTopicComplete(flattened.topicWithProgress.topic.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    var expandedStages by remember { mutableStateOf(setOf<String>()) }
    var expandedSubjectIds by remember { mutableStateOf(setOf<Long>()) }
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

    val subjectColors = remember {
        mapOf(
            "History" to ThemeConfig.AppColors.history,
            "Geography" to ThemeConfig.AppColors.geography,
            "Indian Polity" to ThemeConfig.AppColors.polity,
            "Indian Economy" to ThemeConfig.AppColors.economy,
            "Environment and Ecology" to ThemeConfig.AppColors.success,
            "Science & Technology" to ThemeConfig.AppColors.research,
            "Current Affairs" to ThemeConfig.AppColors.memory,
            "CSAT" to ThemeConfig.AppColors.focus,
            "GS Paper I" to ThemeConfig.AppColors.history,
            "GS Paper II" to ThemeConfig.AppColors.polity,
            "GS Paper III" to ThemeConfig.AppColors.economy,
            "GS Paper IV" to ThemeConfig.AppColors.important,
            "Essay" to ThemeConfig.AppColors.reading,
            "Governance" to ThemeConfig.AppColors.analysis,
            "Psychology Paper I" to ThemeConfig.AppColors.focus,
            "Psychology Paper II" to ThemeConfig.AppColors.focus
        )
    }

    // Precompute grouped, sorted, flattened hierarchy & progress once per topics change
    // so expanding/collapsing dropdowns triggers zero heavy allocations or sorting.
    val stages = remember(uiState.topics, subjectColors) {
        fun buildStage(
            key: String,
            title: String,
            icon: ImageVector,
            color: Color,
            idRange: LongRange,
            fallbackPrefix: String,
            emptyMessage: String,
            preparationType: PreparationType,
            route: String
        ): ExamStageData {
            val stageTopics = uiState.topics.filter { it.topic.subjectId in idRange }
            val bySubject = stageTopics.groupBy { it.topic.subjectId }.toSortedMap()
            val subjectGroups = bySubject.map { (subjectId, topics) ->
                val subjectName = SyllabusConstants.SUBJECT_ID_TO_NAME[subjectId]
                    ?: "$fallbackPrefix $subjectId"
                val subjectColor = subjectColors[subjectName] ?: color
                val pct = if (topics.isNotEmpty()) {
                    topics.map(::topicProgressFor).average().toFloat()
                } else 0f
                SubjectGroupData(
                    subjectId = subjectId,
                    subjectName = subjectName,
                    color = subjectColor,
                    progress = pct,
                    topicCount = topics.size,
                    flattenedTopics = flattenHierarchy(topics)
                )
            }
            val stagePct = if (stageTopics.isNotEmpty()) {
                stageTopics.map(::topicProgressFor).average().toFloat()
            } else 0f
            return ExamStageData(
                key = key,
                title = title,
                icon = icon,
                color = color,
                progress = stagePct,
                subjectCount = subjectGroups.size,
                topicCount = stageTopics.size,
                emptyMessage = emptyMessage,
                subjects = subjectGroups,
                preparationType = preparationType,
                route = route
            )
        }

        listOf(
            buildStage(
                key = "prelims",
                title = "Preliminary Examination",
                icon = Icons.Default.School,
                color = ThemeConfig.AppColors.study,
                idRange = 1L..10L,
                fallbackPrefix = "Subject",
                emptyMessage = "No preliminary topics loaded yet.",
                preparationType = PreparationType.PRELIMS,
                route = Screen.Preliminary.route
            ),
            buildStage(
                key = "mains",
                title = "Mains Examination",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                color = ThemeConfig.AppColors.analysis,
                idRange = 11L..20L,
                fallbackPrefix = "GS Paper",
                emptyMessage = "No mains topics loaded yet.",
                preparationType = PreparationType.MAINS,
                route = Screen.Mains.route
            ),
            buildStage(
                key = "optional",
                title = "Optional Papers",
                icon = Icons.Default.AutoStories,
                color = ThemeConfig.AppColors.focus,
                idRange = 21L..30L,
                fallbackPrefix = "Optional Paper",
                emptyMessage = "No optional topics loaded yet.",
                preparationType = PreparationType.BOTH,
                route = Screen.Optional.route
            )
        )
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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
                ) {
                    if (uiState.error != null) {
                        item(key = "error_banner", contentType = "error") {
                            ErrorMessageCard(
                                errorMessage = uiState.error ?: "Unknown error",
                                onDismiss = { viewModel.onEvent(SyllabusEvent.ClearError) }
                            )
                        }
                    }

                    if (uiState.topics.isEmpty() && !uiState.isLoading) {
                        item(key = "empty_state", contentType = "empty") {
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
                        item(key = "progress_overview", contentType = "progress_overview") {
                            ProgressOverviewWidget(
                                onViewDetailsClick = { navController.navigate("syllabus_progress") }
                            )
                        }

                        stages.forEach { stage ->
                            examStageSection(
                                stage = stage,
                                isStageExpanded = stage.key in expandedStages,
                                expandedSubjectIds = expandedSubjectIds,
                                onToggleStage = {
                                    expandedStages = if (stage.key in expandedStages) {
                                        expandedStages - stage.key
                                    } else {
                                        expandedStages + stage.key
                                    }
                                },
                                onOpenStage = {
                                    viewModel.onEvent(SyllabusEvent.SelectPreparationType(stage.preparationType))
                                    navController.navigate(stage.route)
                                },
                                onToggleSubject = { subjectId ->
                                    expandedSubjectIds = if (subjectId in expandedSubjectIds) {
                                        expandedSubjectIds - subjectId
                                    } else {
                                        expandedSubjectIds + subjectId
                                    }
                                },
                                onOpenSubject = { subjectId ->
                                    navController.navigate("subject_detail/$subjectId")
                                },
                                onOpenTopic = { topicId ->
                                    navController.navigate("topic_detail/$topicId")
                                },
                                onToggleTopicComplete = { topicId ->
                                    viewModel.onEvent(SyllabusEvent.MarkTopicCompleted(topicId))
                                }
                            )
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
                        item(key = "search_empty") {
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