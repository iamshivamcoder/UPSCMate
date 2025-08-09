package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.ui.theme.config.ThemeType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class PreferencesUiState(
    val isLoading: Boolean = false,
    val theme: ThemeType = ThemeType.SYSTEM,
    val examTarget: String = "UPSC CSE 2025",
    val error: String? = null
)

/**
 * ViewModel for the preference screen.
 * Optimized to work with ThemeManager instead of duplicating logic.
 */
@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val themeManager: ThemeManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PreferencesUiState(isLoading = true))
    val uiState: StateFlow<PreferencesUiState> = _uiState.asStateFlow()
    
    // Define a key for exam target preference
    private val EXAM_TARGET_KEY = "exam_target"

    init {
        loadPreferences()
        
        // Observe theme from ThemeManager to keep UI in sync
        viewModelScope.launch {
            themeManager.themeConfig.collect { config ->
                _uiState.update { it.copy(theme = config.themeType) }
            }
        }
    }
    
    private fun loadPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                Timber.d("Loading preferences...")
                
                // Load all user preferences
                val examTargetValue = preferencesRepository.getPreference(
                    category = UserPreferencesRepository.CATEGORY_STUDY,
                    key = EXAM_TARGET_KEY,
                    defaultValue = "UPSC CSE 2025"
                )
                
                // Get theme directly from ThemeManager to avoid duplication
                val theme = themeManager.themeConfig.value.themeType
                
                Timber.d("Preferences loaded - Theme: $theme, Exam Target: $examTargetValue")
                
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        theme = theme,
                        examTarget = examTargetValue,
                        error = null
                    )
                }
                
            } catch (e: Exception) {
                Timber.e(e, "Failed to load preferences")
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load preferences: ${e.message}"
                    )
                }
            }
        }
    }
    
    // Theme setter - uses ThemeManager to ensure consistency
    fun setTheme(theme: ThemeType) {
        viewModelScope.launch {
            try {
                Timber.d("Setting theme to: $theme")
                
                // Update theme through ThemeManager
                // ThemeManager will handle updating ThemePreferencesStore
                // which in turn will update UserPreferencesRepository
                themeManager.updateThemeType(theme)
                
                Timber.d("Theme updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save theme")
                _uiState.update { it.copy(error = "Failed to save theme: ${e.message}") }
            }
        }
    }
    

    
    // Exam target setter
    fun setExamTarget(target: String) {
        viewModelScope.launch {
            try {
                Timber.d("Setting exam target to: $target")
                preferencesRepository.setPreference(
                    category = UserPreferencesRepository.CATEGORY_STUDY,
                    key = EXAM_TARGET_KEY, 
                    value = target
                )
                _uiState.update { it.copy(examTarget = target) } // Update UI state after successful save
                
                Timber.d("Exam target updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save exam target")
                _uiState.update { it.copy(error = "Failed to save exam target: ${e.message}") }
            }
        }
    }
    

    
    // Study goals setter
    fun updateStudyGoals(dailyGoalMinutes: Int, weeklyGoalHours: Int) {
        viewModelScope.launch {
            try {
                Timber.d("Setting study goals - daily: $dailyGoalMinutes minutes, weekly: $weeklyGoalHours hours")
                preferencesRepository.setStudyGoals(dailyGoalMinutes, weeklyGoalHours)
                
                Timber.d("Study goals updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save study goals")
                _uiState.update { it.copy(error = "Failed to save study goals: ${e.message}") }
            }
        }
    }
    
    // Clear error
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}