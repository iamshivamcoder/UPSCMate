package com.example.upscmate.ui.screens.syllabus.mains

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Timber.d("Initializing Mains screen - Forcing data refresh")

        // Clear any existing errors
        viewModel.onEvent(SyllabusEvent.ClearError)
        
        // First set preparation type to ensure proper filtering
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
        // Then clear any existing selection to ensure we get all mains subjects
        viewModel.onEvent(SyllabusEvent.SelectSubject(null))
        // Then request an initial data load if needed
        viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
        // Always refresh topics after initialization
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
        hasInitialized.value = true
        
        Timber.d("MainsScreen initialization complete")
    }
    
    // Filter for Mains subjects only (IDs 11-15)
    val mainsSubjects = remember(uiState.topics) {
        val filtered = uiState.topics
            // Only include topics that are actually subjects (level 1 entries)
            // AND have IDs in the mains range (11-15)
            .filter {
                (it.topic.level == 1 || it.topic.level == null) &&
                        it.topic.id in 11L..15L &&
                        it.topic.parentId == null
            }
            .distinctBy { it.topic.id }
            .sortedBy { it.topic.id }

        Timber.d("Found ${filtered.size} mains subjects after filtering: ${filtered.map { it.topic.name }}")
        filtered
    }
    
    // Fallback subjects in case database is empty
    val fallbackSubjects = listOf(
        Triple(11L, "General Studies Paper I", "Indian Heritage, Culture, History & Geography"),
        Triple(12L, "General Studies Paper II", "Governance, Constitution & International Relations"),
        Triple(13L, "General Studies Paper III", "Economy, Science & Technology, Environment"),
        Triple(14L, "General Studies Paper IV", "Ethics, Integrity & Aptitude"),
        Triple(15L, "Essay Paper", "Current Issues & General Essays")
    )
    
    // Use subjects from database if available, otherwise use fallback
    val subjects = if (mainsSubjects.isNotEmpty()) {
        Timber.d("Using ${mainsSubjects.size} mains subjects from database")
        mainsSubjects.map { topic ->
            Triple(
                topic.topic.id,
                topic.topic.name,
                topic.topic.description ?: "UPSC Mains paper"
            )
        }
    } else {
        Timber.d("Using fallback mains subjects")
        fallbackSubjects
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPSC Mains") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.practice
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.practice,
                    navigationIconContentColor = ThemeConfig.AppColors.practice
                )
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingSpinner(message = "Loading UPSC Mains subjects...")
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
                        progress = mainsSubjects.find { it.topic.id == subjectId }?.mainsProgress
                            ?: 0f,
                        onClick = {
                            // Navigate using subject_detail route with appropriate ID
                            navController.navigate("subject_detail/$subjectId")
                            Timber.d("Navigating to subject_detail/$subjectId from MainsScreen")
                        }
                    )
                }
            }
        }
    }
}

/**
 * Main entry point for the Mains screen used in navigation.
 * This is a wrapper function to avoid conflict with MainsSubjectScreen.kt
 */
@Composable
fun MainsScreen(navController: NavController) {
    MainsScreenContent(navController = navController)
}