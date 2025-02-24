package com.example.upscmate.ui.screens.study.resources

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Resource(
    val id: String,
    val title: String,
    val subject: String,
    val description: String,
    val type: ResourceType,
    val url: String,
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val sizeInMb: Double? = null,
    val lastAccessed: Long? = null
)

enum class ResourceType {
    BOOK,
    PDF,
    VIDEO,
    WEBSITE,
    NOTES,
    PRACTICE_SET,
    ARTICLE
}

data class ResourceBankState(
    val resources: List<Resource> = emptyList(),
    val filteredResources: List<Resource> = emptyList(),
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val selectedSubject: String? = null,
    val selectedResourceType: ResourceType? = null,
    val showFavoritesOnly: Boolean = false,
    val showDownloadsOnly: Boolean = false,
    val error: String? = null
)

class ResourceBankViewModel : ViewModel() {
    private val _state = MutableStateFlow(ResourceBankState())
    val state: StateFlow<ResourceBankState> = _state.asStateFlow()
    
    private val subjects = listOf(
        "History", "Geography", "Polity", "Economy", 
        "Environment", "Science", "Current Affairs"
    )
    
    init {
        loadSampleResources()
    }
    
    private fun loadSampleResources() {
        val sampleResources = listOf(
            Resource(
                id = "1",
                title = "Indian Polity by Laxmikant",
                subject = "Polity",
                description = "Comprehensive book covering all aspects of Indian Polity and Constitution",
                type = ResourceType.BOOK,
                url = "https://example.com/indian-polity",
                tags = listOf("Constitution", "Governance", "Must Read"),
                isFavorite = true,
                sizeInMb = null
            ),
            Resource(
                id = "2",
                title = "Geography of India - NCERT Notes",
                subject = "Geography",
                description = "Compiled notes from NCERT textbooks for Geography of India",
                type = ResourceType.PDF,
                url = "https://example.com/geography-notes",
                tags = listOf("Physical Geography", "Climate", "Natural Resources"),
                isDownloaded = true,
                sizeInMb = 12.5
            ),
            Resource(
                id = "3",
                title = "Indian Economy Overview",
                subject = "Economy",
                description = "Detailed analysis of Indian economic structure and development",
                type = ResourceType.PDF,
                url = "https://example.com/economy-overview",
                tags = listOf("Economic Reforms", "Sectors", "Planning"),
                sizeInMb = 8.2
            ),
            Resource(
                id = "4",
                title = "Ancient History Series",
                subject = "History",
                description = "Video lectures covering Ancient Indian History",
                type = ResourceType.VIDEO,
                url = "https://example.com/history-videos",
                tags = listOf("Indus Valley", "Vedic Period", "Mauryan Empire")
            ),
            Resource(
                id = "5",
                title = "Environmental Conservation Acts",
                subject = "Environment",
                description = "Summary of all major environmental conservation legislation in India",
                type = ResourceType.ARTICLE,
                url = "https://example.com/environment-laws",
                tags = listOf("Acts", "Wildlife", "Pollution Control"),
                isFavorite = true
            ),
            Resource(
                id = "6",
                title = "Science & Technology Current Affairs",
                subject = "Science",
                description = "Monthly compilation of important S&T developments",
                type = ResourceType.WEBSITE,
                url = "https://example.com/science-current",
                tags = listOf("Space", "Biotechnology", "IT")
            ),
            Resource(
                id = "7",
                title = "Art & Culture of India",
                subject = "History",
                description = "Comprehensive guide to Indian art, culture and heritage",
                type = ResourceType.BOOK,
                url = "https://example.com/art-culture",
                tags = listOf("Architecture", "Dance Forms", "Festivals")
            ),
            Resource(
                id = "8",
                title = "International Relations Practice Questions",
                subject = "Current Affairs",
                description = "Practice set with 500+ questions on International Relations",
                type = ResourceType.PRACTICE_SET,
                url = "https://example.com/ir-practice",
                tags = listOf("Diplomacy", "Organizations", "Treaties"),
                isDownloaded = true,
                sizeInMb = 5.3
            ),
            Resource(
                id = "9",
                title = "Modern Indian History Timeline",
                subject = "History",
                description = "Visual timeline of Modern Indian History from 1857 to present",
                type = ResourceType.PDF,
                url = "https://example.com/modern-history",
                tags = listOf("Freedom Struggle", "Post-Independence", "Reforms"),
                sizeInMb = 4.8
            ),
            Resource(
                id = "10",
                title = "Indian Constitution - Structure & Features",
                subject = "Polity",
                description = "Detailed analysis of the structure and features of Indian Constitution",
                type = ResourceType.NOTES,
                url = "https://example.com/constitution-notes",
                tags = listOf("DPSP", "Fundamental Rights", "Amendments"),
                isFavorite = true,
                isDownloaded = true,
                sizeInMb = 7.1
            )
        )
        
        _state.value = _state.value.copy(
            resources = sampleResources,
            filteredResources = sampleResources,
            isLoading = false
        )
    }
    
    fun searchResources(query: String) {
        _state.value = _state.value.copy(
            searchQuery = query,
            filteredResources = filterResources(_state.value.resources, query, _state.value.selectedSubject, _state.value.selectedResourceType, _state.value.showFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun filterBySubject(subject: String?) {
        _state.value = _state.value.copy(
            selectedSubject = subject,
            filteredResources = filterResources(_state.value.resources, _state.value.searchQuery, subject, _state.value.selectedResourceType, _state.value.showFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun filterByType(type: ResourceType?) {
        _state.value = _state.value.copy(
            selectedResourceType = type,
            filteredResources = filterResources(_state.value.resources, _state.value.searchQuery, _state.value.selectedSubject, type, _state.value.showFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun toggleFavoritesOnly() {
        val newShowFavoritesOnly = !_state.value.showFavoritesOnly
        _state.value = _state.value.copy(
            showFavoritesOnly = newShowFavoritesOnly,
            filteredResources = filterResources(_state.value.resources, _state.value.searchQuery, _state.value.selectedSubject, _state.value.selectedResourceType, newShowFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun toggleDownloadsOnly() {
        val newShowDownloadsOnly = !_state.value.showDownloadsOnly
        _state.value = _state.value.copy(
            showDownloadsOnly = newShowDownloadsOnly,
            filteredResources = filterResources(_state.value.resources, _state.value.searchQuery, _state.value.selectedSubject, _state.value.selectedResourceType, _state.value.showFavoritesOnly, newShowDownloadsOnly)
        )
    }
    
    fun toggleFavorite(resourceId: String) {
        val updatedResources = _state.value.resources.map { resource ->
            if (resource.id == resourceId) {
                resource.copy(isFavorite = !resource.isFavorite)
            } else {
                resource
            }
        }
        
        _state.value = _state.value.copy(
            resources = updatedResources,
            filteredResources = filterResources(updatedResources, _state.value.searchQuery, _state.value.selectedSubject, _state.value.selectedResourceType, _state.value.showFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun toggleDownloaded(resourceId: String) {
        val updatedResources = _state.value.resources.map { resource ->
            if (resource.id == resourceId) {
                resource.copy(isDownloaded = !resource.isDownloaded)
            } else {
                resource
            }
        }
        
        _state.value = _state.value.copy(
            resources = updatedResources,
            filteredResources = filterResources(updatedResources, _state.value.searchQuery, _state.value.selectedSubject, _state.value.selectedResourceType, _state.value.showFavoritesOnly, _state.value.showDownloadsOnly)
        )
    }
    
    fun resetFilters() {
        _state.value = _state.value.copy(
            searchQuery = "",
            selectedSubject = null,
            selectedResourceType = null,
            showFavoritesOnly = false,
            showDownloadsOnly = false,
            filteredResources = _state.value.resources
        )
    }
    
    private fun filterResources(
        resources: List<Resource>,
        query: String,
        subject: String?,
        type: ResourceType?,
        favoritesOnly: Boolean,
        downloadsOnly: Boolean
    ): List<Resource> {
        return resources.filter { resource ->
            val matchesQuery = query.isEmpty() || 
                resource.title.contains(query, ignoreCase = true) ||
                resource.description.contains(query, ignoreCase = true) ||
                resource.tags.any { it.contains(query, ignoreCase = true) }
                
            val matchesSubject = subject == null || resource.subject == subject
            
            val matchesType = type == null || resource.type == type
            
            val matchesFavorites = !favoritesOnly || resource.isFavorite
            
            val matchesDownloads = !downloadsOnly || resource.isDownloaded
            
            matchesQuery && matchesSubject && matchesType && matchesFavorites && matchesDownloads
        }
    }
    
    fun getAvailableSubjects(): List<String> {
        return subjects
    }
    
    fun getAvailableResourceTypes(): List<ResourceType> {
        return ResourceType.values().toList()
    }
}