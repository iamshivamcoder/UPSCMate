package com.example.upscmate.ui.components.common.content

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.syllabus.ContentBlock

/**
 * A component that renders multiple content blocks from a syllabus subtopic
 */
@Composable
fun ContentSection(
    title: String,
    contentBlocks: List<ContentBlock>,
    modifier: Modifier = Modifier,
    rendererFactory: ContentRendererFactory,
    onInteraction: (ContentInteraction) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // PERFORMANCE: Omit key if no stable unique identifier is available to use positional index.
            items(contentBlocks) { contentBlock ->
                rendererFactory.RenderContent(
                    contentBlock = contentBlock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    onInteraction = onInteraction
                )
            }
        }
    }
}

/**
 * A component that renders a single content block
 */
@Composable
fun ContentBlock(
    contentBlock: ContentBlock,
    modifier: Modifier = Modifier,
    rendererFactory: ContentRendererFactory,
    onInteraction: (ContentInteraction) -> Unit = {}
) {
    val contentType = contentBlock.type
    val renderer = remember(contentType) { rendererFactory.getRendererForType(contentType) }
    
    renderer?.Render(
        contentBlock = contentBlock,
        modifier = modifier,
        onInteraction = onInteraction
    )
}