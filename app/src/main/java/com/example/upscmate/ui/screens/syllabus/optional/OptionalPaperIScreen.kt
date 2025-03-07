package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.ProgressSelectorRow
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalPaperIScreen(
   navController: NavController,
   modifier: Modifier = Modifier,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
   var topicProgressMap by remember { mutableStateOf(mutableMapOf<String, String>()) }
   val uiState by viewModel.uiState.collectAsState()
   
   // Fetch data for Psychology Paper I
   LaunchedEffect(Unit) {
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.BOTH))
       viewModel.onEvent(SyllabusEvent.SelectSubject(21L)) // Psychology Paper I now has ID 21 (was 8)
       viewModel.onEvent(SyllabusEvent.RefreshTopics)
   }

   Scaffold(
       modifier = modifier,
       topBar = {
           TopAppBar(
               title = { 
                   Text(
                       "Psychology Paper I",
                       color = ThemeConfig.AppColors.focus
                   )
               },
               navigationIcon = {
                   IconButton(onClick = { navController.navigateUp() }) {
                       Icon(
                           Icons.AutoMirrored.Filled.ArrowBack,
                           contentDescription = "Back",
                           tint = ThemeConfig.AppColors.focus
                       )
                   }
               },
               colors = TopAppBarDefaults.topAppBarColors(
                   containerColor = MaterialTheme.colorScheme.surface
               )
           )
       }
   ) { paddingValues ->
       if (uiState.isLoading) {
           Box(
               modifier = Modifier
                   .fillMaxSize()
                   .padding(paddingValues),
               contentAlignment = Alignment.Center
           ) {
               CircularProgressIndicator()
           }
       } else if (uiState.error != null) {
           Box(
               modifier = Modifier
                   .fillMaxSize()
                   .padding(paddingValues),
               contentAlignment = Alignment.Center
           ) {
               Text("Error: ${uiState.error}")
           }
       } else {
           LazyColumn(
               modifier = Modifier
                   .fillMaxSize()
                   .padding(paddingValues)
                   .padding(16.dp),
               verticalArrangement = Arrangement.spacedBy(24.dp)
           ) {
               // Core Concepts
               item {
                   ChapterSection(
                       chapterName = "Core Concepts",
                       topics = listOf(
                           "Foundations" to listOf(
                               "Methods of Psychological Enquiry",
                               "Different Schools of Psychology",
                               "Contemporary Psychology",
                               "Research Methods"
                           ),
                           "Biological Basis" to listOf(
                               "Brain and Neural Mechanism",
                               "Consciousness and Sleep",
                               "Memory and Learning",
                               "Language Processing"
                           )
                       ),
                       topicProgressMap = topicProgressMap,
                       onProgressChange = { subtopic, progress ->
                           topicProgressMap = topicProgressMap.toMutableMap().apply {
                               this[subtopic] = progress
                           }
                           
                           // Convert string progress to float
                           val progressFloat = when(progress) {
                               "0%" -> 0f
                               "25%" -> 0.25f
                               "50%" -> 0.5f
                               "75%" -> 0.75f
                               "100%" -> 1f
                               else -> 0f
                           }
                           
                           // Update in database
                           viewModel.updateTopicProgressByName(subtopic, progressFloat)
                       },
                       progressOptions = progressOptions
                   )
               }

               // Human Development
               item {
                   ChapterSection(
                       chapterName = "Human Development",
                       topics = listOf(
                           "Developmental Aspects" to listOf(
                               "Physical Development",
                               "Cognitive Development",
                               "Social Development",
                               "Emotional Development"
                           ),
                           "Lifespan Development" to listOf(
                               "Childhood Development",
                               "Adolescent Development",
                               "Adult Development",
                               "Aging Process"
                           )
                       ),
                       topicProgressMap = topicProgressMap,
                       onProgressChange = { subtopic, progress ->
                           topicProgressMap = topicProgressMap.toMutableMap().apply {
                               this[subtopic] = progress
                           }
                           
                           // Convert string progress to float
                           val progressFloat = when(progress) {
                               "0%" -> 0f
                               "25%" -> 0.25f
                               "50%" -> 0.5f
                               "75%" -> 0.75f
                               "100%" -> 1f
                               else -> 0f
                           }
                           
                           // Update in database
                           viewModel.updateTopicProgressByName(subtopic, progressFloat)
                       },
                       progressOptions = progressOptions
                   )
               }

               // Cognitive Processes
               item {
                   ChapterSection(
                       chapterName = "Cognitive Processes",
                       topics = listOf(
                           "Intelligence and Cognition" to listOf(
                               "Theories of Intelligence",
                               "Individual Differences",
                               "Emotional Intelligence",
                               "Multiple Intelligences"
                           ),
                           "Learning and Memory" to listOf(
                               "Memory Processes",
                               "Learning Theories",
                               "Problem Solving",
                               "Critical Thinking"
                           )
                       ),
                       topicProgressMap = topicProgressMap,
                       onProgressChange = { subtopic, progress ->
                           topicProgressMap = topicProgressMap.toMutableMap().apply {
                               this[subtopic] = progress
                           }
                           
                           // Convert string progress to float
                           val progressFloat = when(progress) {
                               "0%" -> 0f
                               "25%" -> 0.25f
                               "50%" -> 0.5f
                               "75%" -> 0.75f
                               "100%" -> 1f
                               else -> 0f
                           }
                           
                           // Update in database
                           viewModel.updateTopicProgressByName(subtopic, progressFloat)
                       },
                       progressOptions = progressOptions
                   )
               }

               // Personality and Behavior
               item {
                   ChapterSection(
                       chapterName = "Personality and Behavior",
                       topics = listOf(
                           "Personality Theories" to listOf(
                               "Psychodynamic Approach",
                               "Behavioral Theories",
                               "Humanistic Perspective",
                               "Trait Theories"
                           ),
                           "Behavioral Psychology" to listOf(
                               "Motivation and Emotion",
                               "Social Behavior",
                               "Individual Differences",
                               "Behavioral Assessment"
                           )
                       ),
                       topicProgressMap = topicProgressMap,
                       onProgressChange = { subtopic, progress ->
                           topicProgressMap = topicProgressMap.toMutableMap().apply {
                               this[subtopic] = progress
                           }
                           
                           // Convert string progress to float
                           val progressFloat = when(progress) {
                               "0%" -> 0f
                               "25%" -> 0.25f
                               "50%" -> 0.5f
                               "75%" -> 0.75f
                               "100%" -> 1f
                               else -> 0f
                           }
                           
                           // Update in database
                           viewModel.updateTopicProgressByName(subtopic, progressFloat)
                       },
                       progressOptions = progressOptions
                   )
               }

               // Clinical Psychology
               item {
                   ChapterSection(
                       chapterName = "Clinical Psychology",
                       topics = listOf(
                           "Mental Health" to listOf(
                               "Psychological Disorders",
                               "Diagnostic Systems",
                               "Treatment Approaches",
                               "Mental Health Care"
                           ),
                           "Therapeutic Methods" to listOf(
                               "Psychotherapy",
                               "Cognitive Therapy",
                               "Behavioral Interventions",
                               "Group Therapy"
                           )
                       ),
                       topicProgressMap = topicProgressMap,
                       onProgressChange = { subtopic, progress ->
                           topicProgressMap = topicProgressMap.toMutableMap().apply {
                               this[subtopic] = progress
                           }
                           
                           // Convert string progress to float
                           val progressFloat = when(progress) {
                               "0%" -> 0f
                               "25%" -> 0.25f
                               "50%" -> 0.5f
                               "75%" -> 0.75f
                               "100%" -> 1f
                               else -> 0f
                           }
                           
                           // Update in database
                           viewModel.updateTopicProgressByName(subtopic, progressFloat)
                       },
                       progressOptions = progressOptions
                   )
               }
           }
       }
   }
}

@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    topicProgressMap: Map<String, String>,
    onProgressChange: (String, String) -> Unit,
    progressOptions: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = ThemeConfig.AppColors.cardBackground
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Chapter header
            Text(
                text = chapterName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            HorizontalDivider(
                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            // Topics
            topics.forEach { (topic, subtopics) ->
                Text(
                    text = topic,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                subtopics.forEach { subtopic ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = subtopic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        ProgressSelectorRow(
                            options = progressOptions,
                            selectedOption = topicProgressMap[subtopic] ?: progressOptions[0],
                            onOptionSelected = { progress -> onProgressChange(subtopic, progress) }
                        )
                    }
                }
                
                if (topic != topics.last().first) {
                    HorizontalDivider(
                        color = ThemeConfig.AppColors.border.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}