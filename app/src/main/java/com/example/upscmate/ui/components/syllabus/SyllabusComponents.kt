package com.example.upscmate.ui.components.syllabus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
* Re-exported syllabus components for backward compatibility
*/

// Export components from chapter package
@Composable
fun ChapterSection(
   chapterName: String,
   topics: List<Pair<String, List<String>>>,
   modifier: Modifier = Modifier,
   initiallyExpanded: Boolean = false,
   viewModel: com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel? = null,
   onSubtopicClick: ((String, String) -> Unit)? = null
) {
   com.example.upscmate.ui.components.syllabus.chapter.ChapterSection(
       chapterName = chapterName,
       topics = topics,
       modifier = modifier,
       initiallyExpanded = initiallyExpanded,
       viewModel = viewModel,
       onSubtopicClick = onSubtopicClick
   )
}

// Export components from topic package
@Composable
fun TopicProgressTracker(
   topicName: String,
   currentProgress: Float,
   onDismiss: () -> Unit,
   onProgressSelected: (Float) -> Unit
) {
   com.example.upscmate.ui.components.syllabus.topic.TopicProgressTracker(
       topicName = topicName,
       currentProgress = currentProgress,
       onDismiss = onDismiss,
       onProgressSelected = onProgressSelected
   )
}

@Composable
fun SubtopicProgressItem(
   subtopicName: String,
   progress: Float,
   onClick: () -> Unit
) {
   com.example.upscmate.ui.components.syllabus.topic.SubtopicProgressItem(
       subtopicName = subtopicName,
       progress = progress,
       onClick = onClick
   )
}

// Export components from progress package
@Composable
fun SimpleProgressBar(
   progress: Float,
   modifier: Modifier = Modifier,
   height: Int = 8,
   backgroundColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant,
   progressColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
   com.example.upscmate.ui.components.syllabus.progress.SimpleProgressBar(
       progress = progress,
       modifier = modifier,
       height = height,
       backgroundColor = backgroundColor,
       progressColor = progressColor
   )
}

@Composable
fun SimpleProgressBar(
   title: String,
   progress: Float,
   color: androidx.compose.ui.graphics.Color,
   modifier: Modifier = Modifier
) {
   com.example.upscmate.ui.components.syllabus.progress.SimpleProgressBar(
       title = title,
       progress = progress,
       color = color,
       modifier = modifier
   )
}

// Export components from cards package
@Composable
fun ProgressCard(
   title: String,
   progress: Float,
   modifier: Modifier = Modifier,
   color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
   onClick: (() -> Unit)? = null
) {
   com.example.upscmate.ui.components.syllabus.cards.ProgressCard(
       title = title,
       progress = progress,
       modifier = modifier,
       color = color,
       onClick = onClick
   )
}

@Composable
fun ChapterProgressItem(
   title: String,
   progress: Float,
   onClick: () -> Unit,
   modifier: Modifier = Modifier
) {
   com.example.upscmate.ui.components.syllabus.cards.ChapterProgressItem(
       title = title,
       progress = progress,
       onClick = onClick,
       modifier = modifier
   )
}

@Composable
fun ActionItem(
   title: String,
   subtitle: String,
   icon: androidx.compose.ui.graphics.vector.ImageVector,
   onClick: () -> Unit,
   color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary,
   modifier: Modifier = Modifier,
   showForwardIcon: Boolean = true,
   elevation: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Unspecified
) {
   com.example.upscmate.ui.components.syllabus.cards.ActionItem(
       title = title,
       subtitle = subtitle,
       icon = icon,
       onClick = onClick,
       color = color,
       modifier = modifier,
       showForwardIcon = showForwardIcon,
       elevation = elevation
   )
}

@Composable
fun SyllabusCard(
   title: String,
   subtitle: String,
   onClick: () -> Unit,
   modifier: Modifier = Modifier,
   progress: Float? = null
) {
   com.example.upscmate.ui.components.syllabus.cards.SyllabusCard(
       title = title,
       subtitle = subtitle,
       onClick = onClick,
       modifier = modifier,
       progress = progress
   )
}

@Composable
fun SyllabusSection(
   title: String,
   content: @Composable () -> Unit,
   modifier: Modifier = Modifier
) {
   com.example.upscmate.ui.components.syllabus.cards.SyllabusSection(
       title = title,
       content = content,
       modifier = modifier
   )
}

// Export components from header package
@Composable
fun SectionTitle(
   text: String,
   modifier: Modifier = Modifier,
   color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
   com.example.upscmate.ui.components.syllabus.header.SectionTitle(
       text = text,
       modifier = modifier,
       color = color
   )
}

@Composable
fun SyllabusTopBar(
   title: String,
   navController: androidx.navigation.NavController,
   showAiHelp: Boolean = true
) {
   com.example.upscmate.ui.components.syllabus.header.SyllabusTopBar(
       title = title,
       navController = navController
   )
}

@Composable
fun SyllabusTopBar(
   title: String,
   onBackClicked: () -> Unit,
   navController: androidx.navigation.NavController? = null
) {
   com.example.upscmate.ui.components.syllabus.header.SyllabusTopBar(
       title = title,
       onBackClicked = onBackClicked,
       navController = navController
   )
}