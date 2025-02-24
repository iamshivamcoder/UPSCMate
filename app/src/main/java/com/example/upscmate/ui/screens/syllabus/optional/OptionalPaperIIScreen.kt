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

// Move static content outside composable
private val subjectsList = listOf(
    "Agriculture",
    "Animal Husbandry",
    "Anthropology",
    "Botany",
    "Chemistry",
    "Civil Engineering",
    "Commerce",
    "Economics",
    "Geography",
    "History",
    "Law",
    "Mathematics",
    "Mechanical Engineering",
    "Philosophy",
    "Physics",
    "Political Science",
    "Psychology",
    "Public Administration",
    "Sociology",
    "Statistics",
    "Zoology"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalPaperIIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    var selectedSubject by remember { mutableStateOf("Agriculture") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Optional Paper II") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Select Optional Subject",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = subjectsList,
                    key = { it } // Add key for better recycling
                ) { subject ->
                    SubjectCard(
                        subject = subject,
                        isSelected = subject == selectedSubject,
                        onSelect = { 
                            selectedSubject = subject
                            if (subject == "Psychology") {
                                // Navigate to Psychology content
                                navController.navigate("syllabus/optional/psychology")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColors = CardDefaults.cardColors(
        containerColor = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    )
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = cardColors
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSelect)
                .padding(16.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

// Topics data structure moved outside composable
private val psychologyTopics = listOf(
    "Applications of Psychology" to listOf(
        "Clinical Psychology",
        "Counseling Psychology",
        "Organizational Behavior",
        "School Psychology",
        "Community Psychology"
    ),
    "Psychological Assessment" to listOf(
        "Intelligence Testing",
        "Personality Assessment",
        "Aptitude Testing",
        "Neuropsychological Assessment",
        "Clinical Assessment"
    ),
    "Therapeutic Approaches" to listOf(
        "Psychoanalytic Therapy",
        "Behavior Therapy",
        "Cognitive Therapy",
        "Humanistic Therapy",
        "Group Therapy"
    ),
    "Industrial/Organizational" to listOf(
        "Personnel Selection",
        "Training and Development",
        "Performance Management",
        "Work Motivation",
        "Leadership"
    ),
    "Current Trends" to listOf(
        "Positive Psychology",
        "Health Psychology",
        "Environmental Psychology",
        "Cross-Cultural Psychology",
        "Sports Psychology"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PsychologyPaperIIContent(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = psychologyTopics

    var selectedProgress by remember { mutableStateOf(mutableMapOf<String, Float>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Psychology Paper II",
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

@OptIn(ExperimentalMaterial3Api::class)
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