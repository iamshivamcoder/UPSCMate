package com.example.upscmate.ui.components.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Common components for the Practice screens
 */

/**
* Consolidated practice components for the UPSCMate app
* 
* This file contains common UI components used in the practice section,
* including question displays, answer options, and feedback elements.
*/

// PRACTICE INDICATORS

@Composable
fun PracticeProgressIndicator(
   currentQuestion: Int,
   totalQuestions: Int,
   modifier: Modifier = Modifier
) {
   Column(modifier = modifier) {
       Row(
           modifier = Modifier.fillMaxWidth(),
           horizontalArrangement = Arrangement.SpaceBetween,
           verticalAlignment = Alignment.CenterVertically
       ) {
           Text(
               text = "Question $currentQuestion of $totalQuestions",
               style = MaterialTheme.typography.labelMedium,
               color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
           )
           
           Text(
               text = "${((currentQuestion.toFloat() / totalQuestions) * 100).toInt()}%",
               style = MaterialTheme.typography.labelMedium,
               color = MaterialTheme.colorScheme.primary
           )
       }
       
       Spacer(modifier = Modifier.height(AppSpacing.xSmall))
       
       LinearProgressIndicator(
           progress = { currentQuestion.toFloat() / totalQuestions },
           modifier = Modifier.fillMaxWidth(),
           color = ThemeConfig.AppColors.practice,
           trackColor = MaterialTheme.colorScheme.surfaceVariant
       )
   }
}

@Composable
fun QuestionDifficultyIndicator(
   difficulty: String,
   modifier: Modifier = Modifier
) {
   val (color, label) = when (difficulty.lowercase()) {
       "easy" -> Pair(ThemeConfig.AppColors.success, "Easy")
       "medium" -> Pair(ThemeConfig.AppColors.warning, "Medium")
       "hard" -> Pair(ThemeConfig.AppColors.error, "Hard")
       else -> Pair(MaterialTheme.colorScheme.primary, "Unknown")
   }
   
   Surface(
       color = color.copy(alpha = 0.1f),
       shape = RoundedCornerShape(16.dp),
       modifier = modifier
   ) {
       Text(
           text = label,
           style = MaterialTheme.typography.labelSmall,
           color = color,
           modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
       )
   }
}

// ANSWER CHOICE COMPONENTS

@Composable
fun AnswerChoiceItem(
   text: String,
   identifier: String,
   isSelected: Boolean,
   isCorrect: Boolean? = null,
   onClick: () -> Unit,
   modifier: Modifier = Modifier
) {
   val backgroundColor = when {
       isCorrect == true -> ThemeConfig.AppColors.success.copy(alpha = 0.15f)
       isCorrect == false -> ThemeConfig.AppColors.error.copy(alpha = 0.15f)
       isSelected -> MaterialTheme.colorScheme.primaryContainer
       else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
   }
   
   val borderColor = when {
       isCorrect == true -> ThemeConfig.AppColors.success
       isCorrect == false -> ThemeConfig.AppColors.error
       isSelected -> MaterialTheme.colorScheme.primary
       else -> Color.Transparent
   }
   
   val contentColor = when {
       isCorrect == true -> ThemeConfig.AppColors.success
       isCorrect == false -> ThemeConfig.AppColors.error
       isSelected -> MaterialTheme.colorScheme.primary
       else -> MaterialTheme.colorScheme.onSurfaceVariant
   }
   
   Surface(
       onClick = onClick,
       modifier = modifier
           .fillMaxWidth()
           .border(
               border = BorderStroke(
                   width = if (isSelected || isCorrect != null) 1.dp else 0.dp,
                   color = borderColor
               ),
               shape = RoundedCornerShape(12.dp)
           ),
       shape = RoundedCornerShape(12.dp),
       color = backgroundColor
   ) {
       Row(
           modifier = Modifier.padding(AppSpacing.medium),
           verticalAlignment = Alignment.CenterVertically
       ) {
           // Option identifier (A, B, C, D)
           Box(
               modifier = Modifier
                   .size(32.dp)
                   .background(
                       color = contentColor.copy(alpha = 0.1f),
                       shape = CircleShape
                   ),
               contentAlignment = Alignment.Center
           ) {
               Text(
                   text = identifier,
                   style = MaterialTheme.typography.titleSmall,
                   color = contentColor
               )
           }
           
           Spacer(modifier = Modifier.width(AppSpacing.medium))
           
           // Option text
           Text(
               text = text,
               style = MaterialTheme.typography.bodyMedium,
               color = contentColor,
               modifier = Modifier.weight(1f)
           )
           
           // Display check/close icon when answer is revealed
           if (isCorrect != null) {
               Spacer(modifier = Modifier.width(AppSpacing.medium))
               Icon(
                   imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                   contentDescription = if (isCorrect) "Correct" else "Incorrect",
                   tint = if (isCorrect) ThemeConfig.AppColors.success else ThemeConfig.AppColors.error
               )
           }
       }
   }
}

// EXPLANATION COMPONENTS

@Composable
fun AnswerExplanation(
   explanation: String,
   isVisible: Boolean = true,
   modifier: Modifier = Modifier
) {
   AnimatedVisibility(
       visible = isVisible,
       enter = fadeIn() + expandVertically(),
       exit = fadeOut() + shrinkVertically()
   ) {
       Card(
           modifier = modifier.fillMaxWidth(),
           colors = CardDefaults.cardColors(
               containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
           ),
           shape = RoundedCornerShape(12.dp)
       ) {
           Column(
               modifier = Modifier.padding(AppSpacing.medium)
           ) {
               Text(
                   text = "Explanation",
                   style = MaterialTheme.typography.titleSmall.copy(
                       fontWeight = FontWeight.Bold
                   ),
                   color = MaterialTheme.colorScheme.primary
               )
               
               Spacer(modifier = Modifier.height(AppSpacing.small))
               
               Text(
                   text = explanation,
                   style = MaterialTheme.typography.bodyMedium,
                   color = MaterialTheme.colorScheme.onSurfaceVariant
               )
           }
       }
   }
}

@Composable
fun PracticeResultSummary(
   correctAnswers: Int,
   totalQuestions: Int,
   timeTaken: String? = null,
   modifier: Modifier = Modifier
) {
   val percentage = (correctAnswers.toFloat() / totalQuestions) * 100
   val color = when {
       percentage >= 80 -> ThemeConfig.AppColors.success
       percentage >= 60 -> ThemeConfig.AppColors.warning
       else -> ThemeConfig.AppColors.error
   }
   
   Card(
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.cardColors(
           containerColor = color.copy(alpha = 0.1f)
       )
   ) {
       Column(
           modifier = Modifier.padding(AppSpacing.medium),
           horizontalAlignment = Alignment.CenterHorizontally
       ) {
           Text(
               text = "Practice Completed",
               style = MaterialTheme.typography.titleMedium,
               color = color
           )
           
           Spacer(modifier = Modifier.height(AppSpacing.medium))
           
           Text(
               text = "${percentage.toInt()}%",
               style = MaterialTheme.typography.displayMedium.copy(
                   fontWeight = FontWeight.Bold
               ),
               color = color
           )
           
           Text(
               text = "$correctAnswers of $totalQuestions correct",
               style = MaterialTheme.typography.titleSmall,
               color = color
           )
           
           if (timeTaken != null) {
               Spacer(modifier = Modifier.height(AppSpacing.small))
               
               Text(
                   text = "Time: $timeTaken",
                   style = MaterialTheme.typography.bodyMedium,
                   color = color.copy(alpha = 0.7f)
               )
           }
       }
   }
}

@Composable
fun PracticeActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ThemeConfig.AppColors.practice
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        )
    ) {
        Text(text)
    }
}

@Composable
fun EnhancedLearningMethodItem(
    title: String,
    description: String,
    stats: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = color.copy(alpha = 0.7f)
                )
                Text(
                    text = stats,
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = color.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun SubjectPerformanceCard(
    subject: String,
    performance: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ThemeConfig.AppColors.practice.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = ThemeConfig.AppColors.practice
            )
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        color = ThemeConfig.AppColors.practice.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(2.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(performance)
                        .fillMaxHeight()
                        .background(
                            color = ThemeConfig.AppColors.practice,
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
            
            Text(
                text = "${(performance * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = ThemeConfig.AppColors.practice
            )
        }
    }
}