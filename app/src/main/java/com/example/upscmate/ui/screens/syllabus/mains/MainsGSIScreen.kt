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
import com.example.upscmate.ui.components.syllabus.ChapterSection
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsGSIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "General Studies Paper I",
                        color = ThemeConfig.AppColors.practice
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.practice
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
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)  // Increased spacing
        ) {
            item {
                ChapterSection(
                    chapterName = "Indian Heritage and Culture",
                    topics = listOf(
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
                    )
                )
            }

            item {
                ChapterSection(
                    chapterName = "Modern Indian History",
                    topics = listOf(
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
                    )
                )
            }

            item {
                ChapterSection(
                    chapterName = "World History",
                    topics = listOf(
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
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = chapterName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ThemeConfig.AppColors.practice
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        topics.forEach { (chapter, topics) ->
            Column(modifier = modifier.fillMaxWidth()) {
                Text(
                    text = chapter,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = ThemeConfig.AppColors.practice.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                topics.forEach { topic ->
                    TopicItem(
                        topic = topic
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopicItem(
    topic: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Topic title with more emphasis
        Text(
            text = topic,
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.textPrimary,
            fontWeight = FontWeight.Medium
        )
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