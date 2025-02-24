package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsGSIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = listOf(
        "Indian Heritage and Culture" to listOf(
            "Art Forms" to listOf(
                "Classical Dances",
                "Music Traditions",
                "Folk Arts",
                "Performing Arts"
            ),
            "Architecture" to listOf(
                "Ancient Architecture",
                "Temple Architecture",
                "Medieval Architecture",
                "Modern Architecture"
            ),
            "Literature" to listOf(
                "Ancient Literature",
                "Medieval Literature",
                "Modern Literature",
                "Regional Literature"
            )
        ),
        "Modern Indian History" to listOf(
            "Colonial Period" to listOf(
                "British East India Company",
                "Colonial Administration",
                "Economic Policies",
                "Social Reforms"
            ),
            "Freedom Movement" to listOf(
                "Nationalist Movement",
                "Revolutionary Movement",
                "Gandhian Era",
                "Indian National Congress"
            ),
            "Post Independence" to listOf(
                "Integration of States",
                "Economic Development",
                "Foreign Relations",
                "Social Changes"
            )
        ),
        "World History" to listOf(
            "World Wars" to listOf(
                "Causes of World Wars",
                "Major Battles",
                "Impact on World",
                "Post-War World"
            ),
            "Cold War Era" to listOf(
                "Formation of Blocs",
                "Arms Race",
                "Proxy Wars",
                "Fall of USSR"
            ),
            "Decolonization" to listOf(
                "Asian Independence",
                "African Independence",
                "Neo-Colonialism",
                "Modern Conflicts"
            )
        )
    )

    var selectedProgress by remember { mutableStateOf(mutableMapOf<String, Float>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("General Studies Paper I") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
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
            items(topics) { (subject, chapters) ->
                SubjectCard(
                    subject = subject,
                    chapters = chapters,
                    progress = selectedProgress.getOrDefault(subject, 0f),
                    onProgressChange = { topic, progress ->
                        selectedProgress = selectedProgress.toMutableMap().apply {
                            put(topic, progress)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: String,
    chapters: List<Pair<String, List<String>>>,
    progress: Float,
    onProgressChange: (String, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            chapters.forEach { (chapter, topics) ->
                ChapterSection(
                    chapter = chapter,
                    topics = topics,
                    progress = progress,
                    onProgressChange = { onProgressChange(chapter, it) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChapterSection(
    chapter: String,
    topics: List<String>,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = chapter,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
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
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProgressChip(
                text = "Not Known",
                isSelected = progress == 0f,
                onClick = { onProgressChange(0f) }
            )
            ProgressChip(
                text = "Basic",
                isSelected = progress == 0.33f,
                onClick = { onProgressChange(0.33f) }
            )
            ProgressChip(
                text = "Good",
                isSelected = progress == 0.67f,
                onClick = { onProgressChange(0.67f) }
            )
            ProgressChip(
                text = "Complete",
                isSelected = progress == 1f,
                onClick = { onProgressChange(1f) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgressChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text, style = MaterialTheme.typography.bodyMedium) },
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}