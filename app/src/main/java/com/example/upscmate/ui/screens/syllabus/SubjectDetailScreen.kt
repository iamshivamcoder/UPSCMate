package com.example.upscmate.ui.screens.syllabus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    navController: NavController,
    subjectName: String = "History"  // For sample, we're using History
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(subjectName) },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            },
            actions = {
                IconButton(onClick = { /* AI Help */ }) {
                    Icon(Icons.Default.AutoAwesome, "AI Help")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Ancient India Section
            item {
                ChapterSection(
                    chapterName = "Ancient India",
                    topics = listOf(
                        "Indus Valley Civilization" to listOf(
                            "Urban Planning",
                            "Art and Craft",
                            "Economic Activities"
                        ),
                        "Vedic Period" to listOf(
                            "Early Vedic Period",
                            "Later Vedic Period",
                            "Social Structure"
                        ),
                        "Mauryan Empire" to listOf(
                            "Rise of Magadha",
                            "Ashoka and His Dhamma",
                            "Art and Architecture"
                        )
                    ),
                    onTopicClick = { topic, subtopic -> 
                        // Navigation will be handled later
                    }
                )
            }

            // Medieval India Section
            item {
                ChapterSection(
                    chapterName = "Medieval India",
                    topics = listOf(
                        "Delhi Sultanate" to listOf(
                            "Administrative System",
                            "Art and Architecture",
                            "Socio-Economic Changes"
                        ),
                        "Mughal Empire" to listOf(
                            "Administration",
                            "Art and Culture",
                            "Decline of Mughals"
                        )
                    ),
                    onTopicClick = { topic, subtopic -> 
                        // Navigation will be handled later
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    onTopicClick: (String, String?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Chapter Header
            Text(
                text = chapterName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Topics
            topics.forEach { (topic, subtopics) ->
                TopicItem(
                    topicName = topic,
                    subtopics = subtopics,
                    onTopicClick = onTopicClick
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicItem(
    topicName: String,
    subtopics: List<String>,
    onTopicClick: (String, String?) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Topic Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Subtopics (can be expanded later)
            subtopics.forEach { subtopic ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subtopic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}