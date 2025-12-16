package com.example.upscmate.ui.components.syllabus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusEvent
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import com.example.upscmate.ui.viewmodel.syllabus.TopicWithProgress
import timber.log.Timber

/**
 * Centralized constants and utilities for Syllabus subjects
 * This eliminates duplication of hardcoded subject data across multiple screens
 */
object SubjectConstants {
    
    /**
     * Data class representing subject information
     */
    data class SubjectInfo(
        val id: Long,
        val name: String,
        val description: String,
        val category: String = ""
    )
    
    // ================== PRELIMS SUBJECTS ==================
    val PRELIMS_SUBJECTS = listOf(
        SubjectInfo(1L, "History", "Ancient, Medieval & Modern", "Core Subjects"),
        SubjectInfo(2L, "Geography", "Physical, Human & Economic", "Core Subjects"),
        SubjectInfo(3L, "Polity", "Indian Constitution & Governance", "Social Sciences"),
        SubjectInfo(4L, "Economy", "Indian Economy & Development", "Social Sciences"),
        SubjectInfo(5L, "Environment", "Ecology & Biodiversity", "Science & Environment"),
        SubjectInfo(6L, "Science & Technology", "Basic Sciences & Applications", "Science & Environment"),
        SubjectInfo(7L, "Current Affairs", "National & International Events", "Current Affairs & CSAT"),
        SubjectInfo(8L, "CSAT", "Aptitude & Comprehension", "Current Affairs & CSAT")
    )
    
    val PRELIMS_SECTIONS = mapOf(
        "Core Subjects" to PRELIMS_SUBJECTS.filter { it.category == "Core Subjects" },
        "Social Sciences" to PRELIMS_SUBJECTS.filter { it.category == "Social Sciences" },
        "Science & Environment" to PRELIMS_SUBJECTS.filter { it.category == "Science & Environment" },
        "Current Affairs & CSAT" to PRELIMS_SUBJECTS.filter { it.category == "Current Affairs & CSAT" }
    )
    
    // ================== MAINS PAPERS ==================
    val MAINS_PAPERS = listOf(
        SubjectInfo(11L, "General Studies Paper I", "Indian Heritage, Culture, History & Geography"),
        SubjectInfo(12L, "General Studies Paper II", "Governance, Constitution & International Relations"),
        SubjectInfo(13L, "General Studies Paper III", "Economy, Science & Technology, Environment"),
        SubjectInfo(14L, "General Studies Paper IV", "Ethics, Integrity & Aptitude"),
        SubjectInfo(15L, "Essay Paper", "Current Issues & General Essays")
    )
    
    // ================== OPTIONAL SUBJECTS ==================
    val OPTIONAL_SUBJECTS = listOf(
        SubjectInfo(21L, "Psychology Paper I", "Foundations of Psychology"),
        SubjectInfo(22L, "Psychology Paper II", "Applied Psychology"),
        // Add more optional subjects as needed
    )
    
    /**
     * Get subjects for a given preparation type
     */
    fun getSubjectsForType(type: PreparationType): List<SubjectInfo> = when (type) {
        PreparationType.PRELIMS -> PRELIMS_SUBJECTS
        PreparationType.MAINS -> MAINS_PAPERS
        else -> emptyList()
    }
    
    /**
     * Get all subjects as a flat map for quick lookup
     */
    private val allSubjectsMap: Map<Long, SubjectInfo> by lazy {
        (PRELIMS_SUBJECTS + MAINS_PAPERS + OPTIONAL_SUBJECTS).associateBy { it.id }
    }
    
    /**
     * Get subject info by ID
     */
    fun getSubjectById(id: Long): SubjectInfo? = allSubjectsMap[id]
}

/**
 * Centralized resolver for subject names
 * Eliminates duplicate name resolution logic across screens
 */
object SubjectNameResolver {
    
    /**
     * Get subject name with fallback to constants
     * 
     * @param id Subject ID
     * @param topics Current topics list to try finding name from
     * @param preparationType Preparation type for context-specific fallback
     * @return Subject name
     */
    fun getSubjectName(
        id: Long,
        topics: List<TopicWithProgress>,
        preparationType: PreparationType = PreparationType.PRELIMS
    ): String {
        // First try to get from topics
        topics.firstOrNull { it.topic.subjectId == id }?.topic?.name?.let { return it }
        topics.firstOrNull { it.topic.id == id }?.topic?.name?.let { return it }
        
        // Fallback to centralized constants
        SubjectConstants.getSubjectById(id)?.name?.let { return it }
        
        // Ultimate fallback
        return "Subject Details"
    }
    
    /**
     * Get subject description with fallback
     */
    fun getSubjectDescription(id: Long): String {
        return SubjectConstants.getSubjectById(id)?.description ?: "UPSC Subject"
    }
}

/**
 * Reusable composable effect for initializing syllabus subject screens
 * Eliminates duplicate LaunchedEffect blocks across all subject screens
 * 
 * @param subjectId The subject ID to load
 * @param preparationType The preparation type (PRELIMS, MAINS, etc.)
 * @param viewModel The SyllabusViewModel instance
 * @param screenName Name of the screen for logging purposes
 * @param onInitialized Optional callback after initialization
 */
@Composable
fun SyllabusSubjectInitEffect(
    subjectId: Long,
    preparationType: PreparationType,
    viewModel: SyllabusViewModel,
    screenName: String,
    onInitialized: (() -> Unit)? = null
) {
    LaunchedEffect(subjectId) {
        Timber.d("$screenName: Initializing subject $subjectId with $preparationType")
        
        // Standard initialization sequence
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(preparationType))
        viewModel.onEvent(SyllabusEvent.ClearError)
        viewModel.onEvent(SyllabusEvent.SelectSubject(null)) // Clear previous selection
        viewModel.onEvent(SyllabusEvent.SelectSubject(subjectId))
        viewModel.onEvent(SyllabusEvent.RefreshTopics)
        
        Timber.d("$screenName loaded for subject ID: $subjectId")
        onInitialized?.invoke()
    }
}

/**
 * Reusable composable effect for initializing syllabus overview screens
 * For screens that show all subjects of a preparation type
 * 
 * @param preparationType The preparation type to load
 * @param viewModel The SyllabusViewModel instance
 * @param uiStateTopicsEmpty Whether topics are empty in UI state
 * @param isLoading Whether currently loading
 * @param screenName Name of the screen for logging
 */
@Composable
fun SyllabusOverviewInitEffect(
    preparationType: PreparationType,
    viewModel: SyllabusViewModel,
    uiStateTopicsEmpty: Boolean,
    isLoading: Boolean,
    screenName: String
) {
    LaunchedEffect(Unit) {
        Timber.d("$screenName: Initializing overview for $preparationType")
        viewModel.onEvent(SyllabusEvent.SelectPreparationType(preparationType))
        
        if (uiStateTopicsEmpty && !isLoading) {
            viewModel.onEvent(SyllabusEvent.RefreshTopics)
        }
        
        Timber.d("$screenName initialized")
    }
}
