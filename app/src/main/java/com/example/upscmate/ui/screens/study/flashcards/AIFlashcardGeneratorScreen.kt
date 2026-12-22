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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.upscmate.data.model.study.flashcard.AIFlashcard
import com.example.upscmate.data.model.study.flashcard.AIFlashcardSet
import com.example.upscmate.data.model.study.flashcard.FlashcardTemplateType
import com.example.upscmate.ui.components.common.LoadingIndicator
import com.example.upscmate.ui.components.common.buttons.TextIconButton
import com.example.upscmate.ui.components.study.flashcards.FlashcardThemeSelector
import com.example.upscmate.ui.components.study.flashcards.EnhancedCountSlider
import com.example.upscmate.ui.components.study.flashcards.SelectedDeckInfo
import com.example.upscmate.ui.components.study.flashcards.FlashcardGenerationLoading
import com.example.upscmate.ui.components.study.flashcards.KeywordHighlightText
import com.example.upscmate.ui.components.study.flashcards.FlashcardResults
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.AIFlashcardViewModel
import kotlinx.coroutines.delay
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
    val selectedDeckName by viewModel.selectedDeckName.collectAsStateWithLifecycle()
    val templateType by viewModel.templateType.collectAsStateWithLifecycle()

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (generationState) {
                is AIFlashcardViewModel.FlashcardGenerationState.Success -> {
                    val flashcardSet = (generationState as AIFlashcardViewModel.FlashcardGenerationState.Success).flashcards
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        FlashcardResults(
                            flashcardSet = flashcardSet,
                            templateType = templateType,
                            onSaveFlashcards = { flashcards ->
                                scope.launch {
                                    if (selectedDeckId == 0L) {
                                        // Show message before leaving so the snackbar host is still active
                                        snackbarHostState.showSnackbar("Please create or select a deck to save flashcards")
                                        navController.navigate("flashcards") {
                                            popUpTo(navController.graph.startDestinationId) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    } else {
                                        val deckId = selectedDeckId ?: 0L
                                        val message = if (deckId > 0) {
                                            "Flashcards saved to existing deck"
                                        } else {
                                            "Flashcards saved to a new deck"
                                        }
                                        viewModel.saveFlashcards(flashcards, selectedDeckId ?: 0L)
                                        snackbarHostState.showSnackbar(message)
                                        delay(800)
                                        navController.navigateUp()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(24.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Generate Flashcards with AI",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeConfig.AppColors.study
                                        )
                                        Text(
                                            text = "Enter a topic and let AI create study cards for you",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    OutlinedTextField(
                                        value = topic,
                                        onValueChange = viewModel::updateTopic,
                                        label = { Text("Study Topic") },
                                        placeholder = { Text("e.g., Indian Constitution, Rivers of India") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = "Topic",
                                                tint = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                                            )
                                        }
                                    )

                                    // Slider now handles its own labels and title
                                    EnhancedCountSlider(
                                        count = count,
                                        onCountChange = viewModel::updateCount,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    // Template selector
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Choose Template Style",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = ThemeConfig.AppColors.study,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                        
                                        FlashcardThemeSelector(
                                            selectedTheme = templateType,
                                            onThemeSelected = viewModel::updateTemplateType
                                        )
                                    }

                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Button(
                                            onClick = { viewModel.generateFlashcards() },
                                            enabled = topic.isNotBlank() && generationState !is AIFlashcardViewModel.FlashcardGenerationState.Loading,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ThemeConfig.AppColors.study
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Icon(
                                                Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                "Generate Flashcards",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                    }
                                    
                                    if (topic.isBlank()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Enter a study topic to enable the button",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    if (selectedDeckId == 0L) {
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                            ),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Info,
                                                    contentDescription = "Alert",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "No Deck Selected",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                    Text(
                                                        text = "Flashcards will need a deck to be saved",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        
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
                                        SelectedDeckInfo(
                                            deckId = selectedDeckId,
                                            deckName = selectedDeckName
                                        )
                                    }
                                }
                            }
                        }

                        when (generationState) {
                            is AIFlashcardViewModel.FlashcardGenerationState.Initial -> {
                                // Hint text is already shown in the top card
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Loading -> {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            FlashcardGenerationLoading(
                                                isLoading = true
                                            )
                                        }
                                    }
                                }
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Error -> {
                                val errorMessage =
                                    (generationState as AIFlashcardViewModel.FlashcardGenerationState.Error).message
                                item {
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "Error: $errorMessage",
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Button(
                                                onClick = { viewModel.generateFlashcards() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.onErrorContainer,
                                                    contentColor = MaterialTheme.colorScheme.errorContainer
                                                )
                                            ) {
                                                Text("Try Again")
                                            }
                                        }
                                    }
                                }
                            }

                            is AIFlashcardViewModel.FlashcardGenerationState.Success -> {
                                // Handled in outer when
                            }
                        }
                    }
                }
            }
        }
    }
}

// End of file - moved code to separate files