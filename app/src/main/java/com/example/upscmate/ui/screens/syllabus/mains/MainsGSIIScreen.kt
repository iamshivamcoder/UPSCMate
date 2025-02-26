package com.example.upscmate.ui.screens.syllabus.mains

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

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

    val expandedTopics = remember { mutableStateOf(emptySet<String>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "General Studies Paper II",
                        color = ThemeConfig.AppColors.polity
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.polity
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
            containerColor = ThemeConfig.AppColors.cardBackground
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.polity
                )
                IconButton(onClick = onClick) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = if (isExpanded) "Show less" else "Show more",
                        tint = ThemeConfig.AppColors.polity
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