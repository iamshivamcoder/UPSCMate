package com.example.upscmate.ui.components.content

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.syllabus.ContentBlock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Factory that provides appropriate renderers for different content types
 */
@Singleton
class ContentRendererFactory @Inject constructor() {
    // List of all available content renderers
    private val renderers = listOf(
        TextContentRenderer(),
        ImageContentRenderer(),
        FlashcardRenderer(),
        QuizRenderer(),
        DiagramRenderer()
    )

    /**
     * Find an appropriate renderer for the given content type
     * @param contentType Type of content to render (TEXT, IMAGE, etc.)
     * @return A ContentRenderer that can handle this content type, or null if none found
     */
    fun getRendererForType(contentType: String): ContentRenderer? {
        // First, try to match the exact type
        return renderers.find { it.canRender(contentType) }
            // If no exact match found, default to TextContentRenderer for text-like content
            ?: if (contentType == "topic" || contentType.contains("text", ignoreCase = true)) {
                TextContentRenderer()
            } else {
                null
            }
    }

    /**
     * Render a content block with the appropriate renderer
     * @param contentBlock The content block to render
     * @param modifier Modifier for styling
     * @param onInteraction Callback for user interactions with the content
     */
    @Composable
    fun RenderContent(
        contentBlock: ContentBlock,
        modifier: Modifier = Modifier,
        onInteraction: (ContentInteraction) -> Unit = {}
    ) {
        val contentType = contentBlock.type
        val renderer = remember(contentType) { getRendererForType(contentType) }
        
        renderer?.Render(
            contentBlock = contentBlock,
            modifier = modifier,
            onInteraction = onInteraction
        ) ?: FallbackRenderer(contentType, contentBlock.content, modifier)
    }
    
    /**
     * Fallback renderer for when no appropriate renderer is found
     */
    @Composable
    private fun FallbackRenderer(contentType: String, content: String, modifier: Modifier) {
       // Try to provide some useful content even for unsupported types
       when {
           contentType.equals("topic", ignoreCase = true) -> {
               androidx.compose.material3.Text(
                   text = content,
                   style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                   modifier = modifier.padding(16.dp)
               )
           }
           else -> {
               androidx.compose.material3.Text(
                   text = "Unsupported content type: $contentType\nContent: $content",
                   style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                   modifier = modifier.padding(16.dp)
               )
           }
       }
    }
}