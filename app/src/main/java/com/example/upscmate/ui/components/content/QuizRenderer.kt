package com.example.upscmate.ui.components.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.util.syllabus.ContentBlock
import org.json.JSONObject
import java.util.UUID

/**
 * Renderer for quiz content
 */
class QuizRenderer : ContentRenderer {
    override fun canRender(contentType: String): Boolean {
        return contentType == "QUIZ"
    }
    
    @Composable
    override fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    ) {
        // Parse quiz content from JSON
        val content = contentBlock.content
        val quizJson = remember { JSONObject(content) }
        val question = remember { quizJson.optString("question", "No question provided") }
        val options = remember { 
            val jsonOptions = quizJson.optJSONArray("options") 
            val optionsList = mutableListOf<String>()
            if (jsonOptions != null) {
                for (i in 0 until jsonOptions.length()) {
                    optionsList.add(jsonOptions.optString(i))
                }
            }
            optionsList
        }
        val correctAnswerIndex = remember { quizJson.optInt("correctAnswer", -1) }
        val explanation = remember { quizJson.optString("explanation", "") }
        
        // Generate a stable ID for this quiz
        val quizId = remember { UUID.nameUUIDFromBytes(content.toByteArray()).toString() }
        
        // State
        var selectedOption by remember { mutableStateOf<Int?>(null) }
        var showExplanation by remember { mutableStateOf(false) }
        
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Question
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Options
                options.forEachIndexed { index, option ->
                    val isSelected = selectedOption == index
                    val isCorrect = index == correctAnswerIndex
                    val showResult = selectedOption != null
                    
                    val backgroundColor = when {
                        !showResult -> if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        isSelected && isCorrect -> Color(0xFF81C784) // Light green
                        isSelected && !isCorrect -> Color(0xFFE57373) // Light red
                        !isSelected && isCorrect && showExplanation -> Color(0xFFA5D6A7) // Very light green
                        else -> MaterialTheme.colorScheme.surface
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(backgroundColor)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(enabled = selectedOption == null) {
                                selectedOption = index
                                onInteraction(ContentInteraction.AnswerSelected(quizId, index))
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null // Handled by row clickable
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        )
                        
                        // Show correct/wrong icon if an option is selected
                        if (showResult && (isSelected || (isCorrect && showExplanation))) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = if (isCorrect) "Correct" else "Wrong",
                                tint = if (isCorrect) Color(0xFF388E3C) else Color(0xFFD32F2F)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Show explanation button
                if (selectedOption != null && !showExplanation && explanation.isNotEmpty()) {
                    Button(
                        onClick = { showExplanation = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Show Explanation")
                    }
                }
                
                // Explanation
                AnimatedVisibility(
                    visible = showExplanation,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Explanation:",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}