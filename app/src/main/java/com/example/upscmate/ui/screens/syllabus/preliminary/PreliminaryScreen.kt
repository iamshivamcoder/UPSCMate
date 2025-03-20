package com.example.upscmate.ui.screens.syllabus.preliminary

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
 * Display all preliminary subjects with their progress
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreliminaryScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }
    
    // Initialize syllabus data if needed - using more forceful initialization
    LaunchedEffect(Unit) {
        Timber.d("Initializing Preliminary screen - Forcing data refresh")
        
        // Clear any existing errors
        viewModel.onEvent(SyllabusEvent.ClearError)
        
        // First set preparation type to ensure proper filtering
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.PRELIMS))
        
        // Then clear any existing selection to ensure we get all prelim subjects
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        
        // Then request data initialization and refresh
        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
        
        hasInitialized.value = true
        
        Timber.d("PreliminaryScreen initialization complete")
    }
    
    // Filter for Preliminary subjects only (IDs 1-10)
    val preliminarySubjects = remember(uiState.topics) {
        val filtered = uiState.topics
            // Only include topics that are actually subjects (level 1 entries)
            // AND have IDs in the preliminary range (1-10)
            .filter {
                (it.topic.level == 1 || it.topic.level == null) &&
                        it.topic.id in 1L..10L &&
                        it.topic.parentId == null
            }
            .distinctBy { it.topic.id }
            .sortedBy { it.topic.id }

        Timber.d("Found ${filtered.size} preliminary subjects after filtering: ${filtered.map { it.topic.name }}")
        filtered
    }
    
    // Fallback subjects in case database is empty
    val fallbackSubjects = listOf(
        Triple(1L, "History", "Ancient, Medieval & Modern Indian History"),
        Triple(2L, "Geography", "Indian & World Geography"),
        Triple(3L, "Polity", "Indian Constitution & Governance"),
        Triple(4L, "Economy", "Economic & Social Development"),
        Triple(5L, "Environment", "Ecology & Environment"),
        Triple(6L, "Science & Technology", "General Science & Technology"),
        Triple(7L, "Current Affairs", "Current Events of National & International Importance"),
        Triple(8L, "CSAT", "Civil Services Aptitude Test")
    )
    
    // Use subjects from database if available, otherwise use fallback
    val subjects = if (preliminarySubjects.isNotEmpty()) {
        Timber.d("Using ${preliminarySubjects.size} preliminary subjects from database")
        preliminarySubjects.map { topic ->
            Triple(
                topic.topic.id,
                topic.topic.name,
                topic.topic.description ?: "UPSC Preliminary subject"
            )
        }
    } else {
        Timber.d("Using fallback preliminary subjects")
        fallbackSubjects
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preliminary Exam") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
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
        if (uiState.isLoading) {
            LoadingSpinner(message = "Loading preliminary subjects...")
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
                    
                    SyllabusCard(
                        title = title,
                        subtitle = subtitle,
                        progress = preliminarySubjects.find { it.topic.id == subjectId }?.prelimsProgress
                            ?: 0f,
                        onClick = {
                            // Navigate using subject_detail route with appropriate ID
                            navController.navigate("subject_detail/$subjectId")
                            Timber.d("Navigating to subject_detail/$subjectId from PreliminaryScreen")
                        }
                    )
                }
            }
        }
    }
}

/**
 * Main entry point for the Preliminary screen used in navigation.
 * This is a wrapper function to avoid conflict with PreliminarySubjectScreen.kt
 */
@Composable
fun PreliminaryScreen(navController: NavController) {
    PreliminaryScreenContent(navController)
}