package com.example.upscmate.ui.screens.syllabus

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.CollapsibleSection
import com.example.upscmate.ui.components.common.PrimaryButton
import com.example.upscmate.ui.components.common.SecondaryButton
import com.example.upscmate.ui.components.common.feedback.EmptyStateMessage
import com.example.upscmate.ui.components.common.feedback.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.OverallProgressCard
import com.example.upscmate.ui.components.syllabus.TopicHierarchyList
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import timber.log.Timber

// Add this new composable function to display hierarchical topics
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
           containerColor = subjectColor.copy(alpha = 0.08f * (1f / level)) // Lighter for deeper levels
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
                   val progress = topic.prelimsProgress // Or mainsProgress based on context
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
               progress = { topic.prelimsProgress }, // Or mainsProgress based on context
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

// Update the subject display to show hierarchy
@Composable
private fun displayTopicHierarchy(
    topics: List<TopicWithProgress>,
    subjectColor: Color,
    onTopicClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
   // Group topics by their level and parent
   val topLevelTopics = topics.filter { it.topic.level == 1 }
   
   Column(modifier = modifier) {
       topLevelTopics.forEach { topLevel ->
           TopicHierarchyCard(
               level = 1,
               topic = topLevel,
               subjectColor = subjectColor,
               modifier = Modifier.clickable { onTopicClick(topLevel.topic.id) }
           )
           
           // Find and display children recursively
           val childTopics = topics.filter { it.topic.parentId == topLevel.topic.id }
           childTopics.forEach { child ->
               TopicHierarchyCard(
                   level = 2,
                   topic = child,
                   subjectColor = subjectColor,
                   modifier = Modifier.clickable { onTopicClick(child.topic.id) }
               )
               
               // Third level (subtopics)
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
    viewModel: SyllabusViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var isPreliminaryExpanded by remember { mutableStateOf(false) }
    var isMainsExpanded by remember { mutableStateOf(false) }
    var isOptionalExpanded by remember { mutableStateOf(false) }

    // Add LaunchedEffect to initialize syllabus when screen is shown
    LaunchedEffect(Unit) {
        Timber.d("SyllabusScreen launched")
        // Clear any selected subject when returning to the main syllabus screen
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        // Always initialize syllabus to ensure new content is loaded
        Timber.d("Initializing syllabus to ensure all content is loaded")
        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
    }

    // Add a way to manually reinitialize the syllabus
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

    // Collect UI state
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    val previousState = remember { mutableStateOf(uiState) }
    
    LaunchedEffect(uiState) {
        if (uiState != previousState.value) {
            Timber.tag("SyllabusScreen").d("""
                UI State updated:
                - Loading: ${uiState.isLoading}
                - Error: ${uiState.error}
                - SubjectId: ${uiState.subjectId}
                - Total topics: ${uiState.topics.size}
                - Message: ${uiState.message}
            """.trimIndent())
            
            previousState.value = uiState
            
            // Show toast when syllabus is updated
            if (uiState.message?.contains("Syllabus updated") == true) {
                Toast.makeText(context, uiState.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    // Calculate actual progress values from the loaded topics
    val progressData = remember(uiState.topics) {
        // Group topics by subject types
        val prelimsTopics = uiState.topics.filter { it.topic.subjectId in 1L..10L }
        val mainsTopics = uiState.topics.filter { it.topic.subjectId in 11L..20L }
        val optionalTopics = uiState.topics.filter { it.topic.subjectId in 21L..30L }
        
        // Calculate progress for each type
        val prelimsProgress = if (prelimsTopics.isNotEmpty()) {
            prelimsTopics.map { it.prelimsProgress }.average().toFloat()
        } else 0f
        
        val mainsProgress = if (mainsTopics.isNotEmpty()) {
            mainsTopics.map { it.mainsProgress }.average().toFloat()
        } else 0f
        
        val optionalProgress = if (optionalTopics.isNotEmpty()) {
            optionalTopics.map { (it.prelimsProgress + it.mainsProgress) / 2 }.average().toFloat()
        } else 0f
        
        // Count completed topics (progress > 0.9 means completed)
        val completedTopics = uiState.topics.count { 
            when (it.topic.subjectId) {
                in 1L..10L -> it.prelimsProgress > 0.9f
                in 11L..20L -> it.mainsProgress > 0.9f
                else -> (it.prelimsProgress + it.mainsProgress) / 2 > 0.9f
            }
        }
        
        Triple(
            prelimsProgress,
            mainsProgress,
            optionalProgress
        ) to Pair(completedTopics, uiState.topics.size)
    }
    
    val (progressRates, topicCounts) = progressData
    val (prelimsProgress, mainsProgress, optionalProgress) = progressRates
    val (completedTopics, totalTopics) = topicCounts

    val subjectColors = mapOf(
        "History" to ThemeConfig.AppColors.history,
        "Geography" to ThemeConfig.AppColors.geography,
        "Polity" to ThemeConfig.AppColors.polity,
        "Economy" to ThemeConfig.AppColors.economy
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPSC Syllabus") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                actions = {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Show error message if there is one
            if (uiState.error != null) {
                item {
                    val error = uiState.error 
                    val errorMessage = if (error != null && error.contains("Failed to load syllabus")) {
                        "Failed to load syllabus. Please try again.\n\nDetails: $error"
                    } else {
                        error ?: "Unknown error"
                    }
                    
                    ErrorMessageCard(
                        errorMessage = errorMessage,
                        onDismiss = { viewModel.onEvent(SyllabusEvent.ClearError) }
                    )
                }
            }
            
            // Show loading indicator during initialization
            if (uiState.isLoading) {
                item {
                    LoadingSpinner(message = "Loading syllabus data...")
                }
            }

            item {
                if (uiState.topics.isEmpty() && !uiState.isLoading) {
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
                        onClick = { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) },
                        color = ThemeConfig.AppColors.study
                    )
                }
            }

            // Overall Progress Section
            item {
                OverallProgressCard(
                    prelimsProgress = prelimsProgress,
                    mainsProgress = mainsProgress,
                    optionalProgress = optionalProgress,
                    completedTopics = completedTopics,
                    totalTopics = totalTopics,
                    onViewDetailsClick = { navController.navigate("syllabus_progress") }
                )
            }

            // Add a button to force update syllabus from JSON
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    PrimaryButton(
                        text = "Update Syllabus Content",
                        onClick = {
                            Toast.makeText(context, "Updating syllabus... Please wait", Toast.LENGTH_SHORT).show()
                            viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
                        },
                        color = ThemeConfig.AppColors.study
                    )
                }
            }
            
            // Add a button specifically for Psychology Paper 1
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    PrimaryButton(
                        text = "View Psychology Paper 1",
                        onClick = {
                            navController.navigate("subject_detail/21")
                        },
                        color = ThemeConfig.AppColors.focus
                    )
                }
            }

            // Preliminary Section
            item {
                CollapsibleSection(
                    title = "Preliminary Examination",
                    icon = Icons.Default.School,
                    color = ThemeConfig.AppColors.study,
                    isExpanded = isPreliminaryExpanded,
                    onToggle = { isPreliminaryExpanded = !isPreliminaryExpanded },
                    progress = prelimsProgress,
                    onHeaderClick = { 
                        try {
                            // First clear any selected subject to ensure full listing of prelims subjects
                            viewModel.onEvent(SyllabusEvent.SelectSubject(null))
                            // Set the preparation type to PRELIMS
                            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
                            // Navigate to the Preliminary screen
                            navController.navigate(Screen.Preliminary.route)
                            Timber.d("Navigating to Preliminary screen")
                        } catch (e: IllegalArgumentException) {
                            Timber.e(e, "Error navigating to Preliminary screen")
                            // Fallback - expand the section on error
                            isPreliminaryExpanded = !isPreliminaryExpanded
                        } catch (e: Exception) {
                            Timber.e(e, "Unexpected error navigating to Preliminary screen")
                            // Clear any existing errors
                            viewModel.onEvent(SyllabusEvent.ClearError)
                            // Fallback - expand the section
                            isPreliminaryExpanded = !isPreliminaryExpanded
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            LoadingSpinner(message = "Loading syllabus data...")
                        } else {
                            // Filter subjects for Preliminary section
                            val prelimsSubjects = uiState.topics
                                .filter { it.topic.subjectId in 1L..10L } // IDs 1-10 are Preliminary subjects
                                .groupBy { it.topic.subjectId }
                            Timber.d("Found ${prelimsSubjects.size} preliminary subjects: ${prelimsSubjects.keys}")
                            if (prelimsSubjects.isEmpty() && uiState.error == null) {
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
                                    onClick = { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) },
                                    color = ThemeConfig.AppColors.study
                                )
                            } else {
                                prelimsSubjects.forEach { (subjectId, topics) ->
                                    // Create a descriptive name for the subject
                                    val subjectName = when (subjectId) {
                                        1L -> "History"
                                        2L -> "Geography"
                                        3L -> "Polity"
                                        4L -> "Economy"
                                        5L -> "Environment"
                                        6L -> "Science & Technology"
                                        7L -> "Current Affairs"
                                        8L -> "CSAT Paper I"
                                        9L -> "CSAT Paper II"
                                        10L -> "General Knowledge"
                                        else -> "Subject $subjectId"
                                    }
                                    val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.study
                                    Column {
                                        TopicHierarchyList(
                                            topics = topics,
                                            subjectColor = subjectColor,
                                            onTopicClick = { navController.navigate("topic_detail/$it") },
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mains Section
            item {
                CollapsibleSection(
                    title = "Mains Examination",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    color = ThemeConfig.AppColors.practice,
                    isExpanded = isMainsExpanded,
                    onToggle = { isMainsExpanded = !isMainsExpanded },
                    progress = mainsProgress,
                    onHeaderClick = { 
                        try {
                            // First clear any selected subject to ensure full listing of mains subjects
                            viewModel.onEvent(SyllabusEvent.SelectSubject(null))
                            // Set the preparation type to MAINS
                            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
                            // Navigate to the Mains screen
                            navController.navigate(Screen.Mains.route)
                            Timber.d("Navigating to Mains screen")
                        } catch (e: IllegalArgumentException) {
                            Timber.e(e, "Error navigating to Mains screen")
                            // Fallback - expand the section on error
                            isMainsExpanded = !isMainsExpanded
                        } catch (e: Exception) {
                            Timber.e(e, "Unexpected error navigating to Mains screen")
                            // Clear any existing errors
                            viewModel.onEvent(SyllabusEvent.ClearError)
                            // Fallback - expand the section
                            isMainsExpanded = !isMainsExpanded
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            LoadingSpinner(message = "Loading syllabus data...")
                        } else {
                            val mainsSubjects = uiState.topics
                                .filter { it.topic.subjectId in 11L..15L } 
                                .groupBy { it.topic.subjectId }
                            mainsSubjects.forEach { (subjectId, topics) -> 
                                val subjectName = when (subjectId) {
                                    11L -> "General Studies Paper I"
                                    12L -> "General Studies Paper II"
                                    13L -> "General Studies Paper III"
                                    14L -> "General Studies Paper IV"
                                    15L -> "Essay Paper"
                                    else -> "GS Paper ${subjectId-10}"
                                }
                                val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.study
                                Column {
                                    TopicHierarchyList(
                                        topics = topics,
                                        subjectColor = subjectColor,
                                        onTopicClick = { navController.navigate("topic_detail/$it") },
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional Section
            item {
                CollapsibleSection(
                    title = "Optional Papers",
                    icon = Icons.Default.AutoStories,
                    color = ThemeConfig.AppColors.focus,
                    isExpanded = isOptionalExpanded,
                    onToggle = { isOptionalExpanded = !isOptionalExpanded },
                    progress = optionalProgress,
                    onHeaderClick = { 
                        try {
                            // First clear any selected subject to ensure full listing of optional subjects
                            viewModel.onEvent(SyllabusEvent.SelectSubject(null))
                            // Set the preparation type to MAINS (optional subjects use MAINS)
                            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
                            // Navigate to the Optional screen
                            navController.navigate(Screen.Optional.route)
                            Timber.d("Navigating to Optional screen")
                        } catch (e: IllegalArgumentException) {
                            Timber.e(e, "Error navigating to Optional screen")
                            // Fallback - expand the section on error
                            isOptionalExpanded = !isOptionalExpanded
                        } catch (e: Exception) {
                            Timber.e(e, "Unexpected error navigating to Optional screen")
                            // Clear any existing errors
                            viewModel.onEvent(SyllabusEvent.ClearError)
                            // Fallback - expand the section
                            isOptionalExpanded = !isOptionalExpanded
                        }
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            LoadingSpinner(message = "Loading syllabus data...")
                        } else {
                           // Filter optional subjects by ID range
                           val optionalSubjects = uiState.topics
                               .filter { it.topic.subjectId in 21L..30L } // IDs 21-30 are Optional subjects
                               .groupBy { it.topic.subjectId }
                           
                           Timber.d("Found ${optionalSubjects.size} optional subjects: ${optionalSubjects.keys}")
                           Timber.d("Total topics in uiState: ${uiState.topics.size}")
                           Timber.d("All subject IDs in topics: ${uiState.topics.map { it.topic.subjectId }.distinct().sorted()}")
                           Timber.d("Topics count by subject ID: ${uiState.topics.groupingBy { it.topic.subjectId }.eachCount()}")
                           Timber.d("Sample topics: ${uiState.topics.take(3).map { "${it.topic.name} (ID: ${it.topic.id}, SubjectID: ${it.topic.subjectId})" }}")
                           if (optionalSubjects.isEmpty() && uiState.error == null) {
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
                                   onClick = { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) },
                                   color = ThemeConfig.AppColors.study
                               )
                           } else {
                               optionalSubjects.forEach { (subjectId, topics) ->
                                   
                                   // Create descriptive name for the subject
                                   val subjectName = when (subjectId) {
                                       21L -> "Psychology Paper I"
                                       22L -> "Psychology Paper II"
                                       else -> "Optional Paper ${subjectId-20}"
                                   }
                                   
                                   val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.focus
                                   Column {
                                       TopicHierarchyList(
                                           topics = topics,
                                           subjectColor = subjectColor,
                                           onTopicClick = { navController.navigate("topic_detail/$it") },
                                           modifier = Modifier.padding(top = 8.dp)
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