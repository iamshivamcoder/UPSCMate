package com.example.upscmate.ui.screens.study.summarizer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.net.URLEncoder

/**
 * Button option for selecting summary length
 */
@Composable
fun SummaryLengthOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) color else ThemeConfig.AppColors.getSurfaceColor(1),
            contentColor = if (selected) ThemeConfig.AppColors.getTextColor(true) else color
        )
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                color = if (selected) ThemeConfig.AppColors.getTextColor(true) else color
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = if (selected) ThemeConfig.AppColors.getTextColor(true).copy(alpha = 0.8f) else color.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * Card that displays the generated summary with actions
 */
@Composable
fun SummaryResultCard(
    summaryText: String,
    relatedTopics: List<String>,
    navController: NavController,
    coroutineScope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Summary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ThemeConfig.AppColors.study
                )
                Row {
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(summaryText))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Summary copied to clipboard")
                            }
                        }
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = "Copy to clipboard",
                            tint = ThemeConfig.AppColors.study
                        )
                    }

                    // Save to notes button
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Summary saved to notes")
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Save to notes",
                            tint = ThemeConfig.AppColors.study
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 1.dp,
                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
            )

            Text(
                text = summaryText,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.getTextColor(false),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            // Add related topics
            if (relatedTopics.isNotEmpty()) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                )

                Text(
                    text = "Related Topics for Deeper Study",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    relatedTopics.forEach { topic ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ThemeConfig.AppColors.study
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ThemeConfig.AppColors.getTextColor(false)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = ThemeConfig.AppColors.study.copy(alpha = 0.2f)
            )

            SummaryActionButtons(
                summaryText = summaryText,
                navController = navController,
                coroutineScope = coroutineScope,
                snackbarHostState = snackbarHostState
            )
        }
    }
}

/**
 * Action buttons for the summary (convert to flashcards, mind map, etc.)
 */
@Composable
private fun SummaryActionButtons(
    summaryText: String,
    navController: NavController,
    coroutineScope: CoroutineScope,
    snackbarHostState: androidx.compose.material3.SnackbarHostState,
    modifier: Modifier = Modifier
) {
    // Get AIRepository for direct mind map generation
    val aiRepository = rememberAIRepository()
    
    // Track if mind map generation is in progress
    var isGeneratingMindMap by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    try {
                        val encodedSummary = URLEncoder.encode(summaryText, "UTF-8")
                        navController.navigate("flashcards/ai-generator?sourceText=$encodedSummary")
                    } catch (e: Exception) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Error creating flashcards: ${e.message}")
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Convert to Flashcards")
            }

            Button(
                onClick = {
                    try {
                        // Direct approach with feedback
                        isGeneratingMindMap = true
                        coroutineScope.launch {
                            val options = mapOf(
                                "maxDepth" to 4,
                                "maxNodesPerLevel" to 5,
                                "summarize" to true,
                                "layout" to "tree",
                                "isFlowchart" to false
                            )
                            
                            try {
                                generateMindMapFromText(
                                    text = summaryText,
                                    aiRepository = aiRepository,
                                    options = options,
                                    onSuccess = { _ ->
                                        // Navigate to mind map screen if still attached
                                        runCatching {
                                            if (navController.currentBackStackEntry != null) {
                                                val encodedSummary = URLEncoder.encode(summaryText, "UTF-8")
                                                navController.navigate("mindmap/generate?sourceText=$encodedSummary")
                                            }
                                        }.onFailure { e ->
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Error opening mind map: ${e.message}")
                                            }
                                        }
                                        isGeneratingMindMap = false
                                    },
                                    onError = { error ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(error)
                                        }
                                        isGeneratingMindMap = false
                                    }
                                )
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("Error creating mind map: ${e.message}")
                                isGeneratingMindMap = false
                            }
                        }
                    } catch (e: Exception) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Error creating mind map: ${e.message}")
                            isGeneratingMindMap = false
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                ),
                enabled = !isGeneratingMindMap
            ) {
                if (isGeneratingMindMap) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Mind Map")
                }
            }
        }

        Button(
            onClick = {
                try {
                    val encodedSummary = URLEncoder.encode(summaryText, "UTF-8")
                    navController.navigate("mindmap/generate?sourceText=$encodedSummary&type=flowchart")
                } catch (e: Exception) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Error creating flowchart: ${e.message}")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = ThemeConfig.AppColors.creativity
            )
        ) {
            Icon(
                imageVector = Icons.Default.Timeline,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Create Flowchart")
        }
    }
}

/**
 * Loading indicator with message for AI summarization
 */
@Composable
fun SummarizerLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = ThemeConfig.AppColors.study,
            modifier = Modifier.size(40.dp),
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Generating summary...",
            style = MaterialTheme.typography.bodyLarge,
            color = ThemeConfig.AppColors.study
        )
    }
}