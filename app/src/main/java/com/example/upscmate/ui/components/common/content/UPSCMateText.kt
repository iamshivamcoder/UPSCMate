package com.example.upscmate.ui.components.common.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.UPSCMateTextStyles
import androidx.compose.runtime.getValue

/**
 * A collection of typographically styled text components for UPSC content
 * 
 * These components make it easy to use consistent typography throughout the app
 * by providing pre-styled composables for different content types.
 */
object UPSCMateText {
    
    /**
     * Text styled for questions in exams and practice tests
     */
    @Composable
    fun Question(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.questionText,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Text styled for explanations and detailed content
     */
    @Composable
    fun Explanation(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.explanationText,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Text styled for study notes and condensed information
     */
    @Composable
    fun StudyNote(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.studyNoteText,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Text styled for flashcard titles
     */
    @Composable
    fun FlashcardTitle(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = TextAlign.Center,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.flashcardTitle,
            modifier = modifier.fillMaxWidth(),
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Text styled for flashcard content
     */
    @Composable
    fun FlashcardContent(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.flashcardContent,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Text styled for quotes and academic citations
     */
    @Composable
    fun Quote(
        text: String,
        author: String? = null,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = modifier) {
            Text(
                text = text,
                style = UPSCMateTextStyles.quoteText,
                textAlign = textAlign,
                color = color
            )
            
            if (author != null) {
                Text(
                    text = "- $author",
                    style = UPSCMateTextStyles.flashcardContent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = TextAlign.End,
                    color = color
                )
            }
        }
    }
    
    /**
     * Text styled for important facts or key points
     */
    @Composable
    fun KeyPoint(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface,
        highlighted: Boolean = false,
        highlightColor: Color = ThemeConfig.AppColors.important
    ) {
        if (highlighted) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(modifier)
                    .background(
                        color = highlightColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = highlightColor.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = text,
                    style = UPSCMateTextStyles.keyPointText,
                    textAlign = textAlign,
                    color = color
                )
            }
        } else {
            Text(
                text = text,
                style = UPSCMateTextStyles.keyPointText,
                modifier = modifier,
                textAlign = textAlign,
                color = color
            )
        }
    }
    
    /**
     * Text styled for statistics and numbers
     */
    @Composable
    fun Statistics(
        text: String,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = UPSCMateTextStyles.statisticsText,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
    
    /**
     * Helper function to apply any UPSCMate text style by name
     */
    @Composable
    fun Styled(
        text: String,
        style: TextStyle,
        modifier: Modifier = Modifier,
        textAlign: TextAlign? = null,
        color: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            style = style,
            modifier = modifier,
            textAlign = textAlign,
            color = color
        )
    }
}