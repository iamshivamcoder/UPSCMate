package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.common.chips.SelectableChip
import com.example.upscmate.ui.theme.ThemeConfig
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * Dialog for analyzing text and generating a mind map
 */
@Composable
fun TextAnalysisDialog(
    text: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onAnalyze: () -> Unit,
    isGenerating: Boolean,
    maxDepth: Int = 4,
    maxNodesPerLevel: Int = 7,
    summarizeText: Boolean = true,
    selectedLayout: String = "tree",
    onMaxDepthChanged: (Int) -> Unit = {},
    onMaxNodesPerLevelChanged: (Int) -> Unit = {},
    onSummarizeTextChanged: (Boolean) -> Unit = {},
    onSelectedLayoutChanged: (String) -> Unit = {}
) {
    var showAdvancedOptions by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        title = {
            Text(
                text = "Generate Mind Map from Text",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Enter text to analyze and generate a visual mind map structure:",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Paste your study material, notes, or any text content below:",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.textSecondary
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    label = { Text("Text Content") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )

                if (text.length > 1000) {
                    Text(
                        text = "Note: Large amounts of text may take longer to process",
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeConfig.AppColors.warning
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Advanced options section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Advanced Options",
                        style = MaterialTheme.typography.titleSmall,
                        color = ThemeConfig.AppColors.study
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = showAdvancedOptions,
                        onCheckedChange = { showAdvancedOptions = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ThemeConfig.AppColors.study,
                            checkedTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.size(36.dp)
                    )
                }

                AnimatedVisibility(visible = showAdvancedOptions) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Mind map depth slider
                        Text(
                            "Maximum Hierarchy Depth: $maxDepth",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = maxDepth.toFloat(),
                            onValueChange = { onMaxDepthChanged(it.toInt()) },
                            valueRange = 2f..6f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = ThemeConfig.AppColors.study,
                                activeTrackColor = ThemeConfig.AppColors.study
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Nodes per level slider
                        Text(
                            "Max Nodes Per Level: $maxNodesPerLevel",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = maxNodesPerLevel.toFloat(),
                            onValueChange = { onMaxNodesPerLevelChanged(it.toInt()) },
                            valueRange = 3f..10f,
                            steps = 6,
                            colors = SliderDefaults.colors(
                                thumbColor = ThemeConfig.AppColors.study,
                                activeTrackColor = ThemeConfig.AppColors.study
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Layout selection
                        Text("Mind Map Layout:", style = MaterialTheme.typography.bodySmall)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectableChip(
                                selected = selectedLayout == "tree",
                                onClick = { onSelectedLayoutChanged("tree") },
                                label = "Tree",
                                color = ThemeConfig.AppColors.study,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            SelectableChip(
                                selected = selectedLayout == "radial",
                                onClick = { onSelectedLayoutChanged("radial") },
                                label = "Radial",
                                color = ThemeConfig.AppColors.study,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            SelectableChip(
                                selected = selectedLayout == "hierarchical",
                                onClick = { onSelectedLayoutChanged("hierarchical") },
                                label = "Hierarchical",
                                color = ThemeConfig.AppColors.study,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        // Text summarization toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Smart Summarization",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = summarizeText,
                                onCheckedChange = { onSummarizeTextChanged(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ThemeConfig.AppColors.study,
                                    checkedTrackColor = ThemeConfig.AppColors.study.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAnalyze,
                enabled = !isGenerating && text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isGenerating) "Generating..." else "Generate Visual Mind Map",
                    textAlign = TextAlign.Center
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isGenerating,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text(if (isGenerating) "Please wait..." else "Cancel")
            }
        }
    )
}