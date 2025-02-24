package com.example.upscmate.ui.screens.syllabus.common

import androidx.lifecycle.ViewModel
import com.example.upscmate.ui.screens.syllabus.data.models.SyllabusItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SyllabusViewModel : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilters = MutableStateFlow<Set<String>>(emptySet())
    val selectedFilters: StateFlow<Set<String>> = _selectedFilters

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilters(filters: Set<String>) {
        _selectedFilters.value = filters
    }

    fun clearFilters() {
        _selectedFilters.value = emptySet()
    }
}