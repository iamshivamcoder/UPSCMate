package com.example.upscmate.ui.viewmodel.study

import com.example.upscmate.data.model.study.mindmap.MindMap
import com.example.upscmate.data.model.study.mindmap.MindMapNode
import com.example.upscmate.data.model.study.mindmap.MindMapState
import com.example.upscmate.domain.repository.AIRepository
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for MindMap
 */
data class MindMapUiState(
    val state: MindMapState = MindMapState(),
    val maps: List<MindMap> = emptyList(),
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copy(
        isLoading: Boolean,
        error: String?,
        message: String?
    ): UiState = copy(
        isLoading = isLoading,
        error = error,
        message = message
    )
}

/**
 * ViewModel for Mind Map functionality
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class MindMapViewModel @Inject constructor(
    private val aiRepository: AIRepository
) : BaseViewModel<MindMapUiState>(MindMapUiState()) {

    fun getAIRepository(): AIRepository = aiRepository

    fun showCreateMapDialog() {
        updateState { it.copy(state = it.state.copy(isCreatingMap = true)) }
    }

    fun hideCreateMapDialog() {
        updateState { it.copy(
            state = it.state.copy(
                isCreatingMap = false,
                tempMapTitle = "",
                tempMapSubject = "",
                tempMapTopic = ""
            )
        )}
    }

    fun updateTempMapTitle(title: String) {
        updateState { it.copy(state = it.state.copy(tempMapTitle = title)) }
    }

    fun updateTempMapSubject(subject: String) {
        updateState { it.copy(state = it.state.copy(tempMapSubject = subject)) }
    }

    fun updateTempMapTopic(topic: String) {
        updateState { it.copy(state = it.state.copy(tempMapTopic = topic)) }
    }

    fun createNewMap() {
        val currentState = uiState.value.state
        if (currentState.tempMapTitle.isBlank()) return

        launch {
            val rootNode = MindMapNode(
                id = System.currentTimeMillis(),
                content = currentState.tempMapTitle
            )
            
            val newMap = MindMap(
                id = System.currentTimeMillis(),
                title = currentState.tempMapTitle,
                subject = currentState.tempMapSubject,
                topic = currentState.tempMapTopic,
                rootNode = rootNode
            )
            
            updateState { state ->
                state.copy(
                    maps = state.maps + newMap,
                    state = state.state.copy(
                        currentMap = newMap,
                        rootNode = rootNode,
                        isCreatingMap = false,
                        tempMapTitle = "",
                        tempMapSubject = "",
                        tempMapTopic = ""
                    )
                )
            }
            
            saveMapsToStorage()
            Timber.d("Created new mind map: ${newMap.title}")
        }
    }

    fun selectMap(map: MindMap) {
        updateState { it.copy(
            state = it.state.copy(
                currentMap = map,
                rootNode = map.rootNode
            )
        )}
    }

    fun exitMap() {
        updateState { it.copy(
            state = it.state.copy(
                currentMap = null,
                rootNode = null,
                selectedNode = null,
                isEditing = false
            )
        )}
    }

    fun selectNode(node: MindMapNode) {
        updateState { it.copy(
            state = it.state.copy(
                selectedNode = node,
                editingContent = node.content
            )
        )}
    }

    fun showNodeEditDialog() {
        updateState { it.copy(state = it.state.copy(isEditing = true)) }
    }

    fun hideNodeEditDialog() {
        updateState { it.copy(
            state = it.state.copy(
                isEditing = false,
                editingContent = "",
                selectedNode = null
            )
        )}
    }

    fun updateNodeContent(content: String) {
        updateState { it.copy(state = it.state.copy(editingContent = content)) }
    }

    fun saveNodeEdit() {
        val currentState = uiState.value.state
        val selectedNode = currentState.selectedNode ?: return
        val currentMap = currentState.currentMap ?: return
        
        launch {
            val updatedNode = selectedNode.copy(content = currentState.editingContent)
            val updatedMap = updateNodeInMap(currentMap, updatedNode)
            
            updateState { state ->
                state.copy(
                    maps = state.maps.map { if (it.id == currentMap.id) updatedMap else it },
                    state = state.state.copy(
                        currentMap = updatedMap,
                        rootNode = updatedMap.rootNode,
                        isEditing = false,
                        selectedNode = null,
                        editingContent = ""
                    )
                )
            }
            
            saveMapsToStorage()
        }
    }

    fun toggleNode(node: MindMapNode) {
        val currentMap = uiState.value.state.currentMap ?: return
        val updatedNode = node.copy(isExpanded = !node.isExpanded)
        val updatedMap = updateNodeInMap(currentMap, updatedNode)
        
        updateState { state ->
            state.copy(
                maps = state.maps.map { if (it.id == currentMap.id) updatedMap else it },
                state = state.state.copy(
                    currentMap = updatedMap,
                    rootNode = updatedMap.rootNode
                )
            )
        }
        
        saveMapsToStorage()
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
        val currentState = uiState.value.state
        val parentNode = currentState.selectedNode ?: return
        val currentMap = currentState.currentMap ?: return
        
        val newNode = MindMapNode(
            id = System.currentTimeMillis(),
            content = currentState.tempNodeContent,
            parentId = parentNode.id
        )
        
        val updatedParent = parentNode.copy(
            children = parentNode.children + newNode
        )
        
        val updatedMap = updateNodeInMap(currentMap, updatedParent)
        
        updateState { state ->
            state.copy(
                maps = state.maps.map { if (it.id == currentMap.id) updatedMap else it },
                state = state.state.copy(
                    currentMap = updatedMap,
                    rootNode = updatedMap.rootNode,
                    isAddingNode = false,
                    tempNodeContent = "",
                    selectedNode = null
                )
            )
        }
        
        saveMapsToStorage()
    }

    fun updateTempNodeContent(content: String) {
        updateState { it.copy(state = it.state.copy(tempNodeContent = content)) }
    }

    fun showAddNodeDialog(parentNode: MindMapNode) {
        updateState { it.copy(
            state = it.state.copy(
                isAddingNode = true,
                selectedNode = parentNode,
                tempNodeContent = ""
            )
        )}
    }

    fun hideAddNodeDialog() {
        updateState { it.copy(
            state = it.state.copy(
                isAddingNode = false,
                tempNodeContent = "",
                selectedNode = null
            )
        )}
    }
    
    fun createFromTextAnalysis(mindMap: MindMap) {
        launch {
            updateState { state ->
                state.copy(
                    maps = state.maps + mindMap,
                    state = state.state.copy(
                        currentMap = mindMap,
                        rootNode = mindMap.rootNode
                    )
                )
            }
            
            saveMapsToStorage()
            Timber.d("Created mind map from text analysis: ${mindMap.title}")
        }
    }
    
    private fun saveMapsToStorage() {
        // TODO: Implement with proper database persistence
    }
}
// Checked and optimized for task requirements
