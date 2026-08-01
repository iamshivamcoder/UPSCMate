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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.CollapsibleSection
import com.example.upscmate.ui.components.common.buttons.PrimaryButton
import com.example.upscmate.ui.components.common.buttons.SecondaryButton
import com.example.upscmate.ui.components.common.content.EmptyStateMessage
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.components.common.progress.ProgressOverviewWidget
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import timber.log.Timber
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
private fun TopicHierarchyCard(
    level: Int,
    topic: TopicWithProgress,
    subjectColor: Color,
    modifier: Modifier = Modifier
) {
   val indentation = 16.dp * (level - 1)
   
   Card(
       modifier = modifier
           .fillMaxWidth()
           .padding(start = indentation, bottom = 8.dp),
       colors = CardDefaults.cardColors(
           containerColor = subjectColor.copy(alpha = 0.08f * (1f / level))
       ),
       border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.3f)),
       shape = RoundedCornerShape(12.dp)
   ) {
       Column(modifier = Modifier.padding(12.dp)) {
           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text(
                   text = topic.topic.name,
                   style = when(level) {
                       1 -> MaterialTheme.typography.titleMedium
                       2 -> MaterialTheme.typography.titleSmall
                       else -> MaterialTheme.typography.bodyMedium
                   }.copy(fontWeight = FontWeight.Medium),
                   color = subjectColor
               )
               
               Box(
                   modifier = Modifier
                       .background(
                           color = subjectColor.copy(alpha = 0.2f),
                           shape = RoundedCornerShape(50)
                       )
                       .padding(horizontal = 8.dp, vertical = 4.dp)
               ) {
                   val progress = topic.prelimsProgress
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
                   modifier = Modifier.padding(top = 4.dp)
               )
           }
           
           LinearProgressIndicator(
               progress = { topic.prelimsProgress },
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

@Composable
private fun displayTopicHierarchy(
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onTopicClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
   val topLevelTopics = topics.filter { it.topic.level == 1 }
   
   Column(modifier = modifier) {
       topLevelTopics.forEach { topLevel ->
           TopicHierarchyCard(
               level = 1,
               topic = topLevel,
               subjectColor = subjectColor,
               modifier = Modifier.clickable { onTopicClick(topLevel.topic.id) }
           )
           
           val childTopics = topics.filter { it.topic.parentId == topLevel.topic.id }
           childTopics.forEach { child ->
               TopicHierarchyCard(
                   level = 2,
                   topic = child,
                   subjectColor = subjectColor,
                   modifier = Modifier.clickable { onTopicClick(child.topic.id) }
               )
               
               val subtopics = topics.filter { it.topic.parentId == child.topic.id }
               subtopics.forEach { subtopic ->
                   TopicHierarchyCard(
                       level = 3,
                       topic = subtopic,
                       subjectColor = subjectColor,
                       modifier = Modifier.clickable { onTopicClick(subtopic.topic.id) }
                   )
               }
           }
       }
   }
}

@Composable
fun TopicHierarchyList(
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onTopicClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = subjectColor.copy(alpha = 0.08f)
        ),
        border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        displayTopicHierarchy(
            topics = topics,
            subjectColor = subjectColor,
            onTopicClick = onTopicClick,
            modifier = Modifier.padding(16.dp)
        )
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
        Timber.d("SyllabusScreen launched")
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        Timber.d("Initializing syllabus to ensure all content is loaded")
        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
    }

    var showReinitializeDialog by remember { mutableStateOf(false) }

    if (showReinitializeDialog) {
        AlertDialog(
            onDismissRequest = { showReinitializeDialog = false },
            title = { Text("Reinitialize Syllabus?") },
            text = { Text("This will reset your syllabus data. Are you sure?") },
            confirmButton = {
                PrimaryButton(
                    text = "Yes, Reinitialize",
                    onClick = {
                        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                        showReinitializeDialog = false
                    },
                    color = ThemeConfig.AppColors.study
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { showReinitializeDialog = false },
                    color = ThemeConfig.AppColors.study
                )
            }
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    LaunchedEffect(uiState.message) {
        if (uiState.message?.contains("Syllabus updated") == true) {
            Toast.makeText(context, uiState.message, Toast.LENGTH_LONG).show()
        }
    }

    val searchResults = remember(searchQuery, uiState.topics) {
        if (searchQuery.isNotBlank()) {
            uiState.topics.filter {
                it.topic.name.contains(searchQuery, ignoreCase = true) ||
                it.topic.description?.contains(searchQuery, ignoreCase = true) == true
            }
        } else {
            emptyList()
        }
    }

    val (prelimsProgress, mainsProgress, optionalProgress) = remember(uiState.topics) {
        val prelimsTopics = uiState.topics.filter { it.topic.subjectId in 1L..10L }
        val mainsTopics = uiState.topics.filter { it.topic.subjectId in 11L..20L }
        val optionalTopics = uiState.topics.filter { it.topic.subjectId in 21L..30L }
        
        val prelimsProgress = if (prelimsTopics.isNotEmpty()) prelimsTopics.map { it.prelimsProgress }.average().toFloat() else 0f
        val mainsProgress = if (mainsTopics.isNotEmpty()) mainsTopics.map { it.mainsProgress }.average().toFloat() else 0f
        val optionalProgress = if (optionalTopics.isNotEmpty()) optionalTopics.map { (it.prelimsProgress + it.mainsProgress) / 2 }.average().toFloat() else 0f
        
        Triple(prelimsProgress, mainsProgress, optionalProgress)
    }

    val subjectColors = mapOf(
        "History" to ThemeConfig.AppColors.history,
        "Geography" to ThemeConfig.AppColors.geography,
        "Polity" to ThemeConfig.AppColors.polity,
        "Economy" to ThemeConfig.AppColors.economy
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search Syllabus") },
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
                
                if (uiState.isLoading) {
                    item { LoadingSpinner(message = "Loading syllabus data...") }
                }

                if (uiState.topics.isEmpty() && !uiState.isLoading) {
                    item {
                        EmptyStateMessage(
                            icon = { Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ThemeConfig.AppColors.study, modifier = Modifier.size(64.dp)) },
                            title = "No Syllabus Data Found",
                            message = "Initialize your syllabus to start tracking your UPSC preparation"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        PrimaryButton(
                            text = "Initialize Syllabus",
                            onClick = { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) },
                            color = ThemeConfig.AppColors.study
                        )
                    }
                }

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
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.isLoading) {
                                LoadingSpinner(message = "Loading syllabus data...")
                            } else {
                                val prelimsSubjects = uiState.topics.filter { it.topic.subjectId in 1L..10L }.groupBy { it.topic.subjectId }
                                if (prelimsSubjects.isEmpty() && uiState.error == null) {
                                    EmptyStateMessage(
                                        icon = { Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ThemeConfig.AppColors.study, modifier = Modifier.size(64.dp)) },
                                        title = "No Syllabus Data Found",
                                        message = "Initialize your syllabus to start tracking your UPSC preparation"
                                    )
                                } else {
                                    prelimsSubjects.forEach { (subjectId, topics) ->
                                        val subjectName = when (subjectId) {
                                            1L -> "History"; 2L -> "Geography"; 3L -> "Polity"; 4L -> "Economy"; 5L -> "Environment"; 6L -> "Science & Technology"; 7L -> "Current Affairs"; 8L -> "CSAT Paper I"; 9L -> "CSAT Paper II"; 10L -> "General Knowledge"; else -> "Subject $subjectId"
                                        }
                                        val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.study
                                        TopicHierarchyList(topics = topics, subjectColor = subjectColor, onTopicClick = { navController.navigate("topic_detail/$it") }, modifier = Modifier.padding(top = 8.dp))
                                    }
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
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.isLoading) {
                                LoadingSpinner(message = "Loading syllabus data...")
                            } else {
                                val mainsSubjects = uiState.topics.filter { it.topic.subjectId in 11L..15L }.groupBy { it.topic.subjectId }
                                mainsSubjects.forEach { (subjectId, topics) -> 
                                    val subjectName = when (subjectId) {
                                        11L -> "General Studies Paper I"; 12L -> "General Studies Paper II"; 13L -> "General Studies Paper III"; 14L -> "General Studies Paper IV"; 15L -> "Essay Paper"; else -> "GS Paper ${subjectId-10}"
                                    }
                                    val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.study
                                    TopicHierarchyList(topics = topics, subjectColor = subjectColor, onTopicClick = { navController.navigate("topic_detail/$it") }, modifier = Modifier.padding(top = 8.dp))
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
                            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
                            navController.navigate(Screen.Optional.route)
                        }
                    ) {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (uiState.isLoading) {
                                LoadingSpinner(message = "Loading syllabus data...")
                            } else {
                               val optionalSubjects = uiState.topics.filter { it.topic.subjectId in 21L..30L }.groupBy { it.topic.subjectId }
                               if (optionalSubjects.isEmpty() && uiState.error == null) {
                                   EmptyStateMessage(
                                       icon = { Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = ThemeConfig.AppColors.study, modifier = Modifier.size(64.dp)) },
                                       title = "No Syllabus Data Found",
                                       message = "Initialize your syllabus to start tracking your UPSC preparation"
                                   )
                               } else {
                                   optionalSubjects.forEach { (subjectId, topics) ->
                                       val subjectName = when (subjectId) {
                                           21L -> "Psychology Paper I"; 22L -> "Psychology Paper II"; else -> "Optional Paper ${subjectId-20}"
                                       }
                                       val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.focus
                                       TopicHierarchyList(topics = topics, subjectColor = subjectColor, onTopicClick = { navController.navigate("topic_detail/$it") }, modifier = Modifier.padding(top = 8.dp))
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
                    items(items = searchResults, key = { it.topic.id }) { topicWithProgress ->
                        Text(
                            text = topicWithProgress.topic.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    navController.navigate("topic_detail/${topicWithProgress.topic.id}")
                                    isSearchActive = false
                                    searchQuery = ""
                                }
                                .padding(16.dp)
                        )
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
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = color
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { progress },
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