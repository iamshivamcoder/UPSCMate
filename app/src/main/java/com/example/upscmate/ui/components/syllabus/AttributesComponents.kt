package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import timber.log.Timber

/**
 * Enhanced content display component that can handle both legacy and attribute-based content
 * 
 * @param subtopicJson JSON string containing either:
 *                    - subSubtopics array with attributes, or
 *                    - legacy content
 */
@Composable
fun EnhancedSubtopicContent(
    subtopicJson: String,
    modifier: Modifier = Modifier
) {
    val contentData = remember(subtopicJson) {
        try {
            val jsonObject = JSONObject(subtopicJson)
            
            // Check if this uses the new attributes format with subSubtopics
            if (jsonObject.has("subSubtopics")) {
                val subSubtopics = mutableListOf<SubSubtopicData>()
                val subSubtopicsArray = jsonObject.optJSONArray("subSubtopics") ?: JSONArray()
                
                // Parse all subSubtopics with their attributes
                for (i in 0 until subSubtopicsArray.length()) {
                    val subSubtopic = subSubtopicsArray.optJSONObject(i)
                    if (subSubtopic != null) {
                        val name = subSubtopic.optString("name", "")
                        val attributesArray = subSubtopic.optJSONArray("attributes")
                        val attributes = mutableListOf<String>()
                        
                        if (attributesArray != null) {
                            for (j in 0 until attributesArray.length()) {
                                attributes.add(attributesArray.optString(j, ""))
                            }
                        }
                        
                        subSubtopics.add(SubSubtopicData(name, attributes))
                    }
                }
                
                ContentData.SubSubtopicsWithAttributes(subSubtopics)
            } 
            // Legacy format with simple content
            else if (jsonObject.has("content")) {
                ContentData.SimpleContent(jsonObject.optString("content", ""))
            } else {
                ContentData.Empty
            }
        } catch (e: Exception) {
            Timber.e(e, "Error parsing subtopic JSON")
            ContentData.Error(e.message ?: "Unknown error parsing content")
        }
    }
    
    Column(modifier = modifier) {
        when (contentData) {
            is ContentData.SubSubtopicsWithAttributes -> {
                if (contentData.subSubtopics.isEmpty()) {
                    Text(
                        text = "No attributes found",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    contentData.subSubtopics.forEach { subSubtopic ->
                        GroupedAttributesList(
                            name = subSubtopic.name,
                            attributes = subSubtopic.attributes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        )
                    }
                }
            }
            is ContentData.SimpleContent -> {
                Text(
                    text = contentData.content,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            is ContentData.Error -> {
                Text(
                    text = "Error: ${contentData.message}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            ContentData.Empty -> {
                Text(
                    text = "No content available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Component to display attributes from the new syllabus format
 */
@Composable
fun AttributesList(
    attributes: List<String>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Column(
        modifier = modifier.padding(start = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        attributes.forEach { attribute ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Circle,
                    contentDescription = null,
                    modifier = Modifier.size(8.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = attribute,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Displays attributes grouped under a common heading
 */
@Composable
fun GroupedAttributesList(
    name: String,
    attributes: List<String>,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Column(modifier = modifier) {
        // Sub-subtopic name as heading
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // List of attributes
        AttributesList(
            attributes = attributes,
            color = color
        )
    }
}

/**
 * Data class to represent subsubtopic with attributes
 */
data class SubSubtopicData(
    val name: String,
    val attributes: List<String>
)

/**
 * Sealed class to represent different content types
 */
sealed class ContentData {
    data class SubSubtopicsWithAttributes(val subSubtopics: List<SubSubtopicData>) : ContentData()
    data class SimpleContent(val content: String) : ContentData()
    data class Error(val message: String) : ContentData()
    object Empty : ContentData()
}