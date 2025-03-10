package com.example.upscmate.ui.components.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.theme.AppSpacing
import com.example.upscmate.ui.theme.BackwardCompatColors
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Consolidated syllabus UI components for the UPSCMate app
 */

/**
 * Advanced syllabus components that integrate with ViewModel for progress tracking
 */

@Composable
fun ChapterSection(
    chapterName: String,
    topics: List<Pair<String, List<String>>>,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
    viewModel: SyllabusViewModel? = null,
    onSubtopicClick: ((String, String) -> Unit)? = null
) {
    var isExpanded by remember { mutableStateOf(initiallyExpanded) }
    var selectedSubtopic by remember { mutableStateOf<String?>(null) }
    var selectedTopicId by remember { mutableStateOf<Long?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val topicProgressMap by viewModel?.topicProgressMap?.collectAsState() ?: remember { mutableStateOf(emptyMap<Long, Float>()) }
    val subtopicProgress = remember { mutableStateMapOf<String, Float>() }

    LaunchedEffect(topicProgressMap) {
        topics.forEach { (topicName, subtopics) ->
            coroutineScope.launch {
                val topic = viewModel?.getTopicByName(topicName)
                if (topic != null) {
                    val progress = topicProgressMap[topic.id] ?: 0f
                    subtopics.forEach { subtopic ->
                        subtopicProgress[subtopic] = progress
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chapterName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ThemeConfig.AppColors.study,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    topics.forEach { (topic, subtopics) ->
                        TopicGroup(
                            topicName = topic,
                            subtopics = subtopics,
                            subtopicProgress = subtopicProgress,
                            onSubtopicClick = { subtopic, topicId ->
                                if (onSubtopicClick != null) {
                                    onSubtopicClick(topic, subtopic)
                                } else {
                                    selectedSubtopic = subtopic
                                    selectedTopicId = topicId
                                }
                            },
                            viewModel = viewModel,
                            coroutineScope = coroutineScope
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (onSubtopicClick == null && selectedSubtopic != null && selectedTopicId != null) {
        val currentProgress = subtopicProgress[selectedSubtopic] ?: 0f

        TopicProgressTracker(
            topicName = selectedSubtopic!!,
            currentProgress = currentProgress,
            viewModel = viewModel,
            onDismiss = {
                selectedSubtopic = null
                selectedTopicId = null
            },
            onProgressSelected = { progress: Float ->
                subtopicProgress[selectedSubtopic!!] = progress

                viewModel?.let { vm ->
                    selectedTopicId?.let { _ ->
                        val mainTopic = selectedSubtopic!!.substringBefore(':')

                        coroutineScope.launch {
                            try {
                                val realTopic = vm.getTopicByName(mainTopic)
                                // Use updateTopicProgressByName to update progress
                                vm.updateTopicProgressByName(mainTopic, progress)

                                // Refresh topics to ensure UI is updated with the latest progress
                                vm.onEvent(SyllabusEvent.RefreshTopics)
                            } catch (e: Exception) {
                                android.util.Log.e("SyllabusTracking", "Error updating topic: ${e.message}")
                            }
                        }
                    }
                }

                selectedSubtopic = null
                selectedTopicId = null
            }
        )
    }
}

@Composable
private fun TopicGroup(
    topicName: String,
    subtopics: List<String>,
    subtopicProgress: SnapshotStateMap<String, Float>,
    onSubtopicClick: (String, Long) -> Unit,
    viewModel: SyllabusViewModel? = null,
    coroutineScope: CoroutineScope
) {
    var isExpanded by remember { mutableStateOf(true) }
    val topicProgressMap by viewModel?.topicProgressMap?.collectAsState() ?: remember { mutableStateOf(emptyMap<Long, Float>()) }
    var topic by remember { mutableStateOf<Topic?>(null) }
    val topicId = remember(topic) { topic?.id ?: topicName.hashCode().toLong() }

    LaunchedEffect(topicName, topicId) {
        android.util.Log.d("TopicGroup", "Displaying topic: $topicName with ID: $topicId")

        coroutineScope.launch {
            val loadedTopic = viewModel?.getTopicByName(topicName)
            topic = loadedTopic

            if (loadedTopic != null) {
                val progress = loadedTopic.overallProgress
                android.util.Log.d("TopicGroup", "Found in database with progress: $progress")
            }
            else {
                android.util.Log.d("TopicGroup", "Not found in database, using hash ID")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
            .padding(12.dp)
    ) {
        // Topic header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topicName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Icon(
                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Subtopics list
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subtopics.forEach { subtopic ->
                    val topicProgress = topic?.let {
                        topicProgressMap[it.id] ?: it.overallProgress
                    } ?: 0f

                    SubtopicProgressItem(
                        subtopicName = subtopic,
                        progress = subtopicProgress[subtopic] ?: topicProgress,
                        onClick = { onSubtopicClick(subtopic, topicId) }
                    )
                }
            }
        }
    }
}

@Composable
fun TopicProgressTracker(
    topicName: String,
    currentProgress: Float,
    viewModel: SyllabusViewModel? = null,
    onDismiss: () -> Unit,
    onProgressSelected: (Float) -> Unit
) {
    val options = listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f)
    val labels = listOf("0%", "25%", "50%", "75%", "100%")
   
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Update Progress",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.bodyLarge
                )
                
                Text(
                    text = "Current progress: ${(currentProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Select new progress:",
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    options.forEachIndexed { index, progress ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RadioButton(
                                selected = currentProgress == progress,
                                onClick = { onProgressSelected(progress) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = labels[index],
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
fun SubtopicProgressItem(
    subtopicName: String,
    progress: Float,
    onClick: () -> Unit
) {
    val isPlaceholder = subtopicName == "No details available"
   
    val progressColor = when {
        isPlaceholder -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        progress >= 1f -> BackwardCompatColors.completed
        progress >= 0.5f -> BackwardCompatColors.good
        progress >= 0.25f -> BackwardCompatColors.in_progress
        else -> BackwardCompatColors.not_started
    }

    val progressText = remember(progress) { "${(progress * 100).toInt()}%" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isPlaceholder) 
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.05f)
                else 
                    progressColor.copy(alpha = 0.05f)
            )
            .clickable(onClick = onClick, enabled = !isPlaceholder)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isPlaceholder) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxSize(),
                    color = progressColor,
                    trackColor = progressColor.copy(alpha = 0.1f),
                    strokeWidth = 4.dp
                )
                
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = progressColor,
                    modifier = Modifier.padding(2.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
        } else {
            Spacer(modifier = Modifier.width(70.dp))
        }
        
        Text(
            text = subtopicName,
            style = MaterialTheme.typography.titleMedium,
            color = if (isPlaceholder) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                   else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        )
        
        if (isPlaceholder) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Content unavailable",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

/*
* PROGRESS INDICATORS
*/

@Composable
fun SimpleProgressBar(
   progress: Float,
   modifier: Modifier = Modifier,
   height: Int = 8,
   backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
   progressColor: Color = MaterialTheme.colorScheme.primary
) {
   Box(
       modifier = modifier
           .height(height.dp)
           .clip(RoundedCornerShape(height / 2))
           .background(backgroundColor)
   ) {
       Box(
           modifier = Modifier
               .fillMaxHeight()
               .fillMaxWidth(progress.coerceIn(0f, 1f))
               .clip(RoundedCornerShape(height / 2))
               .background(progressColor)
       )
   }
}

@Composable
fun SimpleProgressBar(
   title: String,
   progress: Float,
   color: Color,
   modifier: Modifier = Modifier
) {
   val progressPercent = remember(progress) { (progress * 100).toInt() }
   
   Column(modifier = modifier.fillMaxWidth()) {
       Row(
           modifier = Modifier.fillMaxWidth(),
           horizontalArrangement = Arrangement.SpaceBetween,
           verticalAlignment = Alignment.CenterVertically
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.bodyLarge,
               color = colorScheme.onSurface
           )
           Text(
               text = "$progressPercent%",
               style = MaterialTheme.typography.bodyMedium.copy(
                   fontWeight = FontWeight.Bold
               ),
               color = color
           )
       }

       Spacer(modifier = Modifier.height(4.dp))

       Box(
           modifier = Modifier
               .fillMaxWidth()
               .height(8.dp)
               .clip(RoundedCornerShape(4.dp))
               .background(color.copy(alpha = 0.1f))
       ) {
           Box(
               modifier = Modifier
                   .fillMaxHeight()
                   .fillMaxWidth(progress)
                   .clip(RoundedCornerShape(4.dp))
                   .background(
                       brush = Brush.horizontalGradient(
                           colors = listOf(
                               color,
                               color.copy(alpha = 0.8f),
                               color.copy(alpha = 0.9f),
                               color
                           ),
                           startX = 0f,
                           endX = 300f
                       )
                   )
           )
       }
   }
}

/*
* CARDS AND CONTAINERS
*/

@Composable
fun ProgressCard(
   title: String,
   progress: Float,
   modifier: Modifier = Modifier,
   color: Color = colorScheme.primary,
   onClick: (() -> Unit)? = null
) {
   val progressPercent = remember(progress) { (progress * 100).toInt() }
   
   Card(
       modifier = modifier
           .fillMaxWidth()
           .let { if (onClick != null) it.clickable(onClick = onClick) else it },
       colors = CardDefaults.cardColors(
           containerColor = colorScheme.surface
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(8.dp)
       ) {
           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text(
                   text = title,
                   style = MaterialTheme.typography.titleMedium,
                   color = colorScheme.onSurface
               )
               
               Text(
                   text = "$progressPercent%",
                   style = MaterialTheme.typography.bodyMedium,
                   color = color
               )
           }
           
           LinearProgressIndicator(
               progress = { progress },
               modifier = Modifier.fillMaxWidth(),
               color = color,
               trackColor = color.copy(alpha = 0.1f)
           )
       }
   }
}

@Composable
fun ChapterProgressItem(
   title: String,
   progress: Float,
   onClick: () -> Unit,
   modifier: Modifier = Modifier
) {
   Card(
       onClick = onClick,
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.cardColors(
           containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
       )
   ) {
       Column(
           modifier = Modifier.padding(AppSpacing.medium)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleMedium,
               color = MaterialTheme.colorScheme.onSurface,
               fontWeight = FontWeight.SemiBold
           )
           
           Spacer(modifier = Modifier.height(AppSpacing.small))
           
           Row(
               verticalAlignment = Alignment.CenterVertically
           ) {
               SimpleProgressBar(
                   progress = progress,
                   progressColor = MaterialTheme.colorScheme.primary,
                   modifier = Modifier
                       .weight(1f)
                       .height(8.dp)
               )
               
               Spacer(modifier = Modifier.width(AppSpacing.medium))
               
               Text(
                   text = "${(progress * 100).toInt()}%",
                   style = MaterialTheme.typography.bodySmall,
                   color = MaterialTheme.colorScheme.primary,
                   fontWeight = FontWeight.Bold
               )
           }
       }
   }
}

@Composable
fun ActionItem(
   title: String,
   subtitle: String,
   icon: ImageVector,
   onClick: () -> Unit,
   color: Color = colorScheme.primary,
   modifier: Modifier = Modifier,
   showForwardIcon: Boolean = true,
   elevation: Dp = 0.dp
) {
   Card(
       modifier = modifier
           .fillMaxWidth()
           .clickable(onClick = onClick),
       colors = CardDefaults.cardColors(
           containerColor = color.copy(alpha = 0.1f)
       ),
       elevation = if (elevation > 0.dp) CardDefaults.cardElevation(defaultElevation = elevation) else CardDefaults.cardElevation()
   ) {
       Row(
           modifier = Modifier
               .padding(16.dp)
               .fillMaxWidth(),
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
                   color = colorScheme.onSurface
               )
               
               Text(
                   text = subtitle,
                   style = MaterialTheme.typography.bodyMedium,
                   color = colorScheme.onSurfaceVariant
               )
           }
           
           if (showForwardIcon) {
               Icon(
                   imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                   contentDescription = null,
                   tint = color,
                   modifier = Modifier.size(20.dp)
               )
           }
       }
   }
}

@Composable
fun SyllabusCard(
   title: String,
   subtitle: String,
   onClick: () -> Unit,
   modifier: Modifier = Modifier,
   progress: Float? = null
) {
   Card(
       modifier = modifier
           .fillMaxWidth()
           .clickable(onClick = onClick),
       colors = CardDefaults.cardColors(
           containerColor = ThemeConfig.AppColors.getSurfaceColor(0),
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleMedium,
               color = ThemeConfig.AppColors.study
           )
           
           Text(
               text = subtitle,
               style = MaterialTheme.typography.bodyMedium,
               color = MaterialTheme.colorScheme.onSurfaceVariant
           )
           
           if (progress != null) {
               Spacer(modifier = Modifier.height(8.dp))
               LinearProgressIndicator(
                   progress = { progress },
                   modifier = Modifier.fillMaxWidth(),
                   color = ThemeConfig.AppColors.study,
                   trackColor = ThemeConfig.AppColors.study.copy(alpha = 0.1f)
               )
           }
       }
   }
}

@Composable
fun SyllabusSection(
   title: String,
   content: @Composable () -> Unit,
   modifier: Modifier = Modifier
) {
   ElevatedCard(
       modifier = modifier.fillMaxWidth(),
       colors = CardDefaults.elevatedCardColors(
           containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
       )
   ) {
       Column(
           modifier = Modifier.padding(16.dp),
           verticalArrangement = Arrangement.spacedBy(8.dp)
       ) {
           Text(
               text = title,
               style = MaterialTheme.typography.titleLarge,
               color = ThemeConfig.AppColors.study
           )
           
           Spacer(modifier = Modifier.height(8.dp))
           content()
       }
   }
}

/*
* HEADERS AND NAVIGATION
*/

@Composable
fun SectionTitle(
   text: String,
   modifier: Modifier = Modifier,
   color: Color = colorScheme.primary
) {
   Text(
       text = text,
       style = MaterialTheme.typography.titleLarge.copy(
           fontWeight = FontWeight.Bold
       ),
       color = color,
       modifier = modifier.padding(bottom = 8.dp)
   )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusTopBar(
    title: String,
    navController: NavController,
    showAiHelp: Boolean = true
) {
   TopAppBar(
       title = { 
           Text(
               title, 
               maxLines = 1, 
               overflow = TextOverflow.Ellipsis,
               color = ThemeConfig.AppColors.study
           ) 
       },
       navigationIcon = {
           IconButton(onClick = { navController.navigateUp() }) {
               Icon(
                   imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                   contentDescription = "Back",
                   tint = ThemeConfig.AppColors.study
               )
           }
       },
       actions = {
           if (showAiHelp) {
               IconButton(onClick = { /* AI Help implementation */ }) {
                   Icon(
                       Icons.Filled.AutoAwesome, 
                       contentDescription = "AI Help",
                       tint = ThemeConfig.AppColors.study
                   )
               }
           }
       },
       colors = TopAppBarDefaults.topAppBarColors(
           containerColor = colorScheme.surface
       )
   )
}

@Composable
fun SyllabusTopBar(
   title: String,
   onBackClicked: () -> Unit,
   progress: Float? = null,
   modifier: Modifier = Modifier
) {
   Surface(
       modifier = modifier.fillMaxWidth(),
       color = MaterialTheme.colorScheme.surface,
       shadowElevation = 4.dp
   ) {
       Column(modifier = Modifier.fillMaxWidth()) {
           Row(
               verticalAlignment = Alignment.CenterVertically,
               modifier = Modifier.padding(AppSpacing.medium)
           ) {
               IconButton(
                   onClick = onBackClicked,
                   modifier = Modifier.size(48.dp)
               ) {
                   Icon(
                       imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                       contentDescription = "Back",
                       tint = MaterialTheme.colorScheme.onSurface
                   )
               }
               
               Spacer(modifier = Modifier.width(AppSpacing.small))
               
               Text(
                   text = title,
                   style = MaterialTheme.typography.titleLarge.copy(
                       fontWeight = FontWeight.Bold
                   ),
                   color = MaterialTheme.colorScheme.onSurface
               )
           }
           
           if (progress != null) {
               SimpleProgressBar(
                   progress = progress,
                   progressColor = MaterialTheme.colorScheme.primary,
                   modifier = Modifier.fillMaxWidth()
               )
           }
       }
   }
}

/*
* SELECTORS AND FILTERS
*/
