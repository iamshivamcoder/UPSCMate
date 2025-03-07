package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.content.ContentInteraction
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.ui.components.content.ContentSection
import com.example.upscmate.util.syllabus.ContentBlock

/**
 * Component for rendering rich content for a syllabus topic
 */
@Composable
fun TopicContentRenderer(
    title: String,
    description: String?,
    contentBlocks: List<ContentBlock>,
    rendererFactory: ContentRendererFactory,
    modifier: Modifier = Modifier,
    onInteraction: (ContentInteraction) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Topic title
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        // Description if available
        if (!description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        // Content section
        if (contentBlocks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ContentSection(
                title = "Content",
                contentBlocks = contentBlocks,
                rendererFactory = rendererFactory,
                onInteraction = onInteraction
            )
        }
    }
}