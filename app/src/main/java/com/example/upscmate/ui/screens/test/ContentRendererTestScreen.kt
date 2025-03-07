package com.example.upscmate.ui.screens.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.components.content.ContentRendererFactory
import com.example.upscmate.util.syllabus.ContentBlock
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * A simple test screen to verify content renderers are working correctly
 * This is for development/testing only
 */
@Composable
fun ContentRendererTestScreen(
    rendererFactory: ContentRendererFactory
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Text(
            text = "Content Renderer Test",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        
        // Section title
        Text(
            text = "Testing Different Content Types",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(16.dp)
        )

        // Test Text Renderer
        SectionHeader("Text Content")
        rendererFactory.RenderContent(
            contentBlock = ContentBlock(
                type = "TEXT",
                content = "This is a **bold text** with *italic* formatting. \n\n## This is a heading\n\nThis is a paragraph with [a link](https://example.com).",
                metadata = null
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) { interaction ->
            // Handle content interactions
            println("Content interaction: $interaction")
        }
        
        // Test Image Renderer
        SectionHeader("Image Content")
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        rendererFactory.RenderContent(
            contentBlock = ContentBlock(
                type = "IMAGE",
                content = "https://picsum.photos/600/400",
                metadata = mapOf(
                    "caption" to "This is a sample image",
                    "attribution" to "Lorem Picsum"
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) { interaction ->
            println("Image interaction: $interaction")
        }

        // Test Flashcard Renderer
        SectionHeader("Flashcard Content")
        rendererFactory.RenderContent(
            contentBlock = ContentBlock(
                type = "FLASHCARD",
                content = "Q: What is the capital of India?|A: New Delhi",
                metadata = null
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) { interaction ->
            println("Flashcard interaction: $interaction")
        }

        // Test Quiz Renderer
        SectionHeader("Quiz Content")
        rendererFactory.RenderContent(
            contentBlock = ContentBlock(
                type = "QUIZ",
                content = """
                    {
                      "question": "Which of the following is NOT a fundamental right in India?",
                      "options": [
                        "Right to Equality",
                        "Right to Property",
                        "Right to Freedom",
                        "Right to Constitutional Remedies"
                      ],
                      "correctAnswer": 1,
                      "explanation": "The Right to Property was originally included as a fundamental right but was removed by the 44th Amendment in 1978. It is now a legal right under Article 300A."
                    }
                """.trimIndent(),
                metadata = null
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) { interaction ->
            println("Quiz interaction: $interaction")
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}