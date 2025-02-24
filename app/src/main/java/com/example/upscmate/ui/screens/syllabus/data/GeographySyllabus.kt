package com.example.upscmate.ui.screens.syllabus.data

object GeographySyllabus {
    val subject = Subject(
        title = "Indian Geography",
        description = "Physical, Economic, and Human Geography of India and the World",
        sections = listOf(
            Section(
                title = "Physical Geography",
                description = "Study of physical features, climate, and natural resources",
                topics = listOf(
                    Topic(
                        title = "Physiography of India",
                        description = "Major physical features and their characteristics",
                        keyPoints = listOf(
                            "Major landforms",
                            "River systems",
                            "Geological structure",
                            "Coastal features"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "The Himalayas",
                                content = listOf(
                                    "Formation and structure",
                                    "Classification of ranges",
                                    "Importance and influence",
                                    "Major passes and peaks",
                                    "Impact on climate"
                                ),
                                concepts = listOf(
                                    "Plate tectonics",
                                    "Fold mountains",
                                    "Geological time scale",
                                    "Mountain passes"
                                ),
                                examples = listOf(
                                    "Siwalik ranges",
                                    "Kashmir Valley formation",
                                    "Major glaciers",
                                    "Important passes"
                                )
                            ),
                            Subtopic(
                                title = "Great Plains",
                                content = listOf(
                                    "Formation and characteristics",
                                    "Major divisions",
                                    "River systems",
                                    "Agricultural importance",
                                    "Population distribution"
                                ),
                                concepts = listOf(
                                    "Alluvial deposits",
                                    "River patterns",
                                    "Soil types",
                                    "Drainage systems"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Climate",
                        description = "Indian climate systems and patterns",
                        keyPoints = listOf(
                            "Monsoon mechanism",
                            "Climatic regions",
                            "Weather systems",
                            "Climate change impacts"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Indian Monsoon",
                                content = listOf(
                                    "Monsoon mechanism",
                                    "Factors affecting monsoon",
                                    "Seasonal variations",
                                    "Impact on agriculture",
                                    "Western disturbances"
                                ),
                                concepts = listOf(
                                    "ITCZ",
                                    "Jet streams",
                                    "El Nino",
                                    "La Nina"
                                ),
                                examples = listOf(
                                    "2014 monsoon failure",
                                    "Impact on Kharif crops",
                                    "Flood patterns",
                                    "Drought conditions"
                                )
                            )
                        )
                    )
                )
            ),
            Section(
                title = "Economic Geography",
                description = "Resources, industries, and economic activities",
                topics = listOf(
                    Topic(
                        title = "Natural Resources",
                        description = "Distribution and utilization of resources",
                        keyPoints = listOf(
                            "Mineral resources",
                            "Water resources",
                            "Forest resources",
                            "Energy resources"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Mineral Resources",
                                content = listOf(
                                    "Major mineral belts",
                                    "Distribution pattern",
                                    "Mining regions",
                                    "Conservation measures",
                                    "Economic importance"
                                ),
                                concepts = listOf(
                                    "Mineral formation",
                                    "Mining methods",
                                    "Mineral policy",
                                    "Sustainable mining"
                                ),
                                examples = listOf(
                                    "Coal fields of India",
                                    "Iron ore mines",
                                    "Petroleum reserves",
                                    "Rare earth elements"
                                )
                            ),
                            Subtopic(
                                title = "Water Resources",
                                content = listOf(
                                    "River systems",
                                    "Groundwater",
                                    "Water conservation",
                                    "Inter-linking projects",
                                    "Water disputes"
                                ),
                                concepts = listOf(
                                    "River basins",
                                    "Watershed management",
                                    "Water harvesting",
                                    "Drought management"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Agriculture",
                        description = "Agricultural patterns and production",
                        keyPoints = listOf(
                            "Cropping patterns",
                            "Agricultural regions",
                            "Major crops",
                            "Agricultural issues"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Major Crops",
                                content = listOf(
                                    "Food crops",
                                    "Cash crops",
                                    "Plantation crops",
                                    "Cropping patterns",
                                    "Agricultural seasons"
                                ),
                                concepts = listOf(
                                    "Crop rotation",
                                    "Mixed farming",
                                    "Intensive agriculture",
                                    "Dry farming"
                                ),
                                examples = listOf(
                                    "Rice cultivation",
                                    "Wheat belt",
                                    "Cotton regions",
                                    "Tea plantations"
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}