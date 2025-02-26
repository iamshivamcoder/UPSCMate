package com.example.upscmate.ui.screens.study.resources

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.ui.models.ResourceType
import com.example.upscmate.ui.models.UiResourceDetail
import com.example.upscmate.ui.screens.Screen
import com.example.upscmate.ui.utils.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ResourceDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val resourceId: String = checkNotNull(savedStateHandle[Screen.RESOURCE_ID_KEY])
    
    private val _state = MutableStateFlow(ResourceDetailState())
    val state: StateFlow<ResourceDetailState> = _state.asStateFlow()

    init {
        loadResourceDetail()
    }

    fun loadResourceDetail() {
        _state.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            try {
                // TODO: Replace with actual repository call
                val resource = getSampleResourceDetail(resourceId)
                _state.update { 
                    it.copy(
                        resource = resource,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load resource details"
                    )
                }
            }
        }
    }

    fun toggleFavorite() {
        val currentState = state.value
        currentState.resource?.let { resource ->
            _state.update {
                it.copy(
                    resource = resource.copy(
                        isFavorite = !resource.isFavorite
                    )
                )
            }
            // TODO: Update in repository
        }
    }

    fun toggleDownload() {
        val currentState = state.value
        currentState.resource?.let { resource ->
            _state.update {
                it.copy(
                    resource = resource.copy(
                        isDownloaded = !resource.isDownloaded
                    )
                )
            }
            // TODO: Handle actual download/delete
        }
    }

    // Sample data for testing - would normally come from repository
    private fun getSampleResourceDetail(id: String): UiResourceDetail {
        // Get timestamps for dates
        val now = System.currentTimeMillis()
        val thirtyDaysAgo = now - (30 * 24 * 60 * 60 * 1000L)
        val fiveDaysAgo = now - (5 * 24 * 60 * 60 * 1000L)
        
        // This is just sample data - would normally fetch from repository
        return UiResourceDetail(
            id = id,
            title = "Indian Constitution: A Comprehensive Guide",
            description = "A detailed analysis of the Indian Constitution with coverage of important amendments and landmark cases",
            subject = "Polity",
            type = ResourceType.BOOK,
            content = """
                ## Introduction
                The Constitution of India is the supreme law of India. The document lays down the framework that demarcates fundamental political code, structure, procedures, powers, and duties of government institutions and sets out fundamental rights, directive principles, and the duties of citizens.
                
                ## Key Features
                1. Parliamentary Form of Government
                2. Federal Structure with Unitary Features
                3. Fundamental Rights
                4. Directive Principles of State Policy
                5. Fundamental Duties
                
                ## Important Amendments
                - 42nd Amendment (1976)
                - 44th Amendment (1978)
                - 73rd and 74th Amendments (1992)
                - 86th Amendment (2002)
                - 101st Amendment (2016)
                
                ## Reference Materials
                - Original Text of the Constitution
                - Constituent Assembly Debates
                - Supreme Court Judgments
                """.trimIndent(),
            author = "Dr. M.K. Sharma",
            dateAdded = thirtyDaysAgo,
            lastModified = fiveDaysAgo,
            tags = listOf(
                "Constitution", 
                "Polity", 
                "UPSC Mains",
                "GS Paper II"
            ),
            relatedResources = listOf(
                "indian_polity_mcqs",
                "supreme_court_cases",
                "constitutional_amendments"
            ),
            downloads = 1250,
            views = 3500,
            rating = 4.5f,
            isFavorite = true,
            isDownloaded = false,
            fileSize = 2_500_000, // 2.5 MB
            downloadUrl = "https://example.com/resources/indian-constitution.pdf",
            readTimeMinutes = 45
        )
    }
}

data class ResourceDetailState(
    val resource: UiResourceDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)