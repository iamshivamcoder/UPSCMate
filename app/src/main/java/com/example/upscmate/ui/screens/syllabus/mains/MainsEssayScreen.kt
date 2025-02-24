package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.ProgressCard
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainsEssayScreen(
    navController: NavController
) {
    val essayTopics = remember {
        listOf(
            "Ethics" to listOf(
                "Moral Philosophy and Contemporary Issues",
                "Ethics in Public Administration",
                "Social Justice and Human Rights"
            ),
            "Society" to listOf(
                "Social Change and Development",
                "Urbanization and Challenges",
                "Gender and Social Issues"
            ),
            "Governance" to listOf(
                "Good Governance",
                "Role of Civil Services",
                "Democracy and Citizenship"
            ),
            "International Relations" to listOf(
                "Global Politics and India",
                "International Organizations",
                "Contemporary World Affairs"
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("UPSC Mains Essay") },
            navigationIcon = {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Essay Paper Guidelines",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "• Two essays to be written (1000-1200 words each)",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "• Total marks: 250 (125 marks per essay)",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "• Time allowed: 3 hours",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "• Choice given between different topics",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            items(essayTopics) { (category, topics) ->
                EssayTopicSection(
                    title = category,
                    topics = topics,
                    onTopicClick = { /* Navigate to topic detail */ }
                )
            }
        }
    }
}

@Composable
private fun EssayTopicSection(
    title: String,
    topics: List<String>,
    onTopicClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                topics.forEach { topic ->
                    ProgressCard(
                        title = topic,
                        subtitle = "Click to view details",
                        progress = 0.0f,
                        color = ThemeConfig.AppColors.writing,
                        onClick = { onTopicClick(topic) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}