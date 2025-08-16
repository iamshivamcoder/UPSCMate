package com.example.upscmate.ui.viewmodel.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.domain.usecase.ai.SearchWithAIUseCase
import com.example.upscmate.data.model.Result // Changed import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

/**
 * ViewModel for handling AI search and interaction functionality
 */
@HiltViewModel
class AISearchViewModel @Inject constructor(
    private val searchWithAIUseCase: SearchWithAIUseCase
) : ViewModel() {

    // UI state for the search
    sealed class AISearchState {
        object Initial : AISearchState()
        object Loading : AISearchState()
        data class Success(val response: String) : AISearchState()
        data class Error(val message: String) : AISearchState()
    }

    private val _searchState = MutableStateFlow<AISearchState>(AISearchState.Initial)
    val searchState: StateFlow<AISearchState> = _searchState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /**
     * Updates the current search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Performs an AI-powered search with the current query
     */
    fun search() {
        val query = _searchQuery.value
        if (query.isBlank()) {
            _searchState.value = AISearchState.Error("Search query cannot be empty")
            return
        }

        _searchState.value = AISearchState.Loading
        
        viewModelScope.launch {
            try {
                val result = searchWithAIUseCase.execute(query)
                when (result) {
                    is Result.Success -> {
                        _searchState.value = AISearchState.Success(result.data)
                    }
                    is Result.Error -> {
                        _searchState.value = AISearchState.Error(
                            result.exception.message ?: "Unknown error occurred" // Changed to access exception.message
                        )
                        Timber.e(result.exception, "Search error for query: $query")
                    }
                    is Result.Loading -> {
                        // Should not happen in this flow, but handled for exhaustiveness
                        _searchState.value = AISearchState.Loading
                    }
                }
            } catch (e: Exception) {
                _searchState.value = AISearchState.Error(e.message ?: "Unknown error occurred")
                Timber.e(e, "Unexpected error during search for query: $query")
            }
        }
    }

    /**
     * Clears the current search result
     */
    fun clearSearch() {
        _searchState.value = AISearchState.Initial
        _searchQuery.value = ""
    }
}