@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun CSATScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = listOf(
        "Comprehension" to listOf(
            "Reading Comprehension",
            "Interpersonal Skills",
            "Communication Skills",
            "Logical Reasoning"
        ),
        "Analytical Ability" to listOf(
            "Data Interpretation",
            "Problem Solving",
            "Decision Making",
            "Basic Numeracy"
        ),
        "Mental Ability" to listOf(
            "Basic Arithmetic",
            "Logical Reasoning",
            "Data Analysis",
            "Basic English Language"
        ),
        "General Mental Ability" to listOf(
            "Interpersonal Skills",
            "Communication Skills",
            "Logical Analysis",
            "Decision Making"
        ),
        "Mathematics" to listOf(
            "Basic Numeracy",
            "Data Interpretation",
            "Graphs and Tables",
            "Quantitative Analysis"
        )
    )

    // Track which topics are expanded
    val expandedTopics = remember { mutableStateOf(emptySet<String>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Civil Services Aptitude Test (CSAT)",
                        color = ThemeConfig.AppColors.study
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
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
            items(topics) { (topic, subtopics) ->
                val isExpanded = expandedTopics.value.contains(topic)
                
                TopicCard(
                    topic = topic,
                    subtopics = subtopics,
                    isExpanded = isExpanded,
                    onClick = { 
                        expandedTopics.value = if (isExpanded) {
                            expandedTopics.value - topic
                        } else {
                            expandedTopics.value + topic
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TopicCard(
    topic: String,
    subtopics: List<String>,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.cardBackground,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = topic,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.study
                )
                IconButton(onClick = onClick) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = if (isExpanded) "Show less" else "Show more",
                        tint = ThemeConfig.AppColors.study
                    )
                }
            }
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Column {
                    subtopics.forEach { subtopic ->
                        Text(
                            text = "• $subtopic",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}