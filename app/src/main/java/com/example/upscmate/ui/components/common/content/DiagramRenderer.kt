package com.example.upscmate.ui.components.common.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.upscmate.data.model.syllabus.ContentBlock

/**
 * Renderer for diagram content (uses same logic as ImageContentRenderer)
 */
class DiagramRenderer : ContentRenderer {
    private val imageRenderer = ImageContentRenderer()
    
    override fun canRender(contentType: String): Boolean {
        return contentType == "DIAGRAM"
    }
    
    @Composable
    override fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    ) {
        // Just delegate to the ImageContentRenderer
        imageRenderer.Render(contentBlock, modifier, onInteraction)
    }
}