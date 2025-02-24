@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Civil Services Aptitude Test (CSAT)") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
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
            items(topics) { (topic, subtopics) ->
                TopicCard(topic = topic, subtopics = subtopics)
            }
        }
    }
}

@Composable
private fun TopicCard(
    topic: String,
    subtopics: List<String>,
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
                text = topic,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            subtopics.forEach { subtopic ->
                Text(
                    text = "• $subtopic",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                )
            }
        }
    }
}