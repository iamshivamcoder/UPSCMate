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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsScreenContent(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasInitialized = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        Timber.d("Initializing Mains screen - Forcing data refresh")

        viewModel.onEvent(SyllabusEvent.ClearError)
        // Use combined Initialize event to avoid race conditions
        viewModel.onEvent(SyllabusEvent.Initialize(
            preparationType = PreparationType.MAINS,
            subjectId = null
        ))
        hasInitialized.value = true
        
        Timber.d("MainsScreen initialization complete")
    }
    
    val mainsSubjects = remember(uiState.topics) {
        val filtered = uiState.topics
            .filter {
                (it.topic.level == 1) &&
                        it.topic.id in 11L..15L &&
                        it.topic.parentId == null
            }
            .distinctBy { it.topic.id }
            .sortedBy { it.topic.id }

        Timber.d("Found ${filtered.size} mains subjects after filtering: ${filtered.map { it.topic.name }}")
        filtered
    }
    
    val fallbackSubjects = listOf(
        Triple(11L, "General Studies Paper I", "Indian Heritage, Culture, History & Geography"),
        Triple(12L, "General Studies Paper II", "Governance, Constitution & International Relations"),
        Triple(13L, "General Studies Paper III", "Economy, Science & Technology, Environment"),
        Triple(14L, "General Studies Paper IV", "Ethics, Integrity & Aptitude"),
        Triple(15L, "Essay Paper", "Current Issues & General Essays")
    )
    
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
            // PERFORMANCE: Pre-compute progress lookup map outside LazyColumn to convert O(N) .find {}
            // inside items() to O(1) lookups.
            val progressMap = remember(mainsSubjects) {
                mainsSubjects.associate { it.topic.id to it.mainsProgress }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // PERFORMANCE: Use unique key to prevent unnecessary re-renders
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
                            Timber.d("Navigating to subject_detail/$subjectId from MainsScreen")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainsScreen(navController: NavController) {
    MainsScreenContent(navController = navController)
}