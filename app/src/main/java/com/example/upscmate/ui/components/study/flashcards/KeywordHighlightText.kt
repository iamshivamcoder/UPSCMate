package com.example.upscmate.ui.components.study.flashcards

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Displays text with highlighted keywords
 */
@Composable
fun KeywordHighlightText(
    text: String,
    keywords: List<String>,
    style: TextStyle,
    highlightColor: Color = ThemeConfig.AppColors.important,
    textAlign: TextAlign = TextAlign.Center,
    modifier: Modifier = Modifier
) {
    val annotatedText = buildAnnotatedString {
        append(text)
        
        // If no keywords, just return the plain text
        if (keywords.isEmpty()) return@buildAnnotatedString
        
        // Create highlighting for each keyword
        keywords.forEach { keyword ->
            // For each keyword, find all occurrences and highlight them
            val keywordRegex = if (keyword.length > 3) {
                // Use word boundaries for more accurate matching of complete words
                "\\b${Regex.escape(keyword)}\\b".toRegex(RegexOption.IGNORE_CASE)
            } else {
                // For very short keywords, use exact matching
                Regex.escape(keyword).toRegex(RegexOption.IGNORE_CASE)
            }
            
            val matches = keywordRegex.findAll(text)
            
            matches.forEach { matchResult ->
                // Apply styling to each match
                addStyle(
                    style = SpanStyle(
                        color = highlightColor,
                        fontWeight = FontWeight.Bold,
                        background = highlightColor.copy(alpha = 0.1f)
                    ),
                    start = matchResult.range.first,
                    end = matchResult.range.last + 1
                )
            }
        }
    }
    
    Text(
        text = annotatedText,
        style = style,
        textAlign = textAlign,
        modifier = modifier
    )
}