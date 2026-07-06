package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.upscmate.ui.components.syllabus.CommonSubjectDetailScreen
import com.example.upscmate.ui.components.syllabus.CommonSubjectOverviewScreen
import com.example.upscmate.ui.components.syllabus.SubjectConstants
import com.example.upscmate.ui.components.syllabus.SubjectNameResolver
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusSubjectInitEffect
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@Composable
fun MainsScreen(
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasInitialized = remember { mutableStateOf(false) }
   
    // Initialize syllabus data if needed
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            Timber.d("Initializing Mains subjects screen")
            // Use combined Initialize event to avoid race conditions
            viewModel.onEvent(SyllabusEvent.Initialize(
                preparationType = PreparationType.MAINS,
                subjectId = null
            ))
            hasInitialized.value = true
        }
    }
   
    // Filter for Mains subjects from database
    val mainsPapers = remember(uiState.topics) {
        uiState.topics
            .filter { it.topic.subjectId in 11L..15L }
            .distinctBy { it.topic.subjectId }
            .sortedBy { it.topic.subjectId }
    }
   
    // Use centralized constants for papers data - fallback if no subjects
    val papers = remember(mainsPapers) {
        if (mainsPapers.isNotEmpty()) {
            mainsPapers.map { topic ->
                SubjectConstants.SubjectInfo(
                    id = topic.topic.subjectId,
                    name = topic.topic.name,
                    description = topic.topic.description ?: "UPSC Mains paper"
                )
            }
        } else {
            SubjectConstants.MAINS_PAPERS
        }
    }
   
    if (hasInitialized.value) {
        Timber.d("Displaying ${papers.size} mains papers")
    }

    CommonSubjectOverviewScreen(
        navController = navController,
        title = "UPSC Mains",
        preparationType = PreparationType.MAINS,
        viewModel = viewModel
    ) {
        // PERFORMANCE: Pre-compute lookup map for O(1) access instead of O(N) inside items loop
        val progressMap = remember(mainsPapers) {
            mainsPapers.associate { it.topic.subjectId to it.mainsProgress }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // PERFORMANCE: Provide unique key to LazyColumn items to prevent unnecessary re-renders
            items(
                count = papers.size,
                key = { index -> papers[index].id }
            ) { index ->
                val subjectInfo = papers[index]
               
                SyllabusCard(
                    title = subjectInfo.name,
                    subtitle = subjectInfo.description,
                    progress = progressMap[subjectInfo.id] ?: 0f,
                    onClick = {
                        navController.navigate("subject_detail/${subjectInfo.id}")
                        Timber.d("Navigating to subject_detail/${subjectInfo.id} for ${subjectInfo.name}")
                    }
                )
            }
            item {
                SyllabusCard(
                    title = "More Resources Coming Soon",
                    subtitle = "We're working on adding more UPSC Mains preparation resources",
                    progress = 0f,
                    onClick = { }
                )
            }
        }
    }
}

@Composable
fun MainsSubjectScreen(
    subjectId: Long,
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Use centralized initialization effect - eliminates duplicate code
    SyllabusSubjectInitEffect(
        subjectId = subjectId,
        preparationType = PreparationType.MAINS,
        viewModel = viewModel,
        screenName = "MainsSubjectScreen"
    )
    
    CommonSubjectDetailScreen(
        subjectId = subjectId,
        navController = navController,
        preparationType = PreparationType.MAINS,
        viewModel = viewModel,
        // Use centralized name resolver - eliminates duplicate fallback logic
        getSubjectName = { id ->
            SubjectNameResolver.getSubjectName(id, uiState.topics, PreparationType.MAINS)
        }
    )
}