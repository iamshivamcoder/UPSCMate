package com.example.upscmate.ui.screens.syllabus.optional

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.components.syllabus.CommonSubjectDetailScreen
import com.example.upscmate.ui.components.syllabus.CommonSubjectOverviewScreen
import com.example.upscmate.ui.components.syllabus.EmergencySyllabusRecoveryCard
import com.example.upscmate.ui.components.syllabus.SyllabusCard
import com.example.upscmate.ui.components.syllabus.SyllabusRecoveryCard
import com.example.upscmate.ui.components.syllabus.SyllabusSection
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionalSubjectScreen(
   subjectId: Long,
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()
   
   LaunchedEffect(subjectId) {
       Timber.d("Loading optional subject ID: $subjectId")

       // Clear any previous errors first
       viewModel.onEvent(SyllabusEvent.ClearError)
       
       // Set preparation type to MAINS for optional papers
       viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))

       // Clear any previous subject selection to avoid data conflicts
       viewModel.onEvent(SyllabusEvent.SelectSubject(null))

       // Then select the current subject
       viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
       
       // Force refresh to ensure new topics are loaded
       viewModel.onEvent(SyllabusEvent.RefreshTopics)
       
       // Log topics for debugging
       Timber.d("OptionalSubjectScreen loaded for subject ID: $subjectId")
       Timber.d("Topics count: ${uiState.topics.size}")
       Timber.d(
           "Topics for subject $subjectId: ${
               uiState.topics.filter { it.topic.id == subjectId || it.topic.subjectId == subjectId }
                   .map { it.topic.name }
           }"
       )
   }
   
   CommonSubjectDetailScreen(
       subjectId = subjectId,
       navController = navController,
       preparationType = PreparationType.MAINS,  // Optional papers use MAINS preparation type
       viewModel = viewModel,
       getSubjectName = { id ->
           // Try to find subject information from uiState.topics
           val topic = uiState.topics.firstOrNull { it.topic.id == id || it.topic.subjectId == id }
           if (topic != null) {
               topic.topic.name
           } else {
               // Fallback to standard names based on ID
               when (id) {
                   21L -> "Psychology Paper I"
                   22L -> "Psychology Paper II" 
                   else -> "Optional Subject"
               }
           }
       }
   )
}

@Composable
fun OptionalScreen(
   navController: NavController,
   viewModel: SyllabusViewModel = hiltViewModel()
) {
   val uiState by viewModel.uiState.collectAsState()
   var hasInitialized by remember { mutableStateOf(false) }
   val context = androidx.compose.ui.platform.LocalContext.current
   
   // Initialize syllabus data if needed
   LaunchedEffect(Unit) {
       if (!hasInitialized) {
           Timber.d("Initializing optional subjects screen")
           
           // Force initialization of subjects and database first
           viewModel.onEvent(SyllabusEvent.InitializeSyllabus)
           
           // Small delay to ensure initialization completes
           kotlinx.coroutines.delay(300)
           
           viewModel.onEvent(SyllabusEvent.SelectPreparationType(PreparationType.MAINS))
           viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson) // Force update syllabus
           viewModel.onEvent(SyllabusEvent.RefreshTopics)
           hasInitialized = true
       }
   }
   
   // Group topics by subject to find available optional subjects
   val optionalSubjects = remember(uiState.topics) {
       derivedStateOf {
           // Filter for optional subject type (IDs 21-30)
           val optionalTopics = uiState.topics.filter {
               // Only include topics that are actually subjects (level 1 entries)
               // AND have IDs in the optional range (21-30)
               (it.topic.level == 1 || it.topic.level == null) &&
                       it.topic.id in 21L..30L &&
                       it.topic.parentId == null
           }
           
           // Group by subject ID
           val groupedBySubject = optionalTopics
               .groupBy { it.topic.id }
               .filter { it.key != null }

           Timber.d("Found ${groupedBySubject.size} optional subject groups: ${groupedBySubject.keys}")
           groupedBySubject
       }
   }
   
   // Get list of distinct subjects
   val subjects = remember(optionalSubjects.value) {
       optionalSubjects.value.map { (subjectId, topics) ->
           val firstTopic = topics.firstOrNull()
           val subjectName = when (subjectId) {
               21L, 22L -> "Psychology" // Group psychology papers
               else -> firstTopic?.topic?.name?.split(" ")?.first() ?: "Unknown Subject"
           }
           
           val subjectDescription = when (subjectId) {
               21L, 22L -> "Individual and Social Psychology"
               else -> firstTopic?.topic?.description ?: "Optional subject for UPSC"
           }
           
           Triple(subjectId, subjectName, subjectDescription)
       }.distinctBy { it.second } // Unique by subject name
   }
   
   Timber.d("Displaying ${subjects.size} optional subjects: ${subjects.map { it.second }}")
   
   CommonSubjectOverviewScreen(
       navController = navController,
       title = "Optional Subjects",
       preparationType = PreparationType.MAINS,  // Optional papers use MAINS preparation type
       viewModel = viewModel
   ) {
       Column(
           modifier = Modifier
               .fillMaxSize()
               .padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(8.dp)
       ) {
           // Display cards for each optional subject
           subjects.forEach { (_, subjectName, description) ->
               SyllabusCard(
                   title = subjectName,
                   subtitle = description,
                   progress = 0f, // Overall progress calculation could be added later
                   onClick = {
                       // Navigate to subject overview
                       navController.navigate("syllabus/optional/$subjectName".lowercase())
                   }
               )
           }
           
           // Display individual papers for each subject group
           subjects.forEach { (subjectId, subjectName, _) ->
               val subjectTopics = optionalSubjects.value[subjectId] ?: emptyList()
               
               if (subjectTopics.isNotEmpty()) {
                   SyllabusSection(
                       title = "$subjectName Papers",
                       content = {
                           // Get all top-level papers for this subject
                           val papers = subjectTopics
                               .filter { it.topic.id % 100 == 1L || it.topic.name.contains("Paper") }
                               .distinctBy { it.topic.id }
                           
                           papers.forEach { paper ->
                               SyllabusCard(
                                   title = paper.topic.name,
                                   subtitle = paper.topic.description ?: "UPSC optional paper",
                                   progress = paper.mainsProgress,
                                   onClick = {
                                       // Navigate directly to paper using subject_detail route
                                       navController.navigate("subject_detail/${paper.topic.id}")
                                       Timber.d("Navigating to subject_detail/${paper.topic.id} for ${paper.topic.name}")
                                   }
                               )
                           }
                       }
                   )
               }
           }
           
           // Add a debug button for viewing all topics
           SyllabusCard(
               title = "Debug: View All Topics", 
               subtitle = "Shows all topics in the database for troubleshooting",
               progress = 0f, 
               onClick = {
                   viewModel.onEvent(SyllabusEvent.SelectSubject(null))
                   viewModel.onEvent(SyllabusEvent.RefreshTopics)
                   viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
               }
           )
           
           // Add a recovery button for when topics are missing
           SyllabusRecoveryCard(
               context = context,
               viewModel = viewModel
           )
           
           // Add the emergency recovery option if the first option doesn't work
           EmergencySyllabusRecoveryCard(
               context = context,
               viewModel = viewModel
           )
           
           // Add a message about more content
           SyllabusCard(
               title = "More Coming Soon!",
               subtitle = "We're working on adding more optional subjects to help your UPSC preparation",
               progress = 0f,
               onClick = { }
           )
       }
   }
}