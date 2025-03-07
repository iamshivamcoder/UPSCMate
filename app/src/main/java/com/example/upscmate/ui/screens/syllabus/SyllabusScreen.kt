
package com.example.upscmate.ui.screens.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ProgressCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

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

    // Progress tracking states
    val prelimsProgress = remember { mutableFloatStateOf(0.45f) }
    val mainsProgress = remember { mutableFloatStateOf(0.30f) }
    val optionalProgress = remember { mutableFloatStateOf(0.25f) }

    // Add a way to manually reinitialize the syllabus
    var showReinitializeDialog by remember { mutableStateOf(false) }

    if (showReinitializeDialog) {
        AlertDialog(
            onDismissRequest = { showReinitializeDialog = false },
            title = { Text("Reinitialize Syllabus?") },
            text = { Text("This will reset your syllabus data. Are you sure?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                        showReinitializeDialog = false
                    }
                ) {
                    Text("Yes, Reinitialize")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showReinitializeDialog = false }
                ) {
                    Text("Cancel")
                }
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPSC Syllabus") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
                       onDismiss = {
                           viewModel.onEvent(SyllabusEvent.ClearError)
                       }
                   )
                }
            }
            
            // Show loading indicator during initialization
            if (uiState.isLoading) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = ThemeConfig.AppColors.study)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading syllabus data...", style = MaterialTheme.typography.bodyMedium)
                    }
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
                        Text(
                            text = "Syllabus Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Topics loaded: ${uiState.topics.size}")
                        Text("Subject IDs: ${uiState.topics.map { it.topic.subjectId }.distinct().sorted().joinToString()}")
                        if (uiState.topics.isEmpty() && !uiState.isLoading) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThemeConfig.AppColors.study
                                )
                            ) {
                                Text("Initialize Syllabus")
                            }
                        }
                    }
                }
            }

            // Overall Progress Section
            item {
                OverallProgressCard(
                    prelimsProgress = prelimsProgress.value,
                    mainsProgress = mainsProgress.value,
                    optionalProgress = optionalProgress.value
                )
            }

            // Progress Breakdown Section
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { navController.navigate("syllabus_progress") },
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Progress Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        ProgressBreakdownItem(
                            label = "Prelims",
                            progress = prelimsProgress.value,
                            color = ThemeConfig.AppColors.study
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ProgressBreakdownItem(
                            label = "Mains",
                            progress = mainsProgress.value,
                            color = ThemeConfig.AppColors.practice
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ProgressBreakdownItem(
                            label = "Optional",
                            progress = optionalProgress.value,
                            color = ThemeConfig.AppColors.focus
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { showReinitializeDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Reinitialize Syllabus", style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "View Details",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.study
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View Details",
                                tint = ThemeConfig.AppColors.study,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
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
                    progress = prelimsProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                color = ThemeConfig.AppColors.study
                            )
                        } else {
                            // Filter subjects for Preliminary section
                            val prelimsSubjects = uiState.topics
                                .filter { it.topic.subjectId in 1L..10L } // IDs 1-10 are Preliminary subjects
                                .groupBy { it.topic.subjectId }
                            android.util.Log.d("SyllabusDebug", "Found ${prelimsSubjects.size} preliminary subjects: ${prelimsSubjects.keys}")
                            if (prelimsSubjects.isEmpty() && uiState.error == null) {
                                Text(
                                    text = "No subjects available. Tap to initialize syllabus.",
                                    modifier = Modifier.clickable { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) }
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
                                    ProgressCard(
                                        title = subjectName,
                                        progress = topicWithProgress.prelimsProgress,
                                        color = ThemeConfig.AppColors.study,
                                        onClick = {
                                            navController.navigate("subject_detail/$subjectId")
                                        }
                                    )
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
                    progress = mainsProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                color = ThemeConfig.AppColors.practice
                            )
                        } else {
                            val mainsSubjects = uiState.topics
                                .filter { it.topic.subjectId in 11L..15L }
                                .groupBy { it.topic.subjectId }
                            android.util.Log.d("SyllabusDebug", "Found ${mainsSubjects.size} mains subjects: ${mainsSubjects.keys}")
                            // Additional logging to check what topics are available in uiState
                            val allTopics = uiState.topics
                            val distinctSubjectIds = allTopics.map { it.topic.subjectId }.distinct()
                            android.util.Log.d("SyllabusDebug", "Available subjectIds in topics: $distinctSubjectIds")
                            if (mainsSubjects.isEmpty() && uiState.error == null) {
                                Text(
                                    text = "No subjects available. Tap to initialize syllabus.",
                                    modifier = Modifier.clickable { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) }
                                )
                            } else {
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
                                    ProgressCard(
                                        title = subjectName,
                                        progress = topicWithProgress.mainsProgress,
                                        color = ThemeConfig.AppColors.practice,
                                        onClick = {
                                            navController.navigate("subject_detail/$subjectId")
                                        }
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
                    progress = optionalProgress.value
                ) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                color = ThemeConfig.AppColors.focus
                            )
                        } else {
                           // Filter optional subjects by ID range
                           val optionalSubjects = uiState.topics
                               .filter { it.topic.subjectId in 21L..30L } // IDs 21-30 are Optional subjects
                               .groupBy { it.topic.subjectId }
                           
                           android.util.Log.d("SyllabusDebug", "Found ${optionalSubjects.size} optional subjects: ${optionalSubjects.keys}")
                           // Additional logging to check what topics are available in uiState
                           val distinctSubjectIds = uiState.topics.map { it.topic.subjectId }.distinct()
                           android.util.Log.d("SyllabusDebug", "Available subjectIds in topics: $distinctSubjectIds")
                           if (optionalSubjects.isEmpty() && uiState.error == null) {
                               Text(
                                   text = "No subjects available. Tap to initialize syllabus.",
                                   modifier = Modifier.clickable { viewModel.onEvent(SyllabusEvent.InitializeSyllabus) }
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
                                   
                                   ProgressCard(
                                       title = subjectName,
                                       progress = (topicWithProgress.prelimsProgress + topicWithProgress.mainsProgress) / 2f,
                                       color = ThemeConfig.AppColors.focus,
                                       onClick = { 
                                           navController.navigate("subject_detail/$subjectId")
                                       }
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

@Composable
fun OverallProgressCard(
    prelimsProgress: Float,
    mainsProgress: Float,
    optionalProgress: Float,
    modifier: Modifier = Modifier
) {
    val overallProgress = (prelimsProgress + mainsProgress + optionalProgress) / 3

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Overall Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = ThemeConfig.AppColors.study,
                    strokeWidth = 8.dp,
                    trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f),
                )
                Text(
                    text = "${(overallProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.study
                )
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
fun CollapsibleSection(
    title: String,
    icon: ImageVector,
    color: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    progress: Float? = null,
    content: @Composable () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Section header with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section icon
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
                
                // Title and progress bar column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = color
                    )
                    if (progress != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = color,
                            trackColor = color.copy(alpha = 0.1f),
                        )
                    }
                }
                
                // Expand/collapse arrow
                val rotationState by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    label = "Arrow Rotation"
                )
                
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = color,
                    modifier = Modifier.rotate(rotationState)
                )
            }
            
            // Divider when expanded
            if (isExpanded) {
                HorizontalDivider(
                    color = color.copy(alpha = 0.1f),
                    thickness = 1.dp
                )
            }
            
            // Expandable content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Box(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    content()
                }
            }
        }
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