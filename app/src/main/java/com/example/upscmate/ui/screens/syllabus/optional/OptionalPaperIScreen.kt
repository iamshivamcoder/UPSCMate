package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ProgressSelectorRow
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalPaperIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
    var topicProgressMap by remember { mutableStateOf(mutableMapOf<String, String>()) }

    Scaffold(
        modifier = modifier,  // Apply the modifier here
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
                    },
                    progressOptions = progressOptions
                )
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