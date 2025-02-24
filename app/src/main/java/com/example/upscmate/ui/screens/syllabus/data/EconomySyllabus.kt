package com.example.upscmate.ui.screens.syllabus.data

object EconomySyllabus {
    val subject = Subject(
        title = "Indian Economy",
        description = "Comprehensive coverage of Indian Economy including development, policies, sectors and current issues",
        sections = listOf(
            Section(
                title = "Economic Development",
                description = "Understanding the Indian economic growth story and development indicators",
                topics = listOf(
                    Topic(
                        title = "Economic Growth and Development",
                        description = "Overview of India's economic journey and key indicators",
                        keyPoints = listOf(
                            "GDP and its components",
                            "National Income concepts",
                            "Economic reforms",
                            "Development indicators"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Growth Indicators",
                                content = listOf(
                                    "GDP measurement and components",
                                    "GNP, NNP, NDP concepts",
                                    "Per capita income trends",
                                    "Sectoral contribution to GDP",
                                    "Growth rate analysis"
                                ),
                                concepts = listOf(
                                    "Factor cost vs Market price",
                                    "Real vs Nominal GDP",
                                    "Base year calculations",
                                    "Output gap"
                                ),
                                examples = listOf(
                                    "GDP calculation method",
                                    "Sector-wise growth rates",
                                    "Impact of COVID on GDP",
                                    "Services sector dominance"
                                )
                            ),
                            Subtopic(
                                title = "Development Indicators",
                                content = listOf(
                                    "Human Development Index",
                                    "Poverty measurements",
                                    "Income inequality",
                                    "Quality of life indicators",
                                    "Sustainable development goals"
                                ),
                                concepts = listOf(
                                    "Multidimensional poverty",
                                    "Gini coefficient",
                                    "Social progress index",
                                    "Gender development index"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Economic Reforms",
                        description = "Major economic reforms and their impact",
                        keyPoints = listOf(
                            "1991 reforms",
                            "Liberalization",
                            "Privatization",
                            "Globalization"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Pre-Reform Period",
                                content = listOf(
                                    "License Raj",
                                    "Public sector dominance",
                                    "Import substitution",
                                    "Balance of payments crisis"
                                ),
                                concepts = listOf(
                                    "Mixed economy",
                                    "Five-year plans",
                                    "Industrial policy",
                                    "Trade restrictions"
                                )
                            ),
                            Subtopic(
                                title = "Post-Reform Changes",
                                content = listOf(
                                    "Industrial delicensing",
                                    "Financial sector reforms",
                                    "Trade liberalization",
                                    "FDI policy changes",
                                    "Disinvestment"
                                ),
                                concepts = listOf(
                                    "Deregulation",
                                    "Market mechanism",
                                    "Competition policy",
                                    "Foreign investment"
                                ),
                                examples = listOf(
                                    "Banking sector reforms",
                                    "Telecom sector growth",
                                    "IT industry development",
                                    "Insurance sector opening"
                                )
                            )
                        )
                    )
                )
            ),
            Section(
                title = "Sectors of Economy",
                description = "Detailed study of various economic sectors",
                topics = listOf(
                    Topic(
                        title = "Agriculture Sector",
                        description = "Indian agriculture, challenges and reforms",
                        keyPoints = listOf(
                            "Agricultural productivity",
                            "Green revolution",
                            "Farm subsidies",
                            "Agricultural marketing"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Agricultural Production",
                                content = listOf(
                                    "Cropping patterns",
                                    "Irrigation systems",
                                    "Land reforms",
                                    "Agricultural inputs",
                                    "Technology in agriculture"
                                ),
                                concepts = listOf(
                                    "MSP mechanism",
                                    "Food security",
                                    "Contract farming",
                                    "Sustainable agriculture"
                                ),
                                examples = listOf(
                                    "e-NAM implementation",
                                    "PM-KISAN scheme",
                                    "Farm laws debate",
                                    "Organic farming initiatives"
                                )
                            ),
                            Subtopic(
                                title = "Agricultural Finance",
                                content = listOf(
                                    "Rural credit",
                                    "Agricultural insurance",
                                    "Cooperative movement",
                                    "Microfinance",
                                    "Farm loan waivers"
                                ),
                                concepts = listOf(
                                    "Priority sector lending",
                                    "Kisan Credit Card",
                                    "NABARD functions",
                                    "Rural banking"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Industrial Sector",
                        description = "Industrial development, policies and challenges",
                        keyPoints = listOf(
                            "Industrial policy",
                            "MSME sector",
                            "Manufacturing growth",
                            "Make in India"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Manufacturing Sector",
                                content = listOf(
                                    "Industrial clusters",
                                    "SEZs and industrial corridors",
                                    "Ease of doing business",
                                    "Labor reforms",
                                    "Industry 4.0"
                                ),
                                concepts = listOf(
                                    "Production linked incentives",
                                    "Industrial corridors",
                                    "Smart manufacturing",
                                    "Logistics infrastructure"
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}