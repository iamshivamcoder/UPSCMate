package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.ProgressSelectorRow
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

// Topics data structure moved outside composable
private val psychologyTopics = listOf(
    "Psychological Measurement" to listOf(
        "Intelligence and Aptitude Testing",
        "Interest and Values Measurement",
        "Personality Assessment: Projective Tests, Self-Report Measures",
        "Test Construction and Standardization",
        "Achievement and Diagnostic Testing"
    ),
    "Therapeutic Approaches" to listOf(
        "Psychodynamic Therapies",
        "Behavior Therapy",
        "Client-Centered Therapy",
        "Cognitive Therapy",
        "Transpersonal Psychology and Therapy",
        "Gestalt Therapy",
        "Group Therapies"
    ),
    "Issues in Contemporary Psychology" to listOf(
        "Psychological Consequences of Recent Technological Growth",
        "Human-Computer Interface: Cognitive Engineering",
        "Military Psychology: Combat Behavior, Soldier Adjustment",
        "Effect of Television on Behavior",
        "Psychology and Economic Development",
        "Gender Issues",
        "Clinical Health Psychology"
    ),
    "Community Psychology" to listOf(
        "Community Mental Health Movement",
        "Role of Psychologists in Social Change",
        "Use of Small Groups in Social Action",
        "Arousing Community Consciousness",
        "Effective Strategies for Social Change",
        "Women and Mental Health"
    ),
    "Rehabilitation Psychology" to listOf(
        "Rehabilitation of Physically Challenged Individuals",
        "Rehabilitation of Mentally Challenged Individuals",
        "Rehabilitation of HIV/AIDS Victims",
        "Rehabilitation of Drug/Alcohol Addicts",
        "Rehabilitation of Juvenile Delinquents",
        "Rehabilitation of Criminal Offenders"
    ),
    "Organizational Behavior" to listOf(
        "Personnel Selection and Training",
        "Work Motivation and Job Satisfaction",
        "Leadership and Participatory Management",
        "Advertising and Marketing",
        "Organizational Climate and Development",
        "Organizational Effectiveness"
    ),
    "Application of Psychology in Other Fields" to listOf(
        "Sports Psychology",
        "Media Psychology",
        "Aviation Psychology",
        "Space Psychology",
        "Forensic Psychology",
        "Political Psychology"
    )
)

// Psychology Paper II Topics with official UPSC syllabus
private val psychologyPaperIITopics = listOf(
    "Assessment in Psychology" to listOf(
        "Assessment of Cognitive Functions",
        "Assessment of Intelligence: WAIS, WISC, Bhatia's Battery",
        "Assessment of Personality: MMPI, 16PF, Rorschach, TAT, and other Projective Tests",
        "Assessment of Stress, Anxiety, Depression",
        "Testing for Special Abilities/Aptitudes",
        "Computer-based Testing and Applications",
        "Ethical Issues in Psychological Assessment",
        "Standards of Test Construction & Adaptation",
        "Recent Trends in Assessment and Testing"
    ),
    "Issues in Psychological Well Being" to listOf(
        "Concept of Mental Health and Well-being",
        "Preventive and Promotive Mental Health Strategies",
        "Life Style Related Health Issues",
        "Happiness and Well-being",
        "Community Mental Health and NGOs",
        "Women's Mental Health Issues",
        "Mental Health Awareness and Literacy",
        "Mental Health Policies and Programs in India",
        "Mental Health Care Act and Rights"
    ),
    "Therapeutic Approaches and Counselling" to listOf(
        "Psychodynamic Approach to Therapy",
        "Behavior Therapy and Modification Techniques",
        "Client-Centered and Humanistic Therapies",
        "Cognitive Therapy and CBT Applications",
        "Indian Approaches to Therapy and Counselling",
        "Process and Stages of Counselling",
        "Skills and Qualities of a Counsellor",
        "Types of Counselling: Individual and Group",
        "Ethics in Counselling and Therapy",
        "Current Trends in Psychotherapy"
    ),
    "Work Psychology and Organizational Behavior" to listOf(
        "Personnel Selection and Training",
        "Theories of Work Motivation",
        "Leadership Theories and Styles",
        "Organizational Communication",
        "Organizational Culture and Climate",
        "Power and Politics in Organizations",
        "Job Satisfaction and Work Commitment",
        "Stress Management in Organizations",
        "Employee Engagement and Well-being",
        "Virtual Organizations and Remote Work"
    ),
    "Application of Psychology to Disadvantaged Groups" to listOf(
        "Psychology of the Differently Abled",
        "Rehabilitation of the Differently Abled",
        "Psychology of Poverty and Deprivation",
        "Discrimination and Social Justice",
        "Psychology of Gender",
        "Psychology of Scheduled Castes and Tribes",
        "Psychology of Minorities and Social Integration",
        "Government Policies and Programs",
        "NGO Initiatives and Community Programs",
        "Rights and Advocacy"
    ),
    "Psychological Problems of Social Integration" to listOf(
        "Psychology of Prejudice and Discrimination",
        "Intergroup Conflict and Resolution",
        "Social Identity and Integration",
        "Migration and Acculturation",
        "Psychology of Marginalized Groups",
        "Cultural Diversity and Integration",
        "Social Cohesion and National Integration",
        "Technology and Social Connection",
        "Community Building and Social Capital",
        "Role of Education in Integration"
    ),
    "Communication and Media" to listOf(
        "Human Communication Process",
        "Verbal and Non-verbal Communication",
        "Mass Media and Human Behavior",
        "Social Media Psychology",
        "Media Influence on Attitudes and Values",
        "Impact of Technology on Relationships",
        "Digital Addiction and Well-being",
        "Media Literacy and Critical Thinking",
        "Advertising Psychology",
        "Pro-social Media Content"
    ),
    "Psychology and Technology" to listOf(
        "Impact of Technology on Human Behavior",
        "Cyber Psychology and Virtual Reality",
        "Artificial Intelligence and Psychology",
        "Human-Computer Interaction",
        "Digital Mental Health Interventions",
        "Online Counselling and Therapy",
        "Technology Addiction and Management",
        "Future of Psychology in Digital Age",
        "Ethics in Technology Use",
        "Digital Well-being"
    ),
    "Application in Educational Field" to listOf(
        "Psychology of Teaching and Learning",
        "Individual Differences in Learning",
        "Learning Disabilities and Interventions",
        "Guidance and Career Counselling",
        "Student Mental Health and Well-being",
        "Classroom Management",
        "Educational Technology and Learning",
        "Assessment in Education",
        "Teacher Effectiveness and Development",
        "Inclusive Education"
    )
)

// Add subject list at the top with other data structures
private val optionalSubjects = listOf(
    "Psychology"
    // Note: Other subjects' Paper II content to be added later
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalPaperIIScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    var selectedSubject by remember { mutableStateOf("Psychology") }
    val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
    var topicProgressMap by remember { mutableStateOf(mutableMapOf<String, String>()) }
    val uiState by viewModel.uiState.collectAsState()

    // Fetch data for Psychology Paper II
    LaunchedEffect(Unit) {
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.BOTH))
        viewModel.onEvent(SyllabusEvent.SelectSubject(9L)) // Psychology Paper II has ID 9
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Optional Paper II",
                        color = ThemeConfig.AppColors.focus
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Error: ${uiState.error}")
            }
        } else {
            if (selectedSubject == "Psychology") {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Assessments in Psychology
                    item {
                        ChapterSection(
                            chapterName = "Assessments in Psychology",
                            topics = listOf(
                                "Assessment Methods" to listOf(
                                    "Intelligence and Aptitude Testing",
                                    "Personality Assessment",
                                    "Test Construction",
                                    "Standardization Procedures"
                                ),
                                "Special Applications" to listOf(
                                    "Clinical Assessment",
                                    "Educational Testing",
                                    "Organizational Assessment",
                                    "Cross-Cultural Testing"
                                )
                            ),
                            topicProgressMap = topicProgressMap,
                            onProgressChange = { subtopic, progress ->
                                topicProgressMap = topicProgressMap.toMutableMap().apply {
                                    this[subtopic] = progress
                                }
                                
                                // Convert string progress to float
                                val progressFloat = when(progress) {
                                    "0%" -> 0f
                                    "25%" -> 0.25f
                                    "50%" -> 0.5f
                                    "75%" -> 0.75f
                                    "100%" -> 1f
                                    else -> 0f
                                }
                                
                                // Update in database
                                viewModel.updateTopicProgressByName(subtopic, progressFloat)
                            },
                            progressOptions = progressOptions
                        )
                    }

                    // Therapeutic Approaches and Counselling
                    item {
                        ChapterSection(
                            chapterName = "Therapeutic Approaches and Counselling",
                            topics = listOf(
                                "Therapeutic Methods" to listOf(
                                    "Psychodynamic Therapy",
                                    "Cognitive Behavioral Therapy",
                                    "Humanistic Approaches",
                                    "Group Therapy"
                                ),
                                "Clinical Issues" to listOf(
                                    "Mental Health Assessment",
                                    "Diagnostic Procedures",
                                    "Treatment Planning",
                                    "Therapeutic Alliance"
                                )
                            ),
                            topicProgressMap = topicProgressMap,
                            onProgressChange = { subtopic, progress ->
                                topicProgressMap = topicProgressMap.toMutableMap().apply {
                                    this[subtopic] = progress
                                }
                                
                                // Convert string progress to float
                                val progressFloat = when(progress) {
                                    "0%" -> 0f
                                    "25%" -> 0.25f
                                    "50%" -> 0.5f
                                    "75%" -> 0.75f
                                    "100%" -> 1f
                                    else -> 0f
                                }
                                
                                // Update in database
                                viewModel.updateTopicProgressByName(subtopic, progressFloat)
                            },
                            progressOptions = progressOptions
                        )
                    }

                    // Contemporary Psychology
                    item {
                        ChapterSection(
                            chapterName = "Contemporary Psychology",
                            topics = listOf(
                                "Modern Issues" to listOf(
                                    "Technology and Behavior",
                                    "Cultural Psychology",
                                    "Environmental Psychology",
                                    "Health Psychology"
                                ),
                                "Applied Fields" to listOf(
                                    "Sports Psychology",
                                    "Forensic Psychology",
                                    "Military Psychology",
                                    "Media Psychology"
                                )
                            ),
                            topicProgressMap = topicProgressMap,
                            onProgressChange = { subtopic, progress ->
                                topicProgressMap = topicProgressMap.toMutableMap().apply {
                                    this[subtopic] = progress
                                }
                                
                                // Convert string progress to float
                                val progressFloat = when(progress) {
                                    "0%" -> 0f
                                    "25%" -> 0.25f
                                    "50%" -> 0.5f
                                    "75%" -> 0.75f
                                    "100%" -> 1f
                                    else -> 0f
                                }
                                
                                // Update in database
                                viewModel.updateTopicProgressByName(subtopic, progressFloat)
                            },
                            progressOptions = progressOptions
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubjectCard(
    subject: String,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardColors = CardDefaults.cardColors(
        containerColor = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    )
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = cardColors
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSelect)
                .padding(16.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PsychologyPaperIIContent(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
    var topicProgressMap by remember { mutableStateOf(mutableMapOf<String, String>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Psychology Paper II",
                        color = ThemeConfig.AppColors.study
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.study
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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Psychological Testing
            item {
                ChapterSection(
                    chapterName = "Psychological Testing",
                    topics = listOf(
                        "Assessment Methods" to listOf(
                            "Intelligence and Aptitude Testing",
                            "Personality Assessment",
                            "Test Construction",
                            "Standardization Procedures"
                        ),
                        "Special Applications" to listOf(
                            "Clinical Assessment",
                            "Educational Testing",
                            "Organizational Assessment",
                            "Cross-Cultural Testing"
                        )
                    ),
                    topicProgressMap = topicProgressMap,
                    onProgressChange = { subtopic, progress ->
                        topicProgressMap = topicProgressMap.toMutableMap().apply {
                            this[subtopic] = progress
                        }
                    },
                    progressOptions = progressOptions
                )
            }

            // Clinical Applications
            item {
                ChapterSection(
                    chapterName = "Clinical Applications",
                    topics = listOf(
                        "Therapeutic Methods" to listOf(
                            "Psychodynamic Therapy",
                            "Cognitive Behavioral Therapy",
                            "Humanistic Approaches",
                            "Group Therapy"
                        ),
                        "Clinical Issues" to listOf(
                            "Mental Health Assessment",
                            "Diagnostic Procedures",
                            "Treatment Planning",
                            "Therapeutic Alliance"
                        )
                    ),
                    topicProgressMap = topicProgressMap,
                    onProgressChange = { subtopic, progress ->
                        topicProgressMap = topicProgressMap.toMutableMap().apply {
                            this[subtopic] = progress
                        }
                    },
                    progressOptions = progressOptions
                )
            }

            // Contemporary Psychology
            item {
                ChapterSection(
                    chapterName = "Contemporary Psychology",
                    topics = listOf(
                        "Modern Issues" to listOf(
                            "Technology and Behavior",
                            "Cultural Psychology",
                            "Environmental Psychology",
                            "Health Psychology"
                        ),
                        "Applied Fields" to listOf(
                            "Sports Psychology",
                            "Forensic Psychology",
                            "Military Psychology",
                            "Media Psychology"
                        )
                    ),
                    topicProgressMap = topicProgressMap,
                    onProgressChange = { subtopic, progress ->
                        topicProgressMap = topicProgressMap.toMutableMap().apply {
                            this[subtopic] = progress
                        }
                    },
                    progressOptions = progressOptions
                )
            }

            // Community and Social Applications
            item {
                ChapterSection(
                    chapterName = "Community and Social Applications",
                    topics = listOf(
                        "Community Psychology" to listOf(
                            "Mental Health Programs",
                            "Social Intervention",
                            "Community Development",
                            "Preventive Programs"
                        ),
                        "Social Issues" to listOf(
                            "Group Dynamics",
                            "Social Change",
                            "Leadership",
                            "Conflict Resolution"
                        )
                    ),
                    topicProgressMap = topicProgressMap,
                    onProgressChange = { subtopic, progress ->
                        topicProgressMap = topicProgressMap.toMutableMap().apply {
                            this[subtopic] = progress
                        }
                    },
                    progressOptions = progressOptions
                )
            }

            // Professional Psychology
            item {
                ChapterSection(
                    chapterName = "Professional Psychology",
                    topics = listOf(
                        "Organizational Applications" to listOf(
                            "Personnel Selection",
                            "Training and Development",
                            "Performance Management",
                            "Organizational Culture"
                        ),
                        "Professional Issues" to listOf(
                            "Ethical Standards",
                            "Professional Development",
                            "Research Methods",
                            "Evidence-Based Practice"
                        )
                    ),
                    topicProgressMap = topicProgressMap,
                    onProgressChange = { subtopic, progress ->
                        topicProgressMap = topicProgressMap.toMutableMap().apply {
                            this[subtopic] = progress
                        }
                    },
                    progressOptions = progressOptions
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    topicProgressMap: Map<String, String>,
    onProgressChange: (String, String) -> Unit,
    progressOptions: List<String>,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = ThemeConfig.AppColors.cardBackground
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = chapterName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study,
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            HorizontalDivider(
                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            topics.forEach { (topic, subtopics) ->
                Text(
                    text = topic,
                    style = MaterialTheme.typography.titleMedium,
                    color = ThemeConfig.AppColors.textPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                subtopics.forEach { subtopic ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = subtopic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ThemeConfig.AppColors.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        ProgressSelectorRow(
                            options = progressOptions,
                            selectedOption = topicProgressMap[subtopic] ?: progressOptions[0],
                            onOptionSelected = { progress -> onProgressChange(subtopic, progress) }
                        )
                    }
                }
                
                if (topic != topics.last().first) {
                    HorizontalDivider(
                        color = ThemeConfig.AppColors.border.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EnhancedTopicItemPaperII(
    topic: String,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Topic title with more emphasis
        Text(
            text = topic,
            style = MaterialTheme.typography.titleMedium,
            color = ThemeConfig.AppColors.textPrimary,
            fontWeight = FontWeight.Medium
        )
        
        // Enhanced progress selector
        val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
        val progressIndex = (progress * 4).toInt().coerceIn(0, 4) // Convert 0.0-1.0 to 0-4 index
        val selectedOption = progressOptions[progressIndex]
        
        ProgressSelectorRow(
            options = progressOptions,
            selectedOption = selectedOption,
            onOptionSelected = { selected -> 
                val newIndex = progressOptions.indexOf(selected)
                onProgressChange(newIndex / 4f) // Convert 0-4 index to 0.0-1.0
            },
            color = ThemeConfig.AppColors.focus
        )
    }
}

@Composable
private fun EnhancedTopicProgressSection(
    progress: Float,
    onProgressChange: (Float) -> Unit
) {
    val progressOptions = listOf("0%", "25%", "50%", "75%", "100%")
    val progressIndex = (progress * 4).toInt().coerceIn(0, 4) // Convert 0.0-1.0 to 0-4 index
    val selectedOption = progressOptions[progressIndex]
    
    ProgressSelectorRow(
        options = progressOptions,
        selectedOption = selectedOption,
        onOptionSelected = { selected -> 
            val newIndex = progressOptions.indexOf(selected)
            onProgressChange(newIndex / 4f) // Convert 0-4 index to 0.0-1.0
        },
        color = ThemeConfig.AppColors.focus
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProgressChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    color: androidx.compose.ui.graphics.Color
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { 
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) color else ThemeConfig.AppColors.textSecondary
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = color.copy(alpha = 0.15f),
            selectedLabelColor = color
        ),
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}