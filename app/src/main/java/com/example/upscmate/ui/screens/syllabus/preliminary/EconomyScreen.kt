package com.example.upscmate.ui.screens.syllabus.preliminary

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@Composable
fun EconomyScreen(
    navController: NavController,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    // Define the Economy sections 
    val economySections = listOf(
        SectionData(
            title = "National Income and Growth",
            topics = listOf(
                TopicData(
                    title = "Basic Concepts",
                    subtopics = listOf(
                        "GDP, GNP, NNP",
                        "Per Capita Income",
                        "National Income Accounting",
                        "Economic Growth vs Development"
                    )
                ),
                TopicData(
                    title = "Growth and Development",
                    subtopics = listOf(
                        "Factors of Growth",
                        "Sustainable Development",
                        "Inclusive Growth",
                        "Development Indicators"
                    )
                ),
                TopicData(
                    title = "Planning in India",
                    subtopics = listOf(
                        "Five Year Plans",
                        "NITI Aayog",
                        "Planning to Markets",
                        "Economic Reforms"
                    )
                )
            )
        ),
        SectionData(
            title = "Money and Banking",
            topics = listOf(
                TopicData(
                    title = "Money Market",
                    subtopics = listOf(
                        "Functions of Money",
                        "Types of Money",
                        "Money Supply",
                        "Monetary Policy"
                    )
                ),
                TopicData(
                    title = "Banking System",
                    subtopics = listOf(
                        "RBI and Functions",
                        "Commercial Banks",
                        "Banking Reforms",
                        "Financial Inclusion"
                    )
                ),
                TopicData(
                    title = "Financial Markets",
                    subtopics = listOf(
                        "Capital Markets",
                        "Stock Exchange",
                        "Financial Instruments",
                        "Market Regulators"
                    )
                )
            )
        ),
        SectionData(
            title = "Indian Economy",
            topics = listOf(
                TopicData(
                    title = "Agriculture",
                    subtopics = listOf(
                        "Agricultural Policy",
                        "Land Reforms",
                        "Green Revolution",
                        "Agricultural Marketing"
                    )
                ),
                TopicData(
                    title = "Industry",
                    subtopics = listOf(
                        "Industrial Policy",
                        "MSMEs",
                        "Manufacturing Sector",
                        "Make in India"
                    )
                ),
                TopicData(
                    title = "Services Sector",
                    subtopics = listOf(
                        "Growth of Services",
                        "IT and ITES",
                        "Infrastructure",
                        "Digital India"
                    )
                )
            )
        ),
        SectionData(
            title = "External Sector",
            topics = listOf(
                TopicData(
                    title = "Foreign Trade",
                    subtopics = listOf(
                        "Balance of Payments",
                        "Export-Import Policy",
                        "Foreign Exchange",
                        "Trade Agreements"
                    )
                ),
                TopicData(
                    title = "International Organizations",
                    subtopics = listOf(
                        "WTO and India",
                        "IMF and World Bank",
                        "Regional Groups",
                        "Trade Blocs"
                    )
                )
            )
        ),
        SectionData(
            title = "Current Economic Issues",
            topics = listOf(
                TopicData(
                    title = "Poverty and Inequality",
                    subtopics = listOf(
                        "Poverty Measures",
                        "Poverty Alleviation",
                        "Income Inequality",
                        "Social Security"
                    )
                ),
                TopicData(
                    title = "Employment",
                    subtopics = listOf(
                        "Employment Types",
                        "Unemployment Issues",
                        "Skill Development",
                        "Labor Reforms"
                    )
                ),
                TopicData(
                    title = "Inflation",
                    subtopics = listOf(
                        "Types and Causes",
                        "Measurement",
                        "Control Measures",
                        "Price Policy"
                    )
                )
            )
        )
    )

    // Use the generic subject screen
    GenericSubjectScreen(
        navController = navController,
        title = "Economy",
        subjectId = 2L, // Economy is subject ID 2
        sections = economySections,
        viewModel = viewModel
    )
}