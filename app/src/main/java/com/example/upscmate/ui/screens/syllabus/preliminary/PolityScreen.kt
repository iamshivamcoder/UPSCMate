package com.example.upscmate.ui.screens.syllabus.preliminary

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.syllabus.ChapterSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolityScreen(
    navController: NavController
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Indian Polity") },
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
            // Constitutional Framework
            item {
                ChapterSection(
                    chapterName = "Constitutional Framework",
                    topics = listOf(
                        "Making of Constitution" to listOf(
                            "Constituent Assembly",
                            "Constitutional Development",
                            "Sources of Constitution",
                            "Basic Features"
                        ),
                        "Fundamental Rights" to listOf(
                            "Right to Equality",
                            "Right to Freedom",
                            "Right against Exploitation",
                            "Cultural & Educational Rights"
                        ),
                        "Directive Principles" to listOf(
                            "Fundamental Duties",
                            "DPSP Classification",
                            "Implementation",
                            "Relationship with FRs"
                        )
                    )
                )
            }

            // System of Government
            item {
                ChapterSection(
                    chapterName = "System of Government",
                    topics = listOf(
                        "Union Executive" to listOf(
                            "President & Vice President",
                            "Prime Minister",
                            "Council of Ministers",
                            "Cabinet Committees"
                        ),
                        "Parliament" to listOf(
                            "Lok Sabha & Rajya Sabha",
                            "Legislative Procedures",
                            "Parliamentary Committees",
                            "Parliamentary Privileges"
                        ),
                        "Judiciary" to listOf(
                            "Supreme Court",
                            "High Courts",
                            "Judicial Review",
                            "Judicial Activism"
                        )
                    )
                )
            }

            // Federal Structure
            item {
                ChapterSection(
                    chapterName = "Federal Structure",
                    topics = listOf(
                        "Centre-State Relations" to listOf(
                            "Legislative Relations",
                            "Administrative Relations",
                            "Financial Relations",
                            "Inter-State Relations"
                        ),
                        "State Government" to listOf(
                            "Governor",
                            "Chief Minister",
                            "State Legislature",
                            "High Courts"
                        ),
                        "Local Government" to listOf(
                            "73rd Amendment",
                            "74th Amendment",
                            "Panchayati Raj",
                            "Urban Local Bodies"
                        )
                    )
                )
            }

            // Constitutional Bodies
            item {
                ChapterSection(
                    chapterName = "Constitutional Bodies",
                    topics = listOf(
                        "Election Commission" to listOf(
                            "Powers & Functions",
                            "Electoral Reforms",
                            "Model Code of Conduct",
                            "Election Laws"
                        ),
                        "Other Bodies" to listOf(
                            "UPSC & SSC",
                            "CAG",
                            "Finance Commission",
                            "NITI Aayog"
                        )
                    )
                )
            }

            // Current Issues
            item {
                ChapterSection(
                    chapterName = "Current Issues",
                    topics = listOf(
                        "Governance" to listOf(
                            "Good Governance",
                            "E-Governance",
                            "Civil Services",
                            "Right to Information"
                        ),
                        "Social Justice" to listOf(
                            "Reservation Policy",
                            "Women Empowerment",
                            "Vulnerable Sections",
                            "Social Reforms"
                        )
                    )
                )
            }
        }
    }
}