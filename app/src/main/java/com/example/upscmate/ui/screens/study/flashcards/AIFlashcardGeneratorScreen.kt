package com.example.upscmate.ui.screens.study.flashcards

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.AIFlashcardViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIFlashcardGeneratorScreen(
    navController: NavController,
    viewModel: AIFlashcardViewModel = hiltViewModel(),
    initialText: String? = null
) {
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val topic by viewModel.topic.collectAsStateWithLifecycle()
    val count by viewModel.count.collectAsStateWithLifecycle()
    val selectedDeckId by viewModel.selectedDeckId.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Get deckId from navigation arguments if provided
    LaunchedEffect(Unit) {
        try {
            val deckId = navController.currentBackStackEntry?.arguments?.getLong("deckId") ?: 0L
            if (deckId > 0L) {
                viewModel.setSelectedDeckId(deckId)
            }
            // If initial text is provided, use it as the topic
            initialText?.let {
            viewModel.updateTopic(it)
                // Auto-generate flashcards if initial text is provided
                if (it.isNotBlank()) {
                    viewModel.generateFlashcards()
                }
            }
        } catch (e: Exception) {
            // No deckId provided, or invalid format - that's fine, we'll start without a selected deck
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "AI Flashcard Generator",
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
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Input Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Generate Flashcards with AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = ThemeConfig.AppColors.study
                    )
                    
                    OutlinedTextField(
                        value = topic,
                        onValueChange = viewModel::updateTopic,
                        label = { Text("Study Topic") },
                        placeholder = { Text("e.g., Indian Constitution") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text(
                        text = "Number of Flashcards: $count",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Slider(
                        value = count.toFloat(),
                        onValueChange = { viewModel.updateCount(it.toInt()) },
                        valueRange = 1f..20f,
                        steps = 18,
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeConfig.AppColors.study,
                            activeTrackColor = ThemeConfig.AppColors.study
                        )
                    )
                    
                    Button(
                        onClick = { viewModel.generateFlashcards() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = topic.isNotBlank()
                    ) {
                        Text("Generate Flashcards")
                    }

                    if (selectedDeckId == 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { navController.navigate("flashcards") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Create New Deck")
                            }
                            OutlinedButton(
                                onClick = { navController.navigate("flashcards") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Select Existing Deck")
                            }
                        }
                    } else {
                        Text(
                            text = "Selected Deck: $selectedDeckId",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            // Result Section
            when (generationState) {
                is AIFlashcardViewModel.FlashcardGenerationState.Initial -> {
                    // Initial state - show instructions
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Enter a UPSC topic and click Generate to create AI-powered flashcards",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                
                is AIFlashcardViewModel.FlashcardGenerationState.Loading -> {
                    // Loading state
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = ThemeConfig.AppColors.study
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Generating flashcards...")
                        }
                    }
                }
                
                is AIFlashcardViewModel.FlashcardGenerationState.Success -> {
                    // Success state - show flashcards
                    val flashcardSet = (generationState as AIFlashcardViewModel.FlashcardGenerationState.Success).flashcards
                    FlashcardResults(
                        flashcardSet = flashcardSet,
                        onSaveFlashcards = { flashcards ->
                            scope.launch {
                                if (selectedDeckId == 0L) {
                                    // No deck selected, navigate to create a new deck
                                    navController.navigate("flashcards") {
                                        popUpTo("flashcards/ai-generator") { inclusive = true }
                                    }
                                    snackbarHostState.showSnackbar("Please create or select a deck to save flashcards")
                                } else {
                                    viewModel.saveFlashcards(flashcards, selectedDeckId ?: 0L)
                                    snackbarHostState.showSnackbar("Flashcards saved successfully")
                                    navController.navigateUp() // Return to previous screen after saving
                                }
                            }
                        }
                    )
                }
                
                is AIFlashcardViewModel.FlashcardGenerationState.Error -> {
                    // Error state
                    val errorMessage = (generationState as AIFlashcardViewModel.FlashcardGenerationState.Error).message
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Error: $errorMessage",
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.generateFlashcards() }) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardResults(
    flashcardSet: AIFlashcardSet,
    onSaveFlashcards: (List<AIFlashcard>) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Generated ${flashcardSet.flashcards.size} flashcards",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            OutlinedButton(onClick = { onSaveFlashcards(flashcardSet.flashcards) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text("Save All")
            }
        }
        
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(flashcardSet.flashcards) { flashcard ->
                FlashcardItem(flashcard = flashcard)
            }
        }
    }
}

@Composable
private fun FlashcardItem(flashcard: AIFlashcard) {
    var showAnswer by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (showAnswer) 
                MaterialTheme.colorScheme.primaryContainer
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = if (showAnswer) "Answer:" else "Question:",
                style = MaterialTheme.typography.titleSmall,
                color = if (showAnswer) 
                    MaterialTheme.colorScheme.primary
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (showAnswer) flashcard.back else flashcard.front,
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = { showAnswer = !showAnswer },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(if (showAnswer) "Show Question" else "Show Answer")
            }
        }
    }
}