package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalPaperIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = listOf(
        "Foundations of Psychology" to listOf(
            "Methods of Psychology Research",
            "Human Development",
            "Learning Process",
            "Memory and Forgetting",
            "Thinking and Problem Solving",
            "Motivation and Emotion",
            "Intelligence and Aptitude",
            "Personality",
            "Attitudes and Values"
        ),
        "Psychopathology" to listOf(
            "Concepts of Normality-Abnormality",
            "Classification of Disorders",
            "Anxiety Disorders",
            "Mood Disorders",
            "Schizophrenia",
            "Personality Disorders"
        ),
        "Research Methods and Statistics" to listOf(
            "Research Methods",
            "Statistical Analysis",
            "Experimental Designs",
            "Research Ethics",
            "Data Collection Techniques"
        ),
        "Social-Cultural Basis" to listOf(
            "Socialization Process",
            "Social Influence",
            "Group Dynamics",
            "Cultural Influence",
            "Gender and Society"
        ),
        "Learning and Cognition" to listOf(
            "Classical Conditioning",
            "Operant Conditioning",
            "Social Learning",
            "Cognitive Processes",
            "Information Processing"
        )
    )

    var selectedProgress by remember { mutableStateOf(mutableMapOf<String, Float>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Psychology Paper I",
                        color = ThemeConfig.AppColors.study
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.contentBackground
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(topics) { (chapter, subtopics) ->
                ChapterCard(
                    chapter = chapter,
                    topics = subtopics,
                    progress = selectedProgress.getOrDefault(chapter, 0f),
                    onProgressChange = { progress ->
                        selectedProgress = selectedProgress.toMutableMap().apply {
                            put(chapter, progress)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: String,
    topics: List<String>,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = ThemeConfig.AppColors.cardBackground
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = chapter,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            topics.forEach { topic ->
                TopicItem(
                    topic = topic,
                    progress = progress,
                    onProgressChange = onProgressChange
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun TopicItem(
    topic: String,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = topic,
            style = MaterialTheme.typography.bodyLarge,
            color = ThemeConfig.AppColors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProgressChip(
                text = "Not Known",
                isSelected = progress == 0f,
                onClick = { onProgressChange(0f) },
                color = ThemeConfig.AppColors.not_started
            )
            ProgressChip(
                text = "Basic",
                isSelected = progress == 0.33f,
                onClick = { onProgressChange(0.33f) },
                color = ThemeConfig.AppColors.beginner
            )
            ProgressChip(
                text = "Good",
                isSelected = progress == 0.67f,
                onClick = { onProgressChange(0.67f) },
                color = ThemeConfig.AppColors.good
            )
            ProgressChip(
                text = "Complete",
                isSelected = progress == 1f,
                onClick = { onProgressChange(1f) },
                color = ThemeConfig.AppColors.excellent
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgressChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    color: androidx.compose.ui.graphics.Color
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { 
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) color else ThemeConfig.AppColors.textSecondary
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color
        ),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}