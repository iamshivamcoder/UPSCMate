
package com.example.upscmate.ui.screens.syllabus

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.buttons.PrimaryButton
import com.example.upscmate.ui.components.buttons.SecondaryButton
import com.example.upscmate.ui.components.common.CollapsibleSection
import com.example.upscmate.ui.components.common.feedback.EmptyStateMessage
import com.example.upscmate.ui.components.common.feedback.ErrorMessageCard
import com.example.upscmate.ui.components.common.feedback.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.common.OverallProgressCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.components.buttons.IconButton as CustomIconButton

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
        android.util.Log.d("SyllabusDebug", "SyllabusScreen launched - Initializing syllabus")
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
    
    LaunchedEffect(uiState) {
        android.util.Log.d("SyllabusDebug", """
            UI State updated:
            - Loading: ${uiState.isLoading}
            - Error: ${uiState.error}
            - SubjectId: ${uiState.subjectId}
            - Total topics: ${uiState.topics.size}
            - Message: ${uiState.message}
        """.trimIndent())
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
                    CustomIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back", 
                        onClick = { navController.navigateUp() },
                        color = ThemeConfig.AppColors.study
                    )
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

            // Show debug info with topics available (useful for debugging)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Syllabus Status",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                           
                            SecondaryButton(
                                text = "Reset Syllabus",
                                onClick = { showReinitializeDialog = true },
                                color = ThemeConfig.AppColors.study
                            )
                        }
                       
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Topics loaded: ${uiState.topics.size}")
                        Text("Subject IDs: ${uiState.topics.map { it.topic.subjectId }.distinct().sorted().joinToString()}")
                        if (uiState.topics.isEmpty() && !uiState.isLoading) {
                            Spacer(modifier = Modifier.height(8.dp))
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

            // Preliminary Section
            item {
                CollapsibleSection(
                    title = "Preliminary Examination",
                    icon = Icons.Default.School,
                    color = ThemeConfig.AppColors.study,
                    isExpanded = isPreliminaryExpanded,
                    onToggle = { isPreliminaryExpanded = !isPreliminaryExpanded },
                    progress = prelimsProgress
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
                            android.util.Log.d("SyllabusDebug", "Found ${prelimsSubjects.size} preliminary subjects: ${prelimsSubjects.keys}")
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
                                    val topicWithProgress = topics.first() // Use first topic to get subject info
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
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = subjectColor.copy(alpha = 0.08f)
                                            ),
                                            border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.3f)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Text(
                                                    text = subjectName,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = subjectColor,
                                                    modifier = Modifier.padding(bottom = 8.dp)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(10.dp)  // Slightly thicker progress bar
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(subjectColor.copy(alpha = 0.15f))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(topicWithProgress.prelimsProgress)
                                                            .height(10.dp)
                                                            .background(subjectColor)
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${(topicWithProgress.prelimsProgress * 100).toInt()}% Complete",
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        color = subjectColor
                                                    )
                                                    val status = when {
                                                        topicWithProgress.prelimsProgress >= 1.0f -> "Completed"
                                                        topicWithProgress.prelimsProgress > 0f -> "In Progress"
                                                        else -> "Not Started"
                                                    }
                                                    val statusColor = when {
                                                        topicWithProgress.prelimsProgress >= 1.0f -> ThemeConfig.AppColors.success
                                                        topicWithProgress.prelimsProgress > 0f -> ThemeConfig.AppColors.study
                                                        else -> ThemeConfig.AppColors.textSecondary
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                color = statusColor.copy(alpha = 0.2f),
                                                                shape = RoundedCornerShape(50)
                                                            )
                                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text(
                                                            text = status,
                                                            style = MaterialTheme.typography.bodySmall.copy(
                                                                fontWeight = FontWeight.Medium
                                                            ),
                                                            color = statusColor
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Card(
                                            onClick = { navController.navigate("subject_detail/$subjectId") },
                                            colors = CardDefaults.cardColors(
                                                containerColor = subjectColor.copy(alpha = 0.1f)
                                            ),
                                            border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.2f)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "View Details",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = subjectColor
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.ArrowForward,
                                                    contentDescription = "View Details",
                                                    tint = subjectColor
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

            // Mains Section
            item {
                CollapsibleSection(
                    title = "Mains Examination",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    color = ThemeConfig.AppColors.practice,
                    isExpanded = isMainsExpanded,
                    onToggle = { isMainsExpanded = !isMainsExpanded },
                    progress = mainsProgress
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
                                val topicWithProgress = topics.first() // Use first topic to get subject info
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
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = subjectColor.copy(alpha = 0.08f)
                                        ),
                                        border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.3f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = subjectName,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = subjectColor,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(10.dp)  
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(subjectColor.copy(alpha = 0.15f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(topicWithProgress.mainsProgress)
                                                        .height(10.dp)
                                                        .background(subjectColor)
                                                )
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${(topicWithProgress.mainsProgress * 100).toInt()}% Complete",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Medium
                                                    ),
                                                    color = subjectColor
                                                )
                                                val status = when {
                                                    topicWithProgress.mainsProgress >= 1.0f -> "Completed"
                                                    topicWithProgress.mainsProgress > 0f -> "In Progress"
                                                    else -> "Not Started"
                                                }
                                                val statusColor = when {
                                                    topicWithProgress.mainsProgress >= 1.0f -> ThemeConfig.AppColors.success
                                                    topicWithProgress.mainsProgress > 0f -> ThemeConfig.AppColors.practice
                                                    else -> ThemeConfig.AppColors.textSecondary
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .background(
                                                            color = statusColor.copy(alpha = 0.2f),
                                                            shape = RoundedCornerShape(50)
                                                        )
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = status,
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        color = statusColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Card(
                                        onClick = { navController.navigate("subject_detail/$subjectId") },
                                        colors = CardDefaults.cardColors(
                                            containerColor = subjectColor.copy(alpha = 0.1f)
                                        ),
                                        border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp, horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "View Details",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = subjectColor
                                            )
                                            Icon(
                                                imageVector = Icons.Default.ArrowForward,
                                                contentDescription = "View Details",
                                                tint = subjectColor
                                            )
                                        }
                                    }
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
                    progress = optionalProgress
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
                           
                           android.util.Log.d("SyllabusDebug", "Found ${optionalSubjects.size} optional subjects: ${optionalSubjects.keys}")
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
                                   val topicWithProgress = topics.first() // Use first topic to get subject info
                                   
                                   // Create descriptive name for the subject
                                   val subjectName = when (subjectId) {
                                       21L -> "Psychology Paper I"
                                       22L -> "Psychology Paper II"
                                       else -> "Optional Paper ${subjectId-20}"
                                   }
                                   
                                   val subjectColor = subjectColors[subjectName] ?: ThemeConfig.AppColors.focus
                                   Column {
                                       Card(
                                           modifier = Modifier
                                               .fillMaxWidth()
                                               .padding(bottom = 16.dp),
                                           colors = CardDefaults.cardColors(
                                               containerColor = subjectColor.copy(alpha = 0.08f)
                                           ),
                                           border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.3f)),
                                           shape = RoundedCornerShape(12.dp)
                                       ) {
                                           Column(modifier = Modifier.padding(16.dp)) {
                                               Text(
                                                   text = subjectName,
                                                   style = MaterialTheme.typography.titleMedium.copy(
                                                       fontWeight = FontWeight.Bold
                                                   ),
                                                   color = subjectColor,
                                                   modifier = Modifier.padding(bottom = 8.dp)
                                               )
                                               Box(
                                                   modifier = Modifier
                                                       .fillMaxWidth()
                                                       .height(10.dp)  
                                                       .clip(RoundedCornerShape(5.dp))
                                                       .background(subjectColor.copy(alpha = 0.15f))
                                               ) {
                                                   Box(
                                                       modifier = Modifier
                                                           .fillMaxWidth((topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f)
                                                           .height(10.dp)
                                                           .background(subjectColor)
                                                   )
                                               }
                                               Row(
                                                   modifier = Modifier
                                                       .fillMaxWidth()
                                                       .padding(top = 12.dp),
                                                   horizontalArrangement = Arrangement.SpaceBetween,
                                                   verticalAlignment = Alignment.CenterVertically
                                               ) {
                                                   Text(
                                                       text = "${(((topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f) * 100).toInt()}% Complete",
                                                       style = MaterialTheme.typography.bodyMedium.copy(
                                                           fontWeight = FontWeight.Medium
                                                       ),
                                                       color = subjectColor
                                                   )
                                                   val status = when {
                                                       (topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f >= 1.0f -> "Completed"
                                                       (topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f > 0f -> "In Progress"
                                                       else -> "Not Started"
                                                   }
                                                   val statusColor = when {
                                                       (topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f >= 1.0f -> ThemeConfig.AppColors.success
                                                       (topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f > 0f -> ThemeConfig.AppColors.focus
                                                       else -> ThemeConfig.AppColors.textSecondary
                                                   }
                                                   Box(
                                                       modifier = Modifier
                                                           .background(
                                                               color = statusColor.copy(alpha = 0.2f),
                                                               shape = RoundedCornerShape(50)
                                                           )
                                                           .padding(horizontal = 10.dp, vertical = 6.dp)
                                                   ) {
                                                       Text(
                                                           text = status,
                                                           style = MaterialTheme.typography.bodySmall.copy(
                                                               fontWeight = FontWeight.Medium
                                                           ),
                                                           color = statusColor
                                                       )
                                                   }
                                               }
                                           }
                                       }
                                       Card(
                                           onClick = { navController.navigate("subject_detail/$subjectId") },
                                           colors = CardDefaults.cardColors(
                                               containerColor = subjectColor.copy(alpha = 0.1f)
                                           ),
                                           border = BorderStroke(1.dp, subjectColor.copy(alpha = 0.2f)),
                                           shape = RoundedCornerShape(12.dp),
                                           modifier = Modifier
                                               .fillMaxWidth()
                                       ) {
                                           Row(
                                               modifier = Modifier
                                                   .fillMaxWidth()
                                                   .padding(vertical = 12.dp, horizontal = 16.dp),
                                               horizontalArrangement = Arrangement.SpaceBetween,
                                               verticalAlignment = Alignment.CenterVertically
                                           ) {
                                               Text(
                                                   text = "View Details",
                                                   style = MaterialTheme.typography.labelLarge,
                                                   color = subjectColor
                                               )
                                               Icon(
                                                   imageVector = Icons.Default.ArrowForward,
                                                   contentDescription = "View Details",
                                                   tint = subjectColor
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
                
                CustomIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    onClick = onDismiss,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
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