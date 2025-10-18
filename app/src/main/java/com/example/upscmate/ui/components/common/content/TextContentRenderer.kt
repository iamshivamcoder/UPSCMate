package com.example.upscmate.ui.components.common.content

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.syllabus.ContentBlock

/**
 * Renderer for text content with basic formatting support
 */
class TextContentRenderer : ContentRenderer {
    override fun canRender(contentType: String): Boolean {
        return contentType == "TEXT"
    }
    
    @Composable
    override fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    ) {
        val content = contentBlock.content
        RenderSimpleText(content, modifier)
    }
    
    @Composable
    private fun RenderSimpleText(content: String, modifier: Modifier) {
        // Simple text rendering without markdown support
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge,
            modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}