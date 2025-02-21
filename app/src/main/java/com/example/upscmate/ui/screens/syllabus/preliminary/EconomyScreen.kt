package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EconomyScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Economy") },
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
            // National Income and Growth
            item {
                ChapterSection(
                    chapterName = "National Income and Growth",
                    topics = listOf(
                        "Basic Concepts" to listOf(
                            "GDP, GNP, NNP",
                            "Per Capita Income",
                            "National Income Accounting",
                            "Economic Growth vs Development"
                        ),
                        "Growth and Development" to listOf(
                            "Factors of Growth",
                            "Sustainable Development",
                            "Inclusive Growth",
                            "Development Indicators"
                        ),
                        "Planning in India" to listOf(
                            "Five Year Plans",
                            "NITI Aayog",
                            "Planning to Markets",
                            "Economic Reforms"
                        )
                    )
                )
            }

            // Money and Banking
            item {
                ChapterSection(
                    chapterName = "Money and Banking",
                    topics = listOf(
                        "Money Market" to listOf(
                            "Functions of Money",
                            "Types of Money",
                            "Money Supply",
                            "Monetary Policy"
                        ),
                        "Banking System" to listOf(
                            "RBI and Functions",
                            "Commercial Banks",
                            "Banking Reforms",
                            "Financial Inclusion"
                        ),
                        "Financial Markets" to listOf(
                            "Capital Markets",
                            "Stock Exchange",
                            "Financial Instruments",
                            "Market Regulators"
                        )
                    )
                )
            }

            // Indian Economy
            item {
                ChapterSection(
                    chapterName = "Indian Economy",
                    topics = listOf(
                        "Agriculture" to listOf(
                            "Agricultural Policy",
                            "Land Reforms",
                            "Green Revolution",
                            "Agricultural Marketing"
                        ),
                        "Industry" to listOf(
                            "Industrial Policy",
                            "MSMEs",
                            "Manufacturing Sector",
                            "Make in India"
                        ),
                        "Services Sector" to listOf(
                            "Growth of Services",
                            "IT and ITES",
                            "Infrastructure",
                            "Digital India"
                        )
                    )
                )
            }

            // External Sector
            item {
                ChapterSection(
                    chapterName = "External Sector",
                    topics = listOf(
                        "Foreign Trade" to listOf(
                            "Balance of Payments",
                            "Export-Import Policy",
                            "Foreign Exchange",
                            "Trade Agreements"
                        ),
                        "International Organizations" to listOf(
                            "WTO and India",
                            "IMF and World Bank",
                            "Regional Groups",
                            "Trade Blocs"
                        )
                    )
                )
            }

            // Current Economic Issues
            item {
                ChapterSection(
                    chapterName = "Current Economic Issues",
                    topics = listOf(
                        "Poverty and Inequality" to listOf(
                            "Poverty Measures",
                            "Poverty Alleviation",
                            "Income Inequality",
                            "Social Security"
                        ),
                        "Employment" to listOf(
                            "Employment Types",
                            "Unemployment Issues",
                            "Skill Development",
                            "Labor Reforms"
                        ),
                        "Inflation" to listOf(
                            "Types and Causes",
                            "Measurement",
                            "Control Measures",
                            "Price Policy"
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = chapterName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            topics.forEach { (topic, subtopics) ->
                TopicItem(
                    topicName = topic,
                    subtopics = subtopics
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
    subtopics: List<String>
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