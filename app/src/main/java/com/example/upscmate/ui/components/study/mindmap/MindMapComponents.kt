package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.ui.theme.ThemeConfig

private fun countNodes(node: MindMapNode): Int {
    return 1 + node.children.sumOf { countNodes(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMapNode(
    node: MindMapNode,
    isSelected: Boolean,
    onNodeClick: (MindMapNode) -> Unit,
    onNodeEdit: (MindMapNode) -> Unit,
    onNodeExpand: (MindMapNode) -> Unit,
    onAddChild: (MindMapNode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Card(
            onClick = { onNodeClick(node) },
            modifier = Modifier
                .padding(8.dp)
                .size(width = 200.dp, height = 80.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected)
                    ThemeConfig.AppColors.study.copy(alpha = 0.2f)
                else
                    ThemeConfig.AppColors.study.copy(alpha = 0.1f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = node.content,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Children
        if (node.isExpanded && node.children.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 24.dp)
            ) {
                node.children.forEach { childNode ->
                    MindMapNode(
                        node = childNode,
                        isSelected = childNode.id == node.id,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild
                    )
                }
            }
        }
    }
}

/**
 * MindMap components for displaying and interacting with mind maps
 */
object MindMapComponents {

    /**
     * Represents a mind map node in list format
     */
    data class MindMapItem(
        val id: String,
        val title: String,
        val progress: Float,
        val hasChildren: Boolean = false,
        val isLeaf: Boolean = false
    )

    /**
     * Utilities for working with MindMap data structures
     */
    object MindMapUtils {
        /**
         * Converts a hierarchical node structure to a flat list representation
         * 
         * @param rootNode The root node to flatten
         * @return A list of MindMapItem objects representing the flattened structure
         */
        fun flattenNodeToItems(rootNode: MindMapNode): List<MindMapItem> {
            val result = mutableListOf<MindMapItem>()
            
            fun processNode(node: MindMapNode, level: Int) {
                val progress = if (node.children.isEmpty()) 1.0f else 0.7f
                
                val item = MindMapItem(
                    id = node.id.toString(),
                    title = node.content,
                    progress = progress,
                    hasChildren = node.children.isNotEmpty(),
                    isLeaf = node.children.isEmpty()
                )
                result.add(item)
                
                if (node.isExpanded) {
                    node.children.forEachIndexed { _, childNode ->
                        processNode(childNode, level + 1)
                    }
                }
            }
            
            processNode(rootNode, 0)
            return result
        }
        
        /**
         * Find a node by ID in the mind map tree
         * 
         * @param rootNode The root node to search from
         * @param id The ID to find
         * @return The found node or null if no match
         */
        fun findNodeById(rootNode: MindMapNode, id: Long): MindMapNode? {
            if (rootNode.id == id) {
                return rootNode
            }
            
            for (child in rootNode.children) {
                val foundNode = findNodeById(child, id)
                if (foundNode != null) {
                    return foundNode
                }
            }
            
            return null
        }
    }

    @Composable
    fun MindMapList(
        mindMaps: List<MindMap>,
        onMapSelected: (MindMap) -> Unit,
        modifier: Modifier = Modifier
    ) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // PERFORMANCE: Provide a unique key to LazyColumn items to prevent unnecessary re-renders
            // and improve scrolling performance, especially when items might be reordered or filtered.
            items(items = mindMaps, key = { it.id }) { map ->
                MindMapCard(
                    mindMap = map,
                    onClick = { onMapSelected(map) }
                )
            }
        }
    }

    @Composable
    private fun MindMapCard(
        mindMap: MindMap,
        onClick: () -> Unit
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(8.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = mindMap.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = ThemeConfig.AppColors.study
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = mindMap.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.7f)
                )

                Text(
                    text = mindMap.topic,
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeConfig.AppColors.study.copy(alpha = 0.5f)
                )
            }
        }
    }

    @Composable
    fun MindMapContent(
        state: MindMapState,
        onNodeClick: (MindMapNode) -> Unit,
        onNodeEdit: (MindMapNode) -> Unit,
        onNodeExpand: (MindMapNode) -> Unit,
        onAddChild: (MindMapNode) -> Unit,
        modifier: Modifier = Modifier,
        layout: String = "tree"
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            state.rootNode?.let { rootNode ->
                when (layout) {
                    "radial", "hierarchical" -> {
                        NodeTree(
                            node = rootNode,
                            onNodeClick = onNodeClick,
                            onNodeEdit = onNodeEdit,
                            onNodeExpand = onNodeExpand,
                            onAddChild = onAddChild,
                            level = 0
                        )
                    }
                    else -> NodeTree(
                        node = rootNode,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild,
                        level = 0
                    )
                }
            }
        }
    }

    @Composable
    private fun NodeTree(
        node: MindMapNode,
        onNodeClick: (MindMapNode) -> Unit,
        onNodeEdit: (MindMapNode) -> Unit,
        onNodeExpand: (MindMapNode) -> Unit,
        onAddChild: (MindMapNode) -> Unit,
        level: Int
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = (level * 24).dp)
        ) {
            NodeItem(
                node = node,
                onClick = { onNodeClick(node) },
                onEditClick = { onNodeEdit(node) },
                onExpandClick = { onNodeExpand(node) },
                onAddClick = { onAddChild(node) }
            )

            if (node.isExpanded) {
                node.children.forEach { childNode ->
                    NodeTree(
                        node = childNode,
                        onNodeClick = onNodeClick,
                        onNodeEdit = onNodeEdit,
                        onNodeExpand = onNodeExpand,
                        onAddChild = onAddChild,
                        level = level + 1
                    )
                }
            }
        }
    }

    @Composable
    private fun NodeItem(
        node: MindMapNode,
        onClick: () -> Unit,
        onEditClick: () -> Unit,
        onExpandClick: () -> Unit,
        onAddClick: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable(onClick = onClick)
                .border(
                    1.dp,
                    ThemeConfig.AppColors.study.copy(alpha = 0.3f),
                    RoundedCornerShape(8.dp)
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = node.content,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = ThemeConfig.AppColors.study
                    )
                }

                IconButton(onClick = onAddClick) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Child",
                        tint = ThemeConfig.AppColors.study
                    )
                }

                IconButton(onClick = onExpandClick) {
                    Icon(
                        if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (node.isExpanded) "Collapse" else "Expand",
                        tint = ThemeConfig.AppColors.study
                    )
                }
            }
        }
    }

    @Composable
    fun MindMapNodeList(
        items: List<MindMapItem>,
        onItemClick: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                MindMapNodeCard(
                    title = item.title,
                    progress = item.progress,
                    hasChildren = item.hasChildren,
                    onClick = { onItemClick(item.id) }
                )
            }
        }
    }

    @Composable
    private fun MindMapNodeCard(
        title: String,
        progress: Float,
        hasChildren: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            onClick = onClick
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (hasChildren) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Expand"
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = if (hasChildren) 0.dp else 24.dp)
                        )
                    }
                    val progressPercent = (progress * 100).toInt()
                    Text(
                        text = "$progressPercent%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    @Composable
    fun CreateMapDialog(
        title: String,
        subject: String,
        topic: String,
        onTitleChange: (String) -> Unit,
        onSubjectChange: (String) -> Unit,
        onTopicChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Create Mind Map",
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = onTitleChange,
                        label = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = onSubjectChange,
                        label = { Text("Subject") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )

                    OutlinedTextField(
                        value = topic,
                        onValueChange = onTopicChange,
                        label = { Text("Topic") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirm,
                    enabled = title.isNotBlank() && subject.isNotBlank() && topic.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    @Composable
    fun AddNodeDialog(
        content: String,
        onContentChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Add Node",
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                OutlinedTextField(
                    value = content,
                    onValueChange = onContentChange,
                    label = { Text("Content") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirm,
                    enabled = content.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    @Composable
    fun EditNodeDialog(
        content: String,
        onContentChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onConfirm: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Edit Node",
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                OutlinedTextField(
                    value = content,
                    onValueChange = onContentChange,
                    label = { Text("Content") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirm,
                    enabled = content.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    @Composable
    fun TextAnalysisDialog(
        text: String,
        onTextChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onAnalyze: () -> Unit,
        isGenerating: Boolean,
        maxDepth: Int,
        onMaxDepthChanged: (Int) -> Unit,
        maxNodesPerLevel: Int,
        onMaxNodesPerLevelChanged: (Int) -> Unit,
        summarizeText: Boolean,
        onSummarizeTextChanged: (Boolean) -> Unit,
        selectedLayout: String,
        onSelectedLayoutChanged: (String) -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Analyze Text",
                    color = ThemeConfig.AppColors.study
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = onTextChange,
                        label = { Text("Enter text to analyze") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        maxLines = 8,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )

                    OutlinedTextField(
                        value = maxDepth.toString(),
                        onValueChange = { 
                            try {
                                val newValue = it.toInt()
                                // Validate the range (1-10 is reasonable for mind map depth)
                                if (newValue in 1..10) {
                                    onMaxDepthChanged(newValue)
                                }
                            } catch (e: NumberFormatException) {
                                // Ignore invalid number format
                            }
                        },
                        label = { Text("Max Depth (1-10)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )

                    OutlinedTextField(
                        value = maxNodesPerLevel.toString(),
                        onValueChange = { 
                            try {
                                val newValue = it.toInt()
                                // Validate the range (1-15 is reasonable for nodes per level)
                                if (newValue in 1..15) {
                                    onMaxNodesPerLevelChanged(newValue)
                                }
                            } catch (e: NumberFormatException) {
                                // Ignore invalid number format
                            }
                        },
                        label = { Text("Max Nodes Per Level (1-15)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeConfig.AppColors.study,
                            focusedLabelColor = ThemeConfig.AppColors.study,
                            cursorColor = ThemeConfig.AppColors.study
                        )
                    )

                    Text(
                        text = "Summarize Text",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSummarizeTextChanged(true) }
                        ) {
                            RadioButton(
                                selected = summarizeText,
                                onClick = { onSummarizeTextChanged(true) }
                            )
                            Text(
                                text = "Yes",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSummarizeTextChanged(false) }
                        ) {
                            RadioButton(
                                selected = !summarizeText,
                                onClick = { onSummarizeTextChanged(false) }
                            )
                            Text(
                                text = "No",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    Text(
                        text = "Layout Type",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectedLayoutChanged("tree") }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLayout == "tree",
                            onClick = { onSelectedLayoutChanged("tree") }
                        )
                        Text(
                            text = "Tree View (Best for Hierarchies)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectedLayoutChanged("radial") }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLayout == "radial",
                            onClick = { onSelectedLayoutChanged("radial") }
                        )
                        Text(
                            text = "Radial View (Best for Connections)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectedLayoutChanged("hierarchical") }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLayout == "hierarchical",
                            onClick = { onSelectedLayoutChanged("hierarchical") }
                        )
                        Text(
                            text = "Hierarchical (Best for Flowcharts)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onAnalyze,
                    enabled = !isGenerating && text.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text(if (isGenerating) "Generating..." else "Generate Mind Map")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = ThemeConfig.AppColors.study
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
