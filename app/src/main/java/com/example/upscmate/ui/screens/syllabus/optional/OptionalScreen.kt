package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.feedback.ErrorMessage
import com.example.upscmate.ui.components.common.feedback.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

/**
 * Display all optional subjects with their progress
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }
    
    // Initialize syllabus data if needed - using more forceful initialization
    LaunchedEffect(Unit) {
        Timber.d("Initializing Optional screen - Forcing data refresh")

        // Clear any existing errors
        viewModel.onEvent(SyllabusEvent.ClearError)
        
        // First set preparation type to ensure proper filtering
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))  // Optional papers use MAINS preparation type
        // Then clear any existing selection to ensure we get all optional subjects
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        // Then request an initial data load if needed
        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        // Always refresh topics after initialization
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
        hasInitialized.value = true
        
        Timber.d("OptionalScreen initialization complete")
    }
    
    // Filter for Optional subjects only (IDs 21-30)
    val optionalSubjects = remember(uiState.topics) {
        val filtered = uiState.topics
            // Only include topics that are actually subjects (level 1 entries)
            // AND have IDs in the optional range (21-30)
            .filter {
                (it.topic.level == 1 || it.topic.level == null) &&
                        it.topic.id in 21L..30L &&
                        it.topic.parentId == null
            }
            .distinctBy { it.topic.id }
            .sortedBy { it.topic.id }

        Timber.d("Found ${filtered.size} optional subjects after filtering: ${filtered.map { it.topic.name }}")
        filtered
    }
    
    // Fallback subjects in case database is empty
    val fallbackSubjects = listOf(
        Triple(21L, "Psychology Paper I", "Foundations of Psychology"),
        Triple(22L, "Psychology Paper II", "Applied Psychology"),
        Triple(23L, "Public Administration I", "Administrative Theory"),
        Triple(24L, "Public Administration II", "Indian Administration")
    )
    
    // Use subjects from database if available, otherwise use fallback
    val subjects = if (optionalSubjects.isNotEmpty()) {
        Timber.d("Using ${optionalSubjects.size} optional subjects from database")
        optionalSubjects.map { topic ->
            Triple(
                topic.topic.id,
                topic.topic.name,
                topic.topic.description ?: "UPSC Optional subject"
            )
        }
    } else {
        Timber.d("Using fallback optional subjects")
        fallbackSubjects
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Optional Subjects") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.focus,
                    navigationIconContentColor = ThemeConfig.AppColors.focus
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingSpinner(message = "Loading optional subjects...")
        } else if (uiState.error != null) {
            ErrorMessage(
                message = uiState.error ?: "Unknown error loading subjects",
                onRetry = { 
                    viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                    viewModel.onEvent(SyllabusEvent.RefreshTopics)
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(subjects.size) { index ->
                    val (subjectId, title, subtitle) = subjects[index]
                    
                    // Calculate progress by averaging prelims and mains progress
                    val progress = optionalSubjects.find { it.topic.id == subjectId }?.let {
                        (it.prelimsProgress + it.mainsProgress) / 2
                    } ?: 0f
                    
                    SyllabusCard(
                        title = title,
                        subtitle = subtitle,
                        progress = progress,
                        onClick = {
                            // Navigate using subject_detail route with appropriate ID
                            navController.navigate("subject_detail/$subjectId")
                            Timber.d("Navigating to subject_detail/$subjectId from OptionalScreen")
                        }
                    )
                }
            }
        }
    }
}

/**
 * Main entry point for the Optional screen used in navigation.
 * This is a wrapper function to avoid conflict with OptionalSubjectScreen.kt
 */
@Composable
fun OptionalScreen(navController: NavController) {
    OptionalScreenContent(navController)
}