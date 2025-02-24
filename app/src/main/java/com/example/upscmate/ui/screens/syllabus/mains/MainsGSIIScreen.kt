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
fun MainsGSIIScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val topics = listOf(
        "Indian Constitution" to listOf(
            "Historical Underpinnings",
            "Features and Significant Provisions",
            "Amendments",
            "Structure and Functions"
        ),
        "Governance" to listOf(
            "Mechanisms and Laws",
            "Institutions and Bodies",
            "Development Processes",
            "Government Policies"
        ),
        "Social Justice" to listOf(
            "Welfare Schemes",
            "Development Initiatives",
            "Health and Education",
            "Vulnerable Sections"
        ),
        "International Relations" to listOf(
            "India and its Neighbors",
            "Bilateral Relations",
            "International Organizations",
            "Global Groupings"
        ),
        "NGOs and Civil Society" to listOf(
            "Role and Functions",
            "Self-Help Groups",
            "Pressure Groups",
            "Democratic Participation"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("General Studies Paper II") },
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