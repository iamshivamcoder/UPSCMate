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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.common.errors.ErrorMessage
import com.example.upscmate.ui.components.common.progress.LoadingSpinner
import com.example.upscmate.ui.components.syllabus.InfoCard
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
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasInitialized = remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        Timber.d("Initializing Preliminary screen - Forcing data refresh")
        
        viewModel.onEvent(SyllabusEvent.ClearError)
        // Use combined Initialize event to avoid race conditions
        viewModel.onEvent(SyllabusEvent.Initialize(
            preparationType = PreparationType.PRELIMS,
            subjectId = null
        ))
        
        hasInitialized.value = true
        
        Timber.d("PreliminaryScreen initialization complete")
    }
    
    val preliminarySubjects = remember(uiState.topics) {
        val filtered = uiState.topics
            .filter {
                (it.topic.level == 1) &&
                        it.topic.id in 1L..10L &&
                        it.topic.parentId == null
            }
            .distinctBy { it.topic.id }
            .sortedBy { it.topic.id }

        Timber.d("Found ${filtered.size} preliminary subjects after filtering: ${filtered.map { it.topic.name }}")
        filtered
    }
    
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
            // PERFORMANCE: Pre-compute a map of subjectId to progress outside the LazyColumn
            // to avoid O(N) .find{} lookups on every item composition during scrolling.
            val progressMap = remember(preliminarySubjects) {
                preliminarySubjects.associate { it.topic.id to it.prelimsProgress }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // PERFORMANCE: Provide a unique key to LazyColumn items to prevent unnecessary re-renders.
                items(
                    count = subjects.size,
                    key = { index -> subjects[index].first }
                ) { index ->
                    val (subjectId, title, subtitle) = subjects[index]
                    
                    InfoCard(
                        title = title,
                        subtitle = subtitle,
                        progress = progressMap[subjectId] ?: 0f,
                        onClick = {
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