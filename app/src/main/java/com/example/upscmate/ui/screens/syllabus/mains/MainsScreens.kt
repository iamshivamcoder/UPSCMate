package com.example.upscmate.ui.screens.syllabus.mains

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusTopBar
import com.example.upscmate.ui.screens.syllabus.common.GenericSubjectScreen
import com.example.upscmate.ui.screens.syllabus.common.SectionData
import com.example.upscmate.ui.screens.syllabus.common.TopicData
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel

@Composable
fun MainsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val papers = listOf(
        "General Studies Paper I" to "Indian Heritage, Culture, History & Geography",
        "General Studies Paper II" to "Governance, Constitution & International Relations",
        "General Studies Paper III" to "Economy, Science & Technology, Environment",
        "General Studies Paper IV" to "Ethics, Integrity & Aptitude",
        "Essay Paper" to "Current Issues & General Essays"
    )

    val uiState by viewModel.uiState.collectAsState()
    
    // Use remember to track initialization state
    val hasInitialized = remember { mutableStateOf(false) }

    // Only trigger initialization once
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.RefreshTopics)
            }
            hasInitialized.value = true
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SyllabusTopBar(
            title = "UPSC Mains",
            navController = navController
        )

        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
                }
            }
            !uiState.error.isNullOrBlank() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Error: ${uiState.error}")
                    Button(
                        onClick = { 
                            viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                        }
                    ) {
                        Text("Initialize Syllabus")
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(papers.size) { index ->
                        val (title, subtitle) = papers[index]
                        
                        // Find subject ID for correct navigation
                        val subjectId = when(title) {
                            "General Studies Paper I" -> 11L
                            "General Studies Paper II" -> 12L 
                            "General Studies Paper III" -> 13L
                            "General Studies Paper IV" -> 14L
                            "Essay Paper" -> 15L
                            else -> null
                        }
                        
                        SyllabusCard(
                            title = title,
                            subtitle = subtitle,
                            onClick = {
                                when (title) {
                                    "General Studies Paper I" -> navController.navigate("syllabus/mains/gs1")
                                    "General Studies Paper II" -> navController.navigate("syllabus/mains/gs2")
                                    "General Studies Paper III" -> navController.navigate("syllabus/mains/gs3")
                                    "General Studies Paper IV" -> navController.navigate("syllabus/mains/gs4")
                                    "Essay Paper" -> navController.navigate("syllabus/mains/essay")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainsGSIScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    // Combine initialization into a single LaunchedEffect
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
            viewModel.onEvent(SyllabusEvent.SelectSubject(11L))  
            hasInitialized.value = true
        }
    }

    // Content section
    when {
        uiState.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
            }
        }
        !uiState.error.isNullOrBlank() -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Error: ${uiState.error}")
                Button(onClick = { 
                    viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                }) {
                    Text("Initialize Syllabus")
                }
            }
        }
        uiState.topics.isEmpty() -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Initializing syllabus...")
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
        else -> {
            val sections = remember(uiState.topics) {
                android.util.Log.d("MainsGSIScreen", "Processing ${uiState.topics.size} topics into sections")
                uiState.topics.groupBy { topic ->
                    when {
                        topic.topic.name.contains("Heritage") || topic.topic.name.contains("Culture") -> "Indian Heritage and Culture"
                        topic.topic.name.contains("History") -> "Modern Indian History"
                        topic.topic.name.contains("World") -> "World History"
                        topic.topic.name.contains("Geography") -> "Indian and World Geography"
                        topic.topic.name.contains("Society") -> "Indian Society"
                        else -> "Other Topics"
                    }
                }.map { (sectionTitle, topics) ->
                    android.util.Log.d("MainsGSIScreen", "Section '$sectionTitle' has ${topics.size} topics")
                    SectionData(
                        title = sectionTitle,
                        topics = topics.map { topicWithProgress ->
                            TopicData(
                                title = topicWithProgress.topic.name,
                                subtopics = (topicWithProgress.topic.description ?: "")
                                    .split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() },
                                topicId = topicWithProgress.topic.id
                            )
                        }
                    )
                }
            }

            android.util.Log.d("MainsGSIScreen", "Rendering screen with ${sections.size} sections")

            GenericSubjectScreen(
                navController = navController,
                title = "General Studies Paper I",
                subjectId = 11L,
                sections = sections,
                viewModel = viewModel,
                modifier = modifier
            )
        }
    }
}

@Composable
fun MainsGSIIScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
            viewModel.onEvent(SyllabusEvent.SelectSubject(12L))  
            hasInitialized.value = true
        }
    }

    if (uiState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
        }
        return
    }

    if (!uiState.error.isNullOrBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Error: ${uiState.error}")
            Button(onClick = { 
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }) {
                Text("Initialize Syllabus")
            }
        }
        return
    }
    
    if (uiState.topics.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Initializing syllabus...")
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
        return
    }
    
    val sections = remember(uiState.topics) {
        android.util.Log.d("MainsGSIIScreen", "Processing ${uiState.topics.size} topics into sections")
        uiState.topics.groupBy { topic ->
            when {
                topic.topic.name.contains("Constitution") -> "Indian Constitution"
                topic.topic.name.contains("Governance") -> "Governance"
                topic.topic.name.contains("Social") -> "Social Justice"
                topic.topic.name.contains("International") -> "International Relations"
                else -> "Other Topics"
            }
        }.map { (sectionTitle, topics) ->
            android.util.Log.d("MainsGSIIScreen", "Section '$sectionTitle' has ${topics.size} topics")
            SectionData(
                title = sectionTitle,
                topics = topics.map { topicWithProgress ->
                    TopicData(
                        title = topicWithProgress.topic.name,
                        subtopics = (topicWithProgress.topic.description ?: "")
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() },
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
    }

    android.util.Log.d("MainsGSIIScreen", "Rendering screen with ${sections.size} sections")

    GenericSubjectScreen(
        navController = navController,
        title = "General Studies Paper II",
        subjectId = 12L,
        sections = sections,
        viewModel = viewModel,
        modifier = modifier
    )
}

@Composable
fun MainsGSIIIScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
            viewModel.onEvent(SyllabusEvent.SelectSubject(13L))  
            hasInitialized.value = true
        }
    }

    if (uiState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
        }
        return
    }

    if (!uiState.error.isNullOrBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Error: ${uiState.error}")
            Button(onClick = { 
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }) {
                Text("Initialize Syllabus")
            }
        }
        return
    }
    
    if (uiState.topics.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Initializing syllabus...")
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
        return
    }
    
    val sections = remember(uiState.topics) {
        android.util.Log.d("MainsGSIIIScreen", "Processing ${uiState.topics.size} topics into sections")
        uiState.topics.groupBy { topic ->
            when {
                topic.topic.name.contains("Economy") -> "Indian Economy"
                topic.topic.name.contains("Agriculture") -> "Agriculture"
                topic.topic.name.contains("Science") || topic.topic.name.contains("Technology") -> "Science and Technology"
                topic.topic.name.contains("Environment") -> "Environment and Ecology"
                topic.topic.name.contains("Security") -> "Security"
                else -> "Other Topics"
            }
        }.map { (sectionTitle, topics) ->
            android.util.Log.d("MainsGSIIIScreen", "Section '$sectionTitle' has ${topics.size} topics")
            SectionData(
                title = sectionTitle,
                topics = topics.map { topicWithProgress ->
                    TopicData(
                        title = topicWithProgress.topic.name,
                        subtopics = (topicWithProgress.topic.description ?: "")
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() },
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
    }

    android.util.Log.d("MainsGSIIIScreen", "Rendering screen with ${sections.size} sections")

    GenericSubjectScreen(
        navController = navController,
        title = "General Studies Paper III",
        subjectId = 13L,
        sections = sections,
        viewModel = viewModel,
        modifier = modifier
    )
}

@Composable
fun MainsGSIVScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
            viewModel.onEvent(SyllabusEvent.SelectSubject(14L))  
            hasInitialized.value = true
        }
    }

    if (uiState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
        }
        return
    }

    if (!uiState.error.isNullOrBlank()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Error: ${uiState.error}")
            Button(onClick = { 
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }) {
                Text("Initialize Syllabus")
            }
        }
        return
    }
    
    if (uiState.topics.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Initializing syllabus...")
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        }
        return
    }
    
    val sections = remember(uiState.topics) {
        android.util.Log.d("MainsGSIVScreen", "Processing ${uiState.topics.size} topics into sections")
        uiState.topics.groupBy { topic ->
            when {
                topic.topic.name.contains("Ethics") -> "Ethics and Human Interface"
                topic.topic.name.contains("Attitude") -> "Attitude and Foundation of Values"
                topic.topic.name.contains("Civil Service") -> "Civil Service Values"
                topic.topic.name.contains("Case Studies") -> "Case Studies"
                else -> "Other Topics"
            }
        }.map { (sectionTitle, topics) ->
            android.util.Log.d("MainsGSIVScreen", "Section '$sectionTitle' has ${topics.size} topics")
            SectionData(
                title = sectionTitle,
                topics = topics.map { topicWithProgress ->
                    TopicData(
                        title = topicWithProgress.topic.name,
                        subtopics = (topicWithProgress.topic.description ?: "")
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() },
                        topicId = topicWithProgress.topic.id
                    )
                }
            )
        }
    }

    android.util.Log.d("MainsGSIVScreen", "Rendering screen with ${sections.size} sections")

    GenericSubjectScreen(
        navController = navController,
        title = "General Studies Paper IV",
        subjectId = 14L,
        sections = sections,
        viewModel = viewModel,
        modifier = modifier
    )
}

@Composable
fun MainsEssayScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SyllabusViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val hasInitialized = remember { mutableStateOf(false) }

    // Combine initialization into a single LaunchedEffect
    LaunchedEffect(Unit) {
        if (!hasInitialized.value) {
            if (uiState.topics.isEmpty() && !uiState.isLoading) {
                viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
            }
            // Use subjectId 15 for Essay Paper
            viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
            viewModel.onEvent(SyllabusEvent.SelectSubject(15L))
            hasInitialized.value = true
        }
    }

    // Content section
    when {
        uiState.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text("Loading syllabus...", modifier = Modifier.padding(top = 16.dp))
            }
        }
        !uiState.error.isNullOrBlank() -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Error: ${uiState.error}")
                Button(onClick = { 
                    viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
                }) {
                    Text("Initialize Syllabus")
                }
            }
        }
        uiState.topics.isEmpty() -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Initializing syllabus...")
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
        else -> {
            val sections = uiState.topics.groupBy { topic ->
                when {
                    topic.topic.name.contains("Philosophical") -> "Philosophical Topics"
                    topic.topic.name.contains("Contemporary") -> "Contemporary Issues"
                    else -> "General Topics"
                }
            }.map { (sectionTitle, topics) ->
                android.util.Log.d("MainsEssayScreen", "Section '$sectionTitle' has ${topics.size} topics")
                SectionData(
                    title = sectionTitle,
                    topics = topics.map { topicWithProgress ->
                        TopicData(
                            title = topicWithProgress.topic.name,
                            subtopics = (topicWithProgress.topic.description ?: "")
                                .split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() },
                            topicId = topicWithProgress.topic.id
                        )
                    }
                )
            }

            android.util.Log.d("MainsEssayScreen", "Rendering screen with ${sections.size} sections")

            GenericSubjectScreen(
                navController = navController,
                title = "Essay Paper",
                subjectId = 15L,
                sections = sections,
                viewModel = viewModel,
                modifier = modifier
            )
        }
    }
}