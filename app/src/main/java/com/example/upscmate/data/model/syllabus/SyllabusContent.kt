package com.example.upscmate.ui.screens.syllabus.data

data class Subject(
    val title: String,
    val sections: List<Section>,
    val description: String,
    val tags: List<String> = emptyList()
)

data class Section(
    val title: String,
    val topics: List<Topic>,
    val description: String
)

data class Topic(
    val id: Long = 0,  
    val title: String,
    val subtopics: List<Subtopic>,
    val description: String,
    val keyPoints: List<String> = emptyList(),
    val progress: Float = 0f  
)

data class Subtopic(
    val title: String,
    val content: List<String>,
    val concepts: List<String> = emptyList(),
    val examples: List<String> = emptyList()
)

// Example implementation for History
object HistorySyllabus {
    val subject = Subject(
        title = "Indian History",
        description = "Comprehensive coverage of Indian History from Ancient to Modern period with focus on socio-economic, cultural and political aspects",
        sections = listOf(
            // Ancient India
            Section(
                title = "Ancient India",
                description = "Period from prehistoric times to 1206 CE",
                topics = listOf(
                    Topic(
                        title = "Prehistoric Period and Indus Valley Civilization",
                        description = "Understanding the earliest civilizations and settlements in India",
                        keyPoints = listOf(
                            "Geographical factors affecting Indian History",
                            "Sources of Ancient Indian History",
                            "Stone Age cultures in India",
                            "Bronze Age civilization"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Prehistoric India",
                                content = listOf(
                                    "Paleolithic Period (Old Stone Age)",
                                    "Mesolithic Period (Middle Stone Age)",
                                    "Neolithic Period (New Stone Age)",
                                    "Chalcolithic Period (Copper Stone Age)"
                                ),
                                concepts = listOf(
                                    "Tool making techniques",
                                    "Hunter-gatherer society",
                                    "Beginning of agriculture",
                                    "Early settlements"
                                )
                            ),
                            Subtopic(
                                title = "Indus Valley Civilization",
                                content = listOf(
                                    "Origin and extent",
                                    "Town planning and architecture",
                                    "Economic and social life",
                                    "Art and culture",
                                    "Script and seals",
                                    "Religion and burial practices",
                                    "Decline theories"
                                ),
                                concepts = listOf(
                                    "Urban planning principles",
                                    "Great Bath",
                                    "Trade networks",
                                    "Social hierarchy"
                                ),
                                examples = listOf(
                                    "Mohenjodaro city layout",
                                    "Harappan seals and their significance",
                                    "Dockyard at Lothal",
                                    "Granaries of Harappa"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Vedic Period",
                        description = "Understanding the early Vedic and later Vedic periods",
                        keyPoints = listOf(
                            "Aryan debate",
                            "Vedic literature",
                            "Social and political institutions",
                            "Religious beliefs and practices"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Early Vedic Period",
                                content = listOf(
                                    "Early Vedic society and culture",
                                    "Political organization",
                                    "Economic conditions",
                                    "Religious beliefs",
                                    "Position of women"
                                ),
                                concepts = listOf(
                                    "Sabha and Samiti",
                                    "Varna system",
                                    "Tribal kingdoms",
                                    "Vedic deities"
                                )
                            ),
                            Subtopic(
                                title = "Later Vedic Period",
                                content = listOf(
                                    "Social stratification",
                                    "Political developments",
                                    "Economic changes",
                                    "Religious transformations",
                                    "Educational system"
                                ),
                                concepts = listOf(
                                    "Emergence of kingdoms",
                                    "Rise of Brahmanism",
                                    "Agricultural economy",
                                    "Social hierarchy"
                                ),
                                examples = listOf(
                                    "Emergence of Mahajanapadas",
                                    "Development of Sanskrit literature",
                                    "Evolution of caste system",
                                    "Urbanization process"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Buddhism and Jainism",
                        description = "Rise and spread of heterodox movements",
                        keyPoints = listOf(
                            "Causes for rise",
                            "Major principles",
                            "Social impact",
                            "Spread and decline"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Buddhism",
                                content = listOf(
                                    "Life of Buddha",
                                    "Main teachings",
                                    "Buddhist councils",
                                    "Schools of Buddhism",
                                    "Spread of Buddhism",
                                    "Decline in India"
                                ),
                                concepts = listOf(
                                    "Four Noble Truths",
                                    "Eightfold Path",
                                    "Concept of Nirvana",
                                    "Buddhist Sangha"
                                ),
                                examples = listOf(
                                    "Ashoka's role in spreading Buddhism",
                                    "Major Buddhist monasteries",
                                    "Buddhist art and architecture",
                                    "Impact on society and culture"
                                )
                            ),
                            Subtopic(
                                title = "Jainism",
                                content = listOf(
                                    "Life of Mahavira",
                                    "Main principles",
                                    "Jain philosophy",
                                    "Spread and influence",
                                    "Contribution to Indian culture"
                                ),
                                concepts = listOf(
                                    "Triratnas",
                                    "Anekantavada",
                                    "Syadavada",
                                    "Ahimsa"
                                ),
                                examples = listOf(
                                    "Jain councils",
                                    "Major Jain centers",
                                    "Contribution to art and architecture",
                                    "Impact on trade and commerce"
                                )
                            )
                        )
                    )
                )
            ),
            // Medieval India section will follow similar pattern
            Section(
                title = "Medieval India",
                description = "Period from 1206 CE to 1757 CE",
                topics = listOf(
                    Topic(
                        title = "Delhi Sultanate",
                        description = "Study of various dynasties of Delhi Sultanate",
                        keyPoints = listOf(
                            "Administrative system",
                            "Economic policies",
                            "Social conditions",
                            "Cultural developments"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Early Turkish Rulers",
                                content = listOf(
                                    "Establishment of Delhi Sultanate",
                                    "Slave Dynasty",
                                    "Khilji Dynasty",
                                    "Tughluq Dynasty",
                                    "Administrative innovations"
                                ),
                                concepts = listOf(
                                    "Iqta system",
                                    "Market reforms",
                                    "Military organization",
                                    "Provincial administration"
                                )
                            ),
                            Subtopic(
                                title = "Society and Culture",
                                content = listOf(
                                    "Indo-Islamic architecture",
                                    "Literature development",
                                    "Religious movements",
                                    "Art forms",
                                    "Educational institutions"
                                ),
                                concepts = listOf(
                                    "Arch and dome technology",
                                    "Persian influence",
                                    "Sufi movement",
                                    "Bhakti movement"
                                ),
                                examples = listOf(
                                    "Qutub Minar",
                                    "Alai Darwaza",
                                    "Development of Urdu",
                                    "Emergence of composite culture"
                                )
                            )
                        )
                    )
                )
            )
            // Similar sections for Modern India will follow
        )
    )
}