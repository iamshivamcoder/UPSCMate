package com.example.upscmate.ui.screens.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.ui.components.common.ActionButton
import com.example.upscmate.ui.components.common.TextIconButton
import com.example.upscmate.ui.components.common.ThemedColumnCard
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.UPSCMateTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Activity for editing, adding, and removing syllabus content.
 * This allows admins to modify syllabus data directly.
 */
@AndroidEntryPoint
class SyllabusEditorActivity : ComponentActivity() {
   
   private val viewModel: SyllabusEditorViewModel by viewModels()
   
   @OptIn(ExperimentalMaterial3Api::class)
   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)
       Timber.d("onCreate: Activity created")
       setContent {
           UPSCMateTheme {
               Scaffold(
                   topBar = {
                       TopAppBar(
                           title = { Text("Syllabus Editor") },
                           navigationIcon = {
                               IconButton(onClick = { 
                                   Timber.d("Back button clicked")
                                   finish() 
                               }) {
                                   Icon(
                                       imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                       contentDescription = "Back"
                                   )
                               }
                           },
                           colors = TopAppBarDefaults.topAppBarColors(
                               containerColor = MaterialTheme.colorScheme.surface,
                               titleContentColor = ThemeConfig.AppColors.study,
                               navigationIconContentColor = ThemeConfig.AppColors.study
                           )
                       )
                   }
               ) { paddingValues ->
                   Column(
                       modifier = Modifier
                           .fillMaxSize()
                           .padding(paddingValues)
                           .verticalScroll(rememberScrollState())
                           .padding(16.dp),
                       horizontalAlignment = Alignment.CenterHorizontally,
                       verticalArrangement = Arrangement.spacedBy(16.dp)
                   ) {
                       Timber.d("onCreate: Setting up UI components")
                       Text(
                           text = "Syllabus Editor",
                           style = MaterialTheme.typography.headlineMedium
                       )
                       
                       Text(
                           text = "Add, edit, or remove syllabus content and attributes",
                           style = MaterialTheme.typography.bodyLarge
                       )

                       HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                       
                       // Syllabus Subject Selector
                       SyllabusSubjectSelector(viewModel)
                       
                       // Action Buttons
                       Row(
                           modifier = Modifier.fillMaxWidth(),
                           horizontalArrangement = Arrangement.SpaceEvenly
                       ) {
                           ActionButton(
                               text = "Add Content",
                               icon = Icons.Default.Add,
                               onClick = { viewModel.showTopicAddDialog() },
                               color = ThemeConfig.AppColors.study
                           )
                           
                           ActionButton(
                               text = "Edit Content",
                               icon = Icons.Default.Edit,
                               onClick = { viewModel.showTopicEditDialog() },
                               color = ThemeConfig.AppColors.practice
                           )
                           
                           ActionButton(
                               text = "Remove Content",
                               icon = Icons.Default.Delete,
                               onClick = { viewModel.showTopicDeleteDialog() },
                               color = ThemeConfig.AppColors.focus
                           )
                       }
                       
                       Spacer(modifier = Modifier.height(16.dp))
                       
                       // Content Display
                       SyllabusContentDisplay(viewModel)
                       
                       Spacer(modifier = Modifier.height(16.dp))
                       
                       ActionButton(
                          text = "Return to Admin Tools",
                          onClick = { finish() },
                          color = ThemeConfig.AppColors.study
                      )
                       
                       // Dialog for adding topics
                       if (viewModel.showAddDialog.value) {
                           AddTopicDialog(viewModel)
                       }
                       
                       // Dialog for editing topics
                       if (viewModel.showEditDialog.value) {
                           EditTopicDialog(viewModel)
                       }
                       
                       // Dialog for deleting topics
                       if (viewModel.showDeleteDialog.value) {
                           DeleteTopicDialog(viewModel)
                       }
                   }
               }
           }
       }
   }
   
   private fun showToast(message: String) {
       Timber.d(message)
       Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
   }
}

@Composable
private fun SyllabusSubjectSelector(viewModel: SyllabusEditorViewModel) {
   var expanded by remember { mutableStateOf(false) }
   val subjects by viewModel.subjects.collectAsState(initial = emptyList())
   val selectedSubject by viewModel.selectedSubject.collectAsState(initial = null)
   val context = LocalContext.current
   
   // Load subjects when this composable is first created
   LaunchedEffect(Unit) {
       viewModel.loadSubjects()
   }
   
   ThemedColumnCard(
       modifier = Modifier.fillMaxWidth(),
       color = ThemeConfig.AppColors.study
   ) {
       SectionHeader(
           title = "Select Subject to Edit",
           color = ThemeConfig.AppColors.study
       )
       
       Spacer(modifier = Modifier.height(8.dp))
       
       ActionButton(
           text = selectedSubject?.name ?: "Select Subject",
           onClick = { expanded = true },
           color = ThemeConfig.AppColors.study,
           modifier = Modifier.fillMaxWidth()
       )
       
       DropdownMenu(
           expanded = expanded,
           onDismissRequest = { expanded = false }
       ) {
           subjects.forEach { subject ->
               DropdownMenuItem(
                   text = { Text(subject.name) },
                   onClick = {
                       viewModel.selectSubject(subject)
                       expanded = false
                       Toast.makeText(context, "Selected ${subject.name}", Toast.LENGTH_SHORT).show()
                   }
               )
           }
       }
   }
}

@Composable
private fun SyllabusContentDisplay(viewModel: SyllabusEditorViewModel) {
   val topics by viewModel.topics.collectAsState(initial = emptyList())
   val selectedSubject by viewModel.selectedSubject.collectAsState(initial = null)
   
   ThemedColumnCard(
       modifier = Modifier.fillMaxWidth(),
       color = ThemeConfig.AppColors.practice
   ) {
       SectionHeader(
           title = "Syllabus Content: ${selectedSubject?.name ?: "No Subject Selected"}",
           color = ThemeConfig.AppColors.practice
       )
       
       Spacer(modifier = Modifier.height(8.dp))
       
       if (topics.isEmpty()) {
           Text(
               text = "No content available for this subject. Add new topics using the Add Content button.",
               style = MaterialTheme.typography.bodyMedium
           )
       } else {
           topics.forEach { topic ->
               TopicItem(topic, viewModel)
               Divider(modifier = Modifier.padding(vertical = 4.dp))
           }
       }
   }
}

@Composable
private fun TopicItem(topic: TopicEntity, viewModel: SyllabusEditorViewModel) {
   Column(
       modifier = Modifier
           .fillMaxWidth()
           .padding(vertical = 4.dp)
   ) {
       Text(
           text = topic.name,
           style = MaterialTheme.typography.titleSmall,
           fontWeight = FontWeight.Bold
       )
       
       if (topic.description != null) {
           Text(
               text = topic.description,
               style = MaterialTheme.typography.bodyMedium
           )
       }
       
       Row(
           modifier = Modifier.fillMaxWidth(),
           horizontalArrangement = Arrangement.End
       ) {
           TextIconButton(
               text = "Edit",
               icon = Icons.Default.Edit,
               onClick = { 
                   viewModel.selectTopic(topic)
                   viewModel.showTopicEditDialog()
               },
               color = ThemeConfig.AppColors.practice,
               isOutlined = true
           )
           
           Spacer(modifier = Modifier.padding(horizontal = 4.dp))
           
           TextIconButton(
               text = "Delete",
               icon = Icons.Default.Delete,
               onClick = { 
                   viewModel.selectTopic(topic)
                   viewModel.showTopicDeleteDialog()
               },
               color = ThemeConfig.AppColors.focus,
               isOutlined = true
           )
       }
   }
}

@Composable
private fun AddTopicDialog(viewModel: SyllabusEditorViewModel) {
   var topicName by remember { mutableStateOf("") }
   var topicDescription by remember { mutableStateOf("") }
   var importance by remember { mutableStateOf("1") }
   
   AlertDialog(
       onDismissRequest = { viewModel.hideAddDialog() },
       title = { Text("Add New Topic") },
       text = {
           Column {
               OutlinedTextField(
                   value = topicName,
                   onValueChange = { topicName = it },
                   label = { Text("Topic Name") },
                   modifier = Modifier.fillMaxWidth()
               )
               
               Spacer(modifier = Modifier.height(8.dp))
               
               OutlinedTextField(
                   value = topicDescription,
                   onValueChange = { topicDescription = it },
                   label = { Text("Description") },
                   modifier = Modifier.fillMaxWidth()
               )
               
               Spacer(modifier = Modifier.height(8.dp))
               
               OutlinedTextField(
                   value = importance,
                   onValueChange = { 
                       if (it.isEmpty() || it.toIntOrNull() != null) {
                           importance = it
                       }
                   },
                   label = { Text("Importance (1-5)") },
                   modifier = Modifier.fillMaxWidth()
               )
           }
       },
       confirmButton = {
           ActionButton(
               text = "Add",
               onClick = {
                   if (topicName.isNotBlank()) {
                       viewModel.addTopic(
                           name = topicName,
                           description = topicDescription,
                           importance = importance.toIntOrNull() ?: 1
                       )
                       viewModel.hideAddDialog()
                   }
               },
               color = ThemeConfig.AppColors.study
           )
       },
       dismissButton = {
           TextButton(
               onClick = { viewModel.hideAddDialog() }
           ) {
               Text("Cancel")
           }
       }
   )
}

@Composable
private fun EditTopicDialog(viewModel: SyllabusEditorViewModel) {
   val selectedTopic by viewModel.selectedTopic.collectAsState(initial = null)
   
   if (selectedTopic != null) {
       var topicName by remember(selectedTopic) { mutableStateOf(selectedTopic?.name ?: "") }
       var topicDescription by remember(selectedTopic) { mutableStateOf(selectedTopic?.description ?: "") }
       var importance by remember(selectedTopic) { mutableStateOf((selectedTopic?.importance ?: 1).toString()) }
       
       AlertDialog(
           onDismissRequest = { viewModel.hideEditDialog() },
           title = { Text("Edit Topic") },
           text = {
               Column {
                   OutlinedTextField(
                       value = topicName,
                       onValueChange = { topicName = it },
                       label = { Text("Topic Name") },
                       modifier = Modifier.fillMaxWidth()
                   )
                   
                   Spacer(modifier = Modifier.height(8.dp))
                   
                   OutlinedTextField(
                       value = topicDescription,
                       onValueChange = { topicDescription = it },
                       label = { Text("Description") },
                       modifier = Modifier.fillMaxWidth()
                   )
                   
                   Spacer(modifier = Modifier.height(8.dp))
                   
                   OutlinedTextField(
                       value = importance,
                       onValueChange = { 
                           if (it.isEmpty() || it.toIntOrNull() != null) {
                               importance = it
                           }
                       },
                       label = { Text("Importance (1-5)") },
                       modifier = Modifier.fillMaxWidth()
                   )
               }
           },
           confirmButton = {
               ActionButton(
                   text = "Update",
                   onClick = {
                       if (topicName.isNotBlank() && selectedTopic != null) {
                           viewModel.updateTopic(
                               id = selectedTopic!!.id,
                               name = topicName,
                               description = topicDescription,
                               importance = importance.toIntOrNull() ?: selectedTopic!!.importance
                           )
                           viewModel.hideEditDialog()
                       }
                   },
                   color = ThemeConfig.AppColors.practice
               )
           },
           dismissButton = {
               TextButton(
                   onClick = { viewModel.hideEditDialog() }
               ) {
                   Text("Cancel")
               }
           }
       )
   }
}

@Composable
private fun DeleteTopicDialog(viewModel: SyllabusEditorViewModel) {
   val selectedTopic by viewModel.selectedTopic.collectAsState(initial = null)
   
   if (selectedTopic != null) {
       AlertDialog(
           onDismissRequest = { viewModel.hideDeleteDialog() },
           title = { Text("Delete Topic") },
           text = { Text("Are you sure you want to delete '${selectedTopic?.name}'? This action cannot be undone.") },
           confirmButton = {
               ActionButton(
                   text = "Delete",
                   onClick = {
                       viewModel.deleteTopic(selectedTopic!!)
                       viewModel.hideDeleteDialog()
                   },
                   color = ThemeConfig.AppColors.focus
               )
           },
           dismissButton = {
               TextButton(
                   onClick = { viewModel.hideDeleteDialog() }
               ) {
                   Text("Cancel")
               }
           }
       )
   }
}