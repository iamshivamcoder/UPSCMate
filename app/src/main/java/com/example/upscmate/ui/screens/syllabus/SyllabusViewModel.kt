package com.example.upscmate.ui.screens.syllabus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SyllabusViewModel @Inject constructor() : ViewModel() {
    
    data class CourseInfo(
        val id: String,
        val title: String,
        val progress: Float
    )

    private val _courses = MutableStateFlow(getSampleCourses())
    val courses = _courses.asStateFlow()

    private fun getSampleCourses() = listOf(
        CourseInfo("prelims", "Preliminary Exam", 0.75f),
        CourseInfo("mains", "Mains Exam", 0.45f),
        CourseInfo("optional", "Optional Paper", 0.30f)
    )
    
    // Removed data dependencies and repository injection
    // Removed all state flows and functions related to data dependencies
}