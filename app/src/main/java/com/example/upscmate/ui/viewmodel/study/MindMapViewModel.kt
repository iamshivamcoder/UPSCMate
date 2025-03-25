package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.domain.repository.AIRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MindMapViewModel @Inject constructor(
    private val aiRepository: AIRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(MindMapState())
    val state: StateFlow<MindMapState> = _state.asStateFlow()
    
    private val _maps = MutableStateFlow<List<MindMap>>(emptyList())
    val maps: StateFlow<List<MindMap>> = _maps.asStateFlow()

    fun getAIRepository(): AIRepository = aiRepository

    fun showCreateMapDialog() {
        _state.value = _state.value.copy(isCreatingMap = true)
    }

    fun hideCreateMapDialog() {
        _state.value = _state.value.copy(
            isCreatingMap = false,
            tempMapTitle = "",
            tempMapSubject = "",
            tempMapTopic = ""
        )
    }

    fun updateTempMapTitle(title: String) {
        _state.value = _state.value.copy(tempMapTitle = title)
    }

    fun updateTempMapSubject(subject: String) {
        _state.value = _state.value.copy(tempMapSubject = subject)
    }

    fun updateTempMapTopic(topic: String) {
        _state.value = _state.value.copy(tempMapTopic = topic)
    }

    fun createNewMap() {
        val state = _state.value
        if (state.tempMapTitle.isBlank()) return

        viewModelScope.launch {
            val rootNode = MindMapNode(
                id = System.currentTimeMillis(), // Temporary ID
                content = state.tempMapTitle
            )
            
            val newMap = MindMap(
                id = System.currentTimeMillis(), // Temporary ID
                title = state.tempMapTitle,
                subject = state.tempMapSubject,
                topic = state.tempMapTopic,
                rootNode = rootNode
            )
            
            // TODO: Save to database
            val updatedMaps = _maps.value + newMap
            _maps.value = updatedMaps
            
            // Explicitly save to persistent storage (TODO: Replace with actual DB save)
            saveMapsToStorage(updatedMaps)
            
            _state.value = state.copy(
                currentMap = newMap,
                rootNode = rootNode,
                isCreatingMap = false,
                tempMapTitle = "",
                tempMapSubject = "",
                tempMapTopic = ""
            )
            hideCreateMapDialog()
        }
    }

    fun selectMap(map: MindMap) {
        _state.value = _state.value.copy(
            currentMap = map,
            rootNode = map.rootNode
        )
    }

    fun exitMap() {
        _state.value = _state.value.copy(
            currentMap = null,
            rootNode = null,
            selectedNode = null,
            isEditing = false
        )
    }

    fun selectNode(node: MindMapNode) {
        _state.value = _state.value.copy(
            selectedNode = node,
            editingContent = node.content
        )
    }

    fun showNodeEditDialog() {
        _state.value = _state.value.copy(isEditing = true)
    }

    fun hideNodeEditDialog() {
        _state.value = _state.value.copy(
            isEditing = false,
            editingContent = "",
            selectedNode = null
        )
    }

    fun updateNodeContent(content: String) {
        _state.value = _state.value.copy(editingContent = content)
    }

    fun saveNodeEdit() {
        val state = _state.value
        val selectedNode = state.selectedNode ?: return
        val currentMap = state.currentMap ?: return
        
        viewModelScope.launch {
            val updatedNode = selectedNode.copy(content = state.editingContent)
            val updatedMap = updateNodeInMap(currentMap, updatedNode)
            
            // TODO: Save to database
            val updatedMaps = _maps.value.map { if (it.id == currentMap.id) updatedMap else it }
            _maps.value = updatedMaps
            
            // Explicitly save to persistent storage (TODO: Replace with actual DB save)
            saveMapsToStorage(updatedMaps)
            
            _state.value = state.copy(
                currentMap = updatedMap,
                rootNode = updatedMap.rootNode,
                isEditing = false,
                selectedNode = null,
                editingContent = ""
            )
        }
    }

    fun toggleNode(node: MindMapNode) {
        val currentMap = _state.value.currentMap ?: return
        val updatedNode = node.copy(isExpanded = !node.isExpanded)
        val updatedMap = updateNodeInMap(currentMap, updatedNode)
        
        val updatedMaps = _maps.value.map { if (it.id == currentMap.id) updatedMap else it }
        _maps.value = updatedMaps
        
        // Explicitly save to persistent storage (TODO: Replace with actual DB save)
        saveMapsToStorage(updatedMaps)
        
        _state.value = _state.value.copy(
            currentMap = updatedMap,
            rootNode = updatedMap.rootNode
        )
    }

    private fun updateNodeInMap(map: MindMap, updatedNode: MindMapNode): MindMap {
        fun updateNode(node: MindMapNode): MindMapNode {
            if (node.id == updatedNode.id) return updatedNode
            return node.copy(
                children = node.children.map { updateNode(it) }
            )
        }
        
        return map.copy(rootNode = updateNode(map.rootNode))
    }

    fun addChildNode() {
        val state = _state.value
        val parentNode = state.selectedNode ?: return
        val currentMap = state.currentMap ?: return
        
        val newNode = MindMapNode(
            id = System.currentTimeMillis(), // Temporary ID
            content = state.tempNodeContent,
            parentId = parentNode.id
        )
        
        val updatedParent = parentNode.copy(
            children = parentNode.children + newNode
        )
        
        val updatedMap = updateNodeInMap(currentMap, updatedParent)
        
        val updatedMaps = _maps.value.map { if (it.id == currentMap.id) updatedMap else it }
        _maps.value = updatedMaps
        
        // Explicitly save to persistent storage (TODO: Replace with actual DB save)
        saveMapsToStorage(updatedMaps)
        
        _state.value = state.copy(
            currentMap = updatedMap,
            rootNode = updatedMap.rootNode,
            isAddingNode = false,
            tempNodeContent = "",
            selectedNode = null
        )
    }

    fun updateTempNodeContent(content: String) {
        _state.value = _state.value.copy(tempNodeContent = content)
    }

    fun showAddNodeDialog(parentNode: MindMapNode) {
        _state.value = _state.value.copy(
            isAddingNode = true,
            selectedNode = parentNode,
            tempNodeContent = ""
        )
    }

    fun hideAddNodeDialog() {
        _state.value = _state.value.copy(
            isAddingNode = false,
            tempNodeContent = "",
            selectedNode = null
        )
    }
    
    // Function to create a mind map from text analysis
    fun createFromTextAnalysis(mindMap: MindMap) {
        viewModelScope.launch {
            // Add the generated map to the list and ensure it persists
            val updatedMaps = _maps.value + mindMap
            _maps.value = updatedMaps
            
            // Explicitly save to persistent storage (TODO: Replace with actual DB save)
            saveMapsToStorage(updatedMaps)
            
            // Select the newly created map
            _state.value = _state.value.copy(
                currentMap = mindMap,
                rootNode = mindMap.rootNode
            )
        }
    }
    
    // Temporary method to ensure maps persist - replace with proper DB implementation
    private fun saveMapsToStorage(maps: List<MindMap>) {
        // This should be implemented with proper database persistence
        // For now, we're just ensuring the maps stay in memory
    }
}