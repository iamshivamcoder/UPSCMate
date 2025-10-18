package com.example.upscmate.ui.components.common.content

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.upscmate.data.model.syllabus.ContentBlock

/**
 * Interface for content renderers that display different types of content
 * from the syllabus JSON structure
 */
interface ContentRenderer {
    /**
     * Determines if this renderer can handle the given content type
     * @param contentType The type of content to check
     * @return True if this renderer can handle the content type
     */
    fun canRender(contentType: String): Boolean
    
    /**
     * Renders the content in a Composable
     * @param contentBlock The content block to render
     * @param modifier Modifier for styling
     * @param onInteraction Callback for user interactions with the content
     */
    @Composable
    fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    )
}

/**
 * Represents user interactions with rendered content
 */
sealed class ContentInteraction {
    // Navigation interactions
    data class NavigateToResource(val url: String) : ContentInteraction()
    data class NavigateToTopic(val topicId: String) : ContentInteraction()
    
    // Quiz interactions
    data class AnswerSelected(val questionId: String, val selectedOptionIndex: Int) : ContentInteraction()
    data class CheckAnswer(val questionId: String) : ContentInteraction()
    
    // Flashcard interactions
    data class FlipCard(val cardId: String) : ContentInteraction()
    data class RateConfidence(val cardId: String, val confidenceLevel: Int) : ContentInteraction()
    
    // General interactions
    data class BookmarkContent(val contentId: String) : ContentInteraction()
    data class ShareContent(val contentId: String) : ContentInteraction()
    
    // Media interactions
    data class PlayMedia(val mediaUrl: String) : ContentInteraction()
    data class ZoomImage(val imageUrl: String) : ContentInteraction()
}