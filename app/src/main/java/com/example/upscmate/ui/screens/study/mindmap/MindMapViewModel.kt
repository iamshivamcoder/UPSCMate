package com.example.upscmate.ui.screens.study.mindmap

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MindMapViewModel : ViewModel() {
    private val _state = MutableStateFlow(MindMapState())
    val state: StateFlow<MindMapState> = _state.asStateFlow()

    private val _mindMaps = MutableStateFlow<List<MindMap>>(emptyList())
    val mindMaps: StateFlow<List<MindMap>> = _mindMaps.asStateFlow()

    init {
        createPresetMindMaps()
    }

    private fun createPresetMindMaps() {
        val presetMaps = listOf(
            // Indian Polity Template
            MindMap(
                title = "Indian Constitution",
                subject = "Polity",
                rootNode = MindMapNode(
                    content = "Indian Constitution",
                    children = listOf(
                        MindMapNode(
                            content = "Fundamental Rights",
                            children = listOf(
                                MindMapNode(content = "Right to Equality (Article 14-18)"),
                                MindMapNode(content = "Right to Freedom (Article 19-22)"),
                                MindMapNode(content = "Right against Exploitation (Article 23-24)"),
                                MindMapNode(content = "Right to Religion (Article 25-28)"),
                                MindMapNode(content = "Cultural & Educational Rights (Article 29-30)"),
                                MindMapNode(content = "Right to Constitutional Remedies (Article 32)")
                            )
                        ),
                        MindMapNode(
                            content = "Fundamental Duties",
                            children = listOf(
                                MindMapNode(content = "Respect National Symbols"),
                                MindMapNode(content = "Protect Unity and Integrity"),
                                MindMapNode(content = "Promote Harmony"),
                                MindMapNode(content = "Preserve Environment")
                            )
                        ),
                        MindMapNode(
                            content = "DPSP",
                            children = listOf(
                                MindMapNode(content = "Socialist Principles"),
                                MindMapNode(content = "Gandhian Principles"),
                                MindMapNode(content = "Liberal Principles")
                            )
                        )
                    )
                )
            ),

            // Indian Economy Template
            MindMap(
                title = "Indian Economy Basics",
                subject = "Economy",
                rootNode = MindMapNode(
                    content = "Indian Economy",
                    children = listOf(
                        MindMapNode(
                            content = "Economic Planning",
                            children = listOf(
                                MindMapNode(content = "Five Year Plans"),
                                MindMapNode(content = "NITI Aayog"),
                                MindMapNode(content = "Economic Reforms")
                            )
                        ),
                        MindMapNode(
                            content = "Financial System",
                            children = listOf(
                                MindMapNode(content = "RBI"),
                                MindMapNode(content = "Commercial Banks"),
                                MindMapNode(content = "Stock Markets")
                            )
                        ),
                        MindMapNode(
                            content = "Agriculture",
                            children = listOf(
                                MindMapNode(content = "Green Revolution"),
                                MindMapNode(content = "Agricultural Marketing"),
                                MindMapNode(content = "Land Reforms")
                            )
                        )
                    )
                )
            ),

            // Geography Template
            MindMap(
                title = "Indian Geography Overview",
                subject = "Geography",
                rootNode = MindMapNode(
                    content = "Indian Geography",
                    children = listOf(
                        MindMapNode(
                            content = "Physical Features",
                            children = listOf(
                                MindMapNode(
                                    content = "Himalayas",
                                    children = listOf(
                                        MindMapNode(content = "Greater Himalayas"),
                                        MindMapNode(content = "Lesser Himalayas"),
                                        MindMapNode(content = "Outer Himalayas")
                                    )
                                ),
                                MindMapNode(
                                    content = "Indo-Gangetic Plains",
                                    children = listOf(
                                        MindMapNode(content = "Western Plains"),
                                        MindMapNode(content = "Central Plains"),
                                        MindMapNode(content = "Eastern Plains")
                                    )
                                ),
                                MindMapNode(
                                    content = "Peninsular Plateau",
                                    children = listOf(
                                        MindMapNode(content = "Central Highlands"),
                                        MindMapNode(content = "Deccan Plateau"),
                                        MindMapNode(content = "Eastern Ghats")
                                    )
                                )
                            )
                        ),
                        MindMapNode(
                            content = "Climate",
                            children = listOf(
                                MindMapNode(content = "Monsoons"),
                                MindMapNode(content = "Seasons"),
                                MindMapNode(content = "Rainfall Patterns")
                            )
                        ),
                        MindMapNode(
                            content = "Natural Resources",
                            children = listOf(
                                MindMapNode(content = "Mineral Resources"),
                                MindMapNode(content = "Water Resources"),
                                MindMapNode(content = "Forest Resources")
                            )
                        )
                    )
                )
            )
        )
        _mindMaps.value = presetMaps
    }

    // Enhanced creation functions
    fun createFromTemplate(template: MindMap) {
        val newMap = template.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = "New ${template.title}"
        )
        _mindMaps.update { currentMaps -> currentMaps + newMap }
    }

    fun createFromTextAnalysis(mindMap: MindMap) {
        _mindMaps.update { currentMaps -> currentMaps + mindMap }
        selectMap(mindMap)
    }

    fun createEmptyMap(title: String, subject: String) {
        val newMap = MindMap(
            title = title,
            subject = subject,
            rootNode = MindMapNode(content = title)
        )
        _mindMaps.update { currentMaps -> currentMaps + newMap }
    }

    fun selectMap(map: MindMap) {
        _state.value = MindMapState(currentMap = map)
    }

    fun selectNode(node: MindMapNode) {
        _state.update { it.copy(selectedNode = node) }
    }

    fun startEditing(node: MindMapNode) {
        _state.update { 
            it.copy(
                isEditing = true,
                selectedNode = node,
                editingContent = node.content
            )
        }
    }

    fun updateNodeContent(content: String) {
        _state.update { it.copy(editingContent = content) }
    }

    fun finishEditing() {
        val currentState = _state.value
        val currentMap = currentState.currentMap ?: return
        val selectedNode = currentState.selectedNode ?: return
        
        val updatedMap = updateNodeInMap(
            currentMap,
            selectedNode.id,
            currentState.editingContent
        )
        
        _state.value = currentState.copy(
            currentMap = updatedMap,
            isEditing = false,
            editingContent = "",
            selectedNode = null
        )
        
        // Update the map in the list
        _mindMaps.update { maps ->
            maps.map { if (it.id == updatedMap.id) updatedMap else it }
        }
    }

    private fun updateNodeInMap(map: MindMap, nodeId: String, newContent: String): MindMap {
        fun updateNode(node: MindMapNode): MindMapNode {
            if (node.id == nodeId) {
                return node.copy(content = newContent)
            }
            return node.copy(
                children = node.children.map { updateNode(it) }
            )
        }
        
        return map.copy(
            rootNode = updateNode(map.rootNode)
        )
    }

    fun addChildNode(parentNode: MindMapNode, content: String) {
        val currentMap = _state.value.currentMap ?: return
        
        fun addChild(node: MindMapNode): MindMapNode {
            if (node.id == parentNode.id) {
                return node.copy(
                    children = node.children + MindMapNode(
                        content = content,
                        level = node.level + 1
                    )
                )
            }
            return node.copy(
                children = node.children.map { addChild(it) }
            )
        }
        
        val updatedMap = currentMap.copy(
            rootNode = addChild(currentMap.rootNode)
        )
        
        _state.update { 
            it.copy(
                currentMap = updatedMap,
                showNewNodeDialog = false
            )
        }
        
        // Update the map in the list
        _mindMaps.update { maps ->
            maps.map { if (it.id == updatedMap.id) updatedMap else it }
        }
    }

    fun toggleNodeExpansion(node: MindMapNode) {
        val currentMap = _state.value.currentMap ?: return
        
        fun toggleNode(n: MindMapNode): MindMapNode {
            if (n.id == node.id) {
                return n.copy(expanded = !n.expanded)
            }
            return n.copy(
                children = n.children.map { toggleNode(it) }
            )
        }
        
        val updatedMap = currentMap.copy(
            rootNode = toggleNode(currentMap.rootNode)
        )
        
        _state.update { it.copy(currentMap = updatedMap) }
        
        // Update the map in the list
        _mindMaps.update { maps ->
            maps.map { if (it.id == updatedMap.id) updatedMap else it }
        }
    }

    fun deleteNode(node: MindMapNode) {
        val currentMap = _state.value.currentMap ?: return
        
        fun removeNode(parent: MindMapNode): MindMapNode {
            return parent.copy(
                children = parent.children
                    .filter { it.id != node.id }
                    .map { removeNode(it) }
            )
        }
        
        val updatedMap = currentMap.copy(
            rootNode = removeNode(currentMap.rootNode)
        )
        
        _state.update { 
            it.copy(
                currentMap = updatedMap,
                selectedNode = null
            )
        }
        
        _mindMaps.update { maps ->
            maps.map { if (it.id == updatedMap.id) updatedMap else it }
        }
    }

    fun showNewNodeDialog(parentNode: MindMapNode) {
        _state.update {
            it.copy(
                selectedNode = parentNode,
                showNewNodeDialog = true
            )
        }
    }

    fun hideNewNodeDialog() {
        _state.update { it.copy(showNewNodeDialog = false) }
    }

    fun exitMap() {
        _state.value = MindMapState()
    }

    fun showCreateDialog() {
        _state.update { 
            it.copy(
                isCreatingMap = true,
                tempMapTitle = "",
                tempMapSubject = ""
            )
        }
    }

    fun hideCreateDialog() {
        _state.update { it.copy(isCreatingMap = false) }
    }

    fun updateTempMapTitle(title: String) {
        _state.update { it.copy(tempMapTitle = title) }
    }

    fun updateTempMapSubject(subject: String) {
        _state.update { it.copy(tempMapSubject = subject) }
    }

    fun createNewMap() {
        val currentState = _state.value
        if (currentState.tempMapTitle.isBlank() || currentState.tempMapSubject.isBlank()) {
            return
        }

        val newMap = MindMap(
            title = currentState.tempMapTitle,
            subject = currentState.tempMapSubject,
            rootNode = MindMapNode(content = currentState.tempMapTitle)
        )

        _mindMaps.update { currentMaps -> currentMaps + newMap }
        _state.value = MindMapState()
    }
}