package com.example.upscmate.ui.screens.syllabus.mains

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsGSIVScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = listOf(
        "Ethics" to listOf(
            "Ethics and Human Interface",
            "Attitude and Foundational Values",
            "Emotional Intelligence",
            "Moral Thinkers and Philosophers"
        ),
        "Integrity and Aptitude" to listOf(
            "Public Service Values",
            "Administrative Ethics",
            "Probity in Governance",
            "Case Studies"
        ),
        "Human Values" to listOf(
            "Role of Family and Society",
            "Moral Values",
            "Social Influence",
            "Civil Service Values"
        ),
        "Governance Ethics" to listOf(
            "Corporate Governance",
            "Information Sharing",
            "Ethical Issues in Funding",
            "Ethical Concerns"
        ),
        "Case Studies" to listOf(
            "Administrative Case Studies",
            "Ethical Dilemmas",
            "Problem-Solving Approaches",
            "Decision Making"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("General Studies Paper IV") },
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