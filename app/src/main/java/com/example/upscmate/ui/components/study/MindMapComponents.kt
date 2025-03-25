package com.example.upscmate.ui.components.study

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.ui.theme.ThemeConfig

data class MindMapItem(
    val id: String,
    val title: String,
    val progress: Float,
    val hasChildren: Boolean = false,
    val isLeaf: Boolean = false
)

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
                Text(
                    text = "${(progress * 100).toInt()}%",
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

object MindMapComponents {

    object MindMapUtils {
        fun flattenNodeToItems(rootNode: MindMapNode): List<MindMapItem> {
            val result = mutableListOf<MindMapItem>()
            
            fun processNode(node: MindMapNode, level: Int, index: Int) {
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
                    node.children.forEachIndexed { i, childNode ->
                        processNode(childNode, level + 1, i)
                    }
                }
            }
            
            processNode(rootNode, 0, 0)
            return result
        }
        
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
            items(mindMaps) { map ->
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
        maxDepth: Int = 4,
        maxNodesPerLevel: Int = 7,
        summarizeText: Boolean = true,
        selectedLayout: String = "tree",
        onMaxDepthChanged: (Int) -> Unit = {},
        onMaxNodesPerLevelChanged: (Int) -> Unit = {},
        onSummarizeTextChanged: (Boolean) -> Unit = {},
        onSelectedLayoutChanged: (String) -> Unit = {}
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