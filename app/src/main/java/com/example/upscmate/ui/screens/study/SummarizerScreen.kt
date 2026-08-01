package com.example.upscmate.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.buttons.TextIconButton
import com.example.upscmate.ui.components.common.cards.FeatureCard
import com.example.upscmate.ui.components.common.cards.IconTitleCard
import com.example.upscmate.ui.components.common.cards.ThemedColumnCard
import com.example.upscmate.ui.screens.study.summarizer.SummarizerLoadingIndicator
import com.example.upscmate.ui.screens.study.summarizer.SummaryLengthOption
import com.example.upscmate.ui.screens.study.summarizer.SummaryResultCard
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.study.SummarizerViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummarizerScreen(
    navController: NavController,
    viewModel: SummarizerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Show error as snackbar
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    val shortColor = ThemeConfig.AppColors.important
    val mediumColor = ThemeConfig.AppColors.study
    val detailedColor = ThemeConfig.AppColors.focus

    Scaffold(
        topBar = {
            Box(modifier = Modifier.background(ThemeConfig.AppColors.getSurfaceColor(0))) {
                TopAppBar(
                    title = {
                        Text(
                            "AI Summarizer",
                            color = ThemeConfig.AppColors.creativity,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.navigateUp() },
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .clip(CircleShape)
                                .background(ThemeConfig.AppColors.creativity.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ThemeConfig.AppColors.creativity
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { /* Optionally show info dialog */ },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(CircleShape)
                                .background(ThemeConfig.AppColors.creativity.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Summarize,
                                contentDescription = "Summarizer",
                                tint = ThemeConfig.AppColors.creativity
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                    )
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ThemedColumnCard(
                    color = ThemeConfig.AppColors.creativity,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Summarize Your Study Material",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ThemeConfig.AppColors.creativity
                    )

                    OutlinedTextField(
                        value = uiState.inputText,
                        onValueChange = { viewModel.updateInputText(it) },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Paste your text here",
                                color = ThemeConfig.AppColors.creativity
                            )
                        },
                        minLines = 5,
                        maxLines = 10,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.creativity,
                            focusedLabelColor = ThemeConfig.AppColors.creativity,
                            cursorColor = ThemeConfig.AppColors.creativity
                        )
                    )
                }
            }

            item {
                IconTitleCard(
                    title = "Summary Length",
                    icon = Icons.Filled.Summarize,
                    color = ThemeConfig.AppColors.memory
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryLengthOption(
                            title = "Short",
                            description = "Brief key points",
                            selected = uiState.summaryLength == "Short",
                            onClick = { viewModel.updateSummaryLength("Short") },
                            color = shortColor,
                            modifier = Modifier.weight(1f)
                        )

                        SummaryLengthOption(
                            title = "Medium",
                            description = "Balanced summary",
                            selected = uiState.summaryLength == "Medium",
                            onClick = { viewModel.updateSummaryLength("Medium") },
                            color = mediumColor,
                            modifier = Modifier.weight(1f)
                        )

                        SummaryLengthOption(
                            title = "Detailed",
                            description = "Comprehensive",
                            selected = uiState.summaryLength == "Detailed",
                            onClick = { viewModel.updateSummaryLength("Detailed") },
                            color = detailedColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                TextIconButton(
                    text = if (uiState.isLoading) "Summarizing..." else "Summarize with AI",
                    icon = Icons.Filled.Summarize,
                    onClick = { viewModel.summarizeText() },
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeConfig.AppColors.creativity,
                    enabled = !uiState.isLoading && uiState.inputText.isNotBlank()
                )
            }

            if (uiState.isLoading) {
                item {
                    SummarizerLoadingIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else if (uiState.summaryText.isNotBlank()) {
                item {
                    SummaryResultCard(
                        summaryText = uiState.summaryText,
                        relatedTopics = uiState.relatedTopics,
                        navController = navController,
                        coroutineScope = coroutineScope,
                        snackbarHostState = snackbarHostState,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    FeatureCard(
                        title = "AI-Powered Summarizer",
                        description = "Paste your study material above and click 'Summarize' to generate a concise summary optimized for UPSC preparation.",
                        icon = Icons.Filled.Summarize,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        color = ThemeConfig.AppColors.creativity
                    )
                }
            }
        }
    }
}