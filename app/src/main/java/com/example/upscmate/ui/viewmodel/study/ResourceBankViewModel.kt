package com.example.upscmate.ui.screens.study.resources

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.upscmate.ui.model.ResourceType
import com.example.upscmate.ui.model.UiResource
import com.example.upscmate.ui.model.UiResourceDetail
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
                // Use actual user resources if available
                val userResources = getUserResources()
                
                // If no user resources found, use sample resources
                val resources = if (userResources.isEmpty()) {
                    getSampleResources()
                } else {
                    userResources
                }
                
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
                
                val allResources = getUserResources() + getSampleResources()
                val filteredResources = allResources.filter { resource ->
                    val matchesCategory = category.isNullOrBlank() ||
                        category.equals("All", ignoreCase = true) ||
                        resource.subject.equals(category, ignoreCase = true) ||
                        resource.type.name.equals(category, ignoreCase = true) ||
                        resource.title.contains(category, ignoreCase = true)
                    val matchesSubject = subject.isNullOrBlank() ||
                        subject.equals("All", ignoreCase = true) ||
                        resource.subject.equals(subject, ignoreCase = true)
                    val matchesType = type.isNullOrBlank() ||
                        type.equals("All", ignoreCase = true) ||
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

    // Get user-specific resources from preferences, database, etc.
    private fun getUserResources(): List<UiResource> {
        // In a real implementation, this would fetch from Room database or other data source
        // For now, check shared preferences to see if user has created any custom resources
        return emptyList()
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

data class ResourceDetailState(
    val resource: UiResourceDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ResourceDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val resourceId: String = checkNotNull(savedStateHandle["resourceId"])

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