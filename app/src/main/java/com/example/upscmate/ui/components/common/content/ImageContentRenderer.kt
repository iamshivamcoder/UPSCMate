package com.example.upscmate.ui.components.common.content
import timber.log.Timber


import timber.log.Timber
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.upscmate.data.model.syllabus.ContentBlock
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.collections.get

/**
 * Renderer for image content
 */
class ImageContentRenderer : ContentRenderer {
    override fun canRender(contentType: String): Boolean {
        return contentType == "IMAGE" || contentType == "DIAGRAM"
    }
    
    @Composable
    override fun Render(
        contentBlock: ContentBlock,
        modifier: Modifier,
        onInteraction: (ContentInteraction) -> Unit
    ) {
        val content = contentBlock.content
        val metadata = contentBlock.metadata
        
        // Parse the metadata JSON string if available
        var caption: String? = null
        var attribution: String? = null
        
        try {
            when (metadata) {
                // Handle the case where metadata is a Map
                is Map<*, *> -> {
                    caption = metadata["caption"]?.toString()
                    attribution = metadata["attribution"]?.toString()
                }
                // Handle the case where metadata is a String (JSON)
                is String -> {
                    val jsonAdapter = Moshi.Builder()
                        .add(KotlinJsonAdapterFactory())
                        .build()
                        .adapter(Map::class.java)
                    
                    val metadataMap = jsonAdapter.fromJson(metadata)
                    caption = metadataMap?.get("caption")?.toString()
                    attribution = metadataMap?.get("attribution")?.toString()
                }
                // For other types, just log and ignore
                else -> {
                    if (metadata != null) {
                        Timber.d("ImageContentRenderer", "Unhandled metadata type: ${metadata::class.java.simpleName}")
                        Timber.tag("ImageContentRenderer").d("Unhandled metadata type: ${metadata::class.java.simpleName}")
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e("ImageContentRenderer", "Error parsing metadata: ${e.message}")
            Timber.tag("ImageContentRenderer").e("Error parsing metadata: ${e.message}")
        }
        
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clip(MaterialTheme.shapes.medium)
                    .border(1.dp, Color.Gray.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
                    .clickable { 
                        onInteraction(ContentInteraction.ZoomImage(content)) 
                    }
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(content)
                        .crossfade(true)
                        .build(),
                    contentDescription = caption ?: "Syllabus image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f/9f) // Default aspect ratio
                )
            }
            
            // Caption
            if (caption != null) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 8.dp, bottom = 4.dp)
                )
            }
            
            // Attribution
            if (attribution != null) {
                Text(
                    text = "Source: $attribution",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}