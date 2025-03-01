package com.example.upscmate.ui.viewmodel.syllabus

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SyllabusViewModel @Inject constructor() : ViewModel() {
    // TODO: Implement syllabus viewmodel
    data class CourseInfo(
        val id: String,
        val title: String,
        val progress: Float
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilters = MutableStateFlow<Set<String>>(emptySet())
    val selectedFilters: StateFlow<Set<String>> = _selectedFilters.asStateFlow()

    private val _courses = MutableStateFlow(getSampleCourses())
    val courses = _courses.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilters(filters: Set<String>) {
        _selectedFilters.value = filters
    }

    fun clearFilters() {
        _selectedFilters.value = emptySet()
    }

    private fun getSampleCourses() = listOf(
        CourseInfo("prelims", "Preliminary Exam", 0.75f),
        CourseInfo("mains", "Mains Exam", 0.45f),
        CourseInfo("optional", "Optional Paper", 0.30f)
    )
}