package com.example.upscmate.ui.screens.study.resources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.upscmate.ui.models.ResourceType
import com.example.upscmate.ui.models.UiResource
import com.example.upscmate.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResourceBankState(
    val resources: List<UiResource> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class ResourceBankViewModel : ViewModel() {
    private val _state = MutableStateFlow(ResourceBankState())
    val state: StateFlow<ResourceBankState> = _state.asStateFlow()

    private var navController: NavController? = null

    init {
        loadResources()
    }

    fun setNavController(navController: NavController) {
        this.navController = navController
    }

    fun loadResources() {
        _state.update { it.copy(isLoading = true, error = null) }
        
        viewModelScope.launch {
            try {
                // TODO: Replace with actual repository call
                val resources = getSampleResources()
                _state.update { 
                    it.copy(
                        resources = resources,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load resources"
                    )
                }
            }
        }
    }

    fun onSearchClicked() {
        // TODO: Implement search functionality
    }

    fun onFilterClicked() {
        // TODO: Implement filter functionality
    }

    fun onResourceClicked(resource: UiResource) {
        navController?.navigate(Screen.ResourceDetail.createRoute(resource.id))
    }

    fun applyFilters(
        category: String?,
        subject: String?,
        type: String?
    ) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true, error = null) }
                
                val allResources = getSampleResources()
                val filteredResources = allResources.filter { resource ->
                    val matchesCategory = category == null || resource.subject == category
                    val matchesSubject = subject == null || resource.subject == subject
                    val matchesType = type == null || 
                        resource.type.name.equals(type, ignoreCase = true)
                    
                    matchesCategory && matchesSubject && matchesType
                }
                
                _state.update {
                    it.copy(
                        resources = filteredResources,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to apply filters"
                    )
                }
            }
        }
    }

    // Sample data for testing - would normally come from repository
    private fun getSampleResources(): List<UiResource> {
        return listOf(
            UiResource(
                id = "1",
                title = "Indian Constitution",
                description = "Comprehensive guide to the Indian Constitution with analysis of important amendments and landmark cases",
                subject = "Polity",
                type = ResourceType.BOOK,
                isFavorite = true,
                isDownloaded = true
            ),
            UiResource(
                id = "2", 
                title = "Modern Indian History",
                description = "From 1857 to Independence - covers all major movements and personalities",
                subject = "History",
                type = ResourceType.PDF,
                isFavorite = false,
                isDownloaded = true
            ),
            UiResource(
                id = "3",
                title = "Environment & Ecology Crash Course",
                description = "Concise notes covering biodiversity, climate change and international agreements",
                subject = "Environment",
                type = ResourceType.NOTES,
                isFavorite = true,
                isDownloaded = false
            ),
            UiResource(
                id = "4",
                title = "Economic Survey Analysis",
                description = "Chapter-wise breakdown of this year's Economic Survey with previous years' trends",
                subject = "Economics",
                type = ResourceType.ARTICLE,
                isFavorite = false,
                isDownloaded = false
            ),
            UiResource(
                id = "5",
                title = "Geography of India",
                description = "Video lectures covering physical, economic and human geography of India",
                subject = "Geography",
                type = ResourceType.VIDEO,
                isFavorite = false,
                isDownloaded = true
            ),
            UiResource(
                id = "6",
                title = "Current Affairs Monthly Compilation",
                description = "Important news events and analysis from the past month",
                subject = "Current Affairs",
                type = ResourceType.WEBSITE,
                isFavorite = true,
                isDownloaded = false
            ),
            UiResource(
                id = "7",
                title = "UPSC Previous Year Papers",
                description = "Last 10 years' UPSC Prelims and Mains question papers with detailed solutions",
                subject = "Practice",
                type = ResourceType.PRACTICE_SET,
                isFavorite = true,
                isDownloaded = true
            )
        )
    }
}