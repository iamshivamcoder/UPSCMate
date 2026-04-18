package com.example.upscmate.ui.screens.practice.questions

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.domain.model.practice.Question
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.practice.AddQuestionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestionScreen(
    navController: NavController,
    viewModel: AddQuestionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topics by viewModel.topics.collectAsStateWithLifecycle()
    
    var questionText by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var options by remember { mutableStateOf(List(4) { "" }) }
    var correctOptionIndex by remember { mutableStateOf(0) }
    var selectedTopicId by remember { mutableStateOf<Long?>(null) }
    var difficulty by remember { mutableStateOf(1) } // 1=Easy, 2=Medium, 3=Hard
    var syncWithRemote by remember { mutableStateOf(true) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Question") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (questionText.isBlank() || options.any { it.isBlank() } || selectedTopicId == null) {
                        // Show error
                        return@FloatingActionButton
                    }
                    
                    val question = Question(
                        text = questionText,
                        options = options,
                        correctOptionIndex = correctOptionIndex,
                        explanation = explanation.takeIf { it.isNotBlank() },
                        topicId = selectedTopicId ?: 0L,
                        difficulty = difficulty,
                        index = 0 // Not relevant for adding
                    )
                    
                    viewModel.addQuestion(question, syncWithRemote)
                },
                containerColor = ThemeConfig.AppColors.practice
            ) {
                Icon(Icons.Default.Done, contentDescription = "Save")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Question text input
            item {
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Question") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    maxLines = 3
                )
            }
            
            // Options
            itemsIndexed(options) { index, option ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = index == correctOptionIndex,
                        onClick = { correctOptionIndex = index }
                    )
                    
                    OutlinedTextField(
                        value = option,
                        onValueChange = { newValue -> 
                            options = options.toMutableList().also { it[index] = newValue }
                        },
                        label = { Text("Option ${index + 1}") },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = if (options.size > 2) 8.dp else 0.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    
                    // Allow removing options if we have more than 2
                    if (options.size > 2) {
                        IconButton(
                            onClick = { 
                                options = options.toMutableList().also { it.removeAt(index) }
                                if (correctOptionIndex >= options.size) {
                                    correctOptionIndex = options.size - 1
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remove option")
                        }
                    }
                }
            }
            
            // Add option button (only if we have fewer than 6 options)
            if (options.size < 6) {
                item {
                    OutlinedButton(
                        onClick = { options = options + "" },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, ThemeConfig.AppColors.practice)
                    ) {
                        Icon(
                            Icons.Outlined.Add, 
                            contentDescription = "Add option",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Add Option")
                    }
                }
            }
            
            // Explanation (optional)
            item {
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Explanation (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    maxLines = 5
                )
            }
            
            // Topic selection
            item {
                Column {
                    Text(
                        text = "Select Topic",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    val availableTopics = topics
                    for (topic in availableTopics) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTopicId == topic.id,
                                onClick = { selectedTopicId = topic.id }
                            )
                            Text(
                                text = topic.name,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
            
            // Difficulty selection
            item {
                Column {
                    Text(
                        text = "Difficulty",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DifficultyOption(
                            text = "Easy",
                            selected = difficulty == 1,
                            color = ThemeConfig.AppColors.easy,
                            onClick = { difficulty = 1 }
                        )
                        
                        DifficultyOption(
                            text = "Medium",
                            selected = difficulty == 2,
                            color = ThemeConfig.AppColors.medium,
                            onClick = { difficulty = 2 }
                        )
                        
                        DifficultyOption(
                            text = "Hard",
                            selected = difficulty == 3,
                            color = ThemeConfig.AppColors.hard,
                            onClick = { difficulty = 3 }
                        )
                    }
                }
            }
            
            // Sync options
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = syncWithRemote,
                        onCheckedChange = { syncWithRemote = it }
                    )
                    Text("Sync with remote database")
                }
            }
            
            // Status message
            when (val state = uiState) {
                is AddQuestionViewModel.AddQuestionState.Success -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = ThemeConfig.AppColors.easy.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = ThemeConfig.AppColors.easy
                                )
                                Text(state.message)
                            }
                        }
                    }
                }
                is AddQuestionViewModel.AddQuestionState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = ThemeConfig.AppColors.hard.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Error,
                                    contentDescription = null,
                                    tint = ThemeConfig.AppColors.hard
                                )
                                Text(state.message)
                            }
                        }
                    }
                }
                else -> {}
            }
            
            // Add some space at the bottom
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun DifficultyOption(
    text: String,
    selected: Boolean,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) color.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) color else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = Modifier.width(100.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (selected) color else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}