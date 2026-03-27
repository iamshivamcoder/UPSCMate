package com.example.upscmate.ui.screens.study.summarizer

import com.example.upscmate.data.model.Result
import com.example.upscmate.data.model.Result.Success
import com.example.upscmate.data.model.Result.Error

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.ui.screens.study.mindmap.AIRepositoryEntryPoint
import dagger.hilt.android.EntryPointAccessors
import org.json.JSONObject

/**
 * Utility function to generate a mind map from text using AI
 */
suspend fun generateMindMapFromText(
    text: String,
    aiRepository: AIRepository,
    options: Map<String, Any>,
    onSuccess: (MindMap) -> Unit,
    onError: (String) -> Unit
) {
    try {
        val result = aiRepository.generateMindMapFromText(text, options)
        when (result) {
            is Success -> { // Now uses imported Success
                val responseText = result.data // Now uses imported data
                
                // Extract JSON from the response if it's not already in pure JSON format
                val jsonString = extractJsonFromResponse(responseText)
                
                // Parse the JSON and create a mind map
                val rootNode = parseMindMapFromJson(jsonString)
                
                if (rootNode != null) {
                    // Use first line as title, but clean it up
                    val firstLine = text.lines().firstOrNull() ?: "Generated Mind Map"
                    val title = when {
                        firstLine.length > 60 -> firstLine.substring(0, 57) + "..."
                        firstLine.length < 10 -> "Mind Map: $firstLine"
                        else -> firstLine
                    }
                    
                    // Get topic from the content of the root node
                    val topic = rootNode.content
                    
                    val generatedMap = MindMap(
                        id = System.currentTimeMillis(),
                        title = title,
                        subject = "AI Generated",
                        topic = topic,
                        rootNode = rootNode
                    )
                    
                    onSuccess(generatedMap)
                } else {
                    onError("Failed to generate mind map. Please try again.")
                }
            }
            is Error -> { // Now uses imported Error
                onError("Error: ${result.exception.message ?: "Unknown error"}") // Access exception.message
            }
            else -> {
                onError("Unexpected error occurred")
            }
        }
    } catch (e: Exception) {
        onError("Error: ${e.message ?: "Unknown error occurred"}")
    }
}

/**
 * Helper function to extract JSON from a response that might contain explanatory text
 */
private fun extractJsonFromResponse(response: String): String {
    // Try to find JSON within the response
    val jsonStartIndex = response.indexOf("{")
    val jsonEndIndex = response.lastIndexOf("}")
    
    if (jsonStartIndex >= 0 && jsonEndIndex > jsonStartIndex) {
        return response.substring(jsonStartIndex, jsonEndIndex + 1)
    }
    
    // If no JSON structure is found, create a basic one
    return """
        {
            "content": "Generated Topic",
            "children": [
                {
                    "content": "Could not parse response properly",
                    "children": []
                }
            ]
        }
    """.trimIndent()
}

/**
 * Helper function to parse a node and its children from JSON
 */
private fun parseNodeFromJson(jsonNode: JSONObject): MindMapNode {
    val content = jsonNode.getString("content")
    val nodeId = System.currentTimeMillis()
    
    val childrenArray =
        if (jsonNode.has("children")) jsonNode.getJSONArray("children") else null
    val children = mutableListOf<MindMapNode>()
    
    if (childrenArray != null && childrenArray.length() > 0) {
        for (i in 0 until childrenArray.length()) {
            val childJson = childrenArray.getJSONObject(i)
            val childNode = parseNodeFromJson(childJson)
            children.add(childNode.copy(parentId = nodeId))
        }
    }
    
    return MindMapNode(
        id = nodeId,
        content = content,
        children = children,
        isExpanded = true
    )
}

/**
 * Function to parse AI-generated mind map content
 */
private fun parseMindMapFromJson(jsonString: String): MindMapNode? {
    try {
        // Create a root node from the JSON content
        val jsonObject = JSONObject(jsonString)
        return parseNodeFromJson(jsonObject)
    } catch (e: Exception) {
        // Fall back to simple parsing if JSON parsing fails
        return MindMapNode(
            id = System.currentTimeMillis(),
            content = "Main Topic",
            children = listOf(
                MindMapNode(
                    id = System.currentTimeMillis() + 1,
                    content = "Failed to parse AI response properly. Please try again."
                )
            )
        )
    }
}

/**
 * Composable helper to get the AIRepository from the EntryPoint
 */
@Composable
fun rememberAIRepository(): AIRepository {
    val context = LocalContext.current
    return EntryPointAccessors.fromApplication(
        context,
        AIRepositoryEntryPoint::class.java
    ).getAIRepository()
}