package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.config.EyeComfortLevel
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
    val language: String = "English",
    val isEyeComfortMode: Boolean = false,
    val examTarget: String = "UPSC CSE 2025",
    val optionalSubject: String = "Not Selected",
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
    
    init {
        loadPreferences()
        
        // Observe theme from ThemeManager to keep UI in sync
        viewModelScope.launch {
            themeManager.currentTheme.collect { theme ->
                _uiState.update { it.copy(theme = theme) }
            }
        }
    }
    
    private fun loadPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                Timber.d("Loading preferences...")
                
                // Load all user preferences
                val language = preferencesRepository.getLanguage()
                val eyeComfortMode = preferencesRepository.getEyeComfortMode()
                val examTarget = preferencesRepository.getExamTarget()
                val optionalSubject = preferencesRepository.getOptionalSubject()
                
                // Get theme directly from ThemeManager to avoid duplication
                val theme = themeManager.getCurrentTheme()
                
                Timber.d("Preferences loaded - Theme: $theme, Language: $language, EyeComfort: $eyeComfortMode")
                
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        theme = theme,
                        language = language,
                        isEyeComfortMode = eyeComfortMode,
                        examTarget = examTarget,
                        optionalSubject = optionalSubject,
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
                themeManager.setTheme(theme)
                
                Timber.d("Theme updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save theme")
                _uiState.update { it.copy(error = "Failed to save theme: ${e.message}") }
            }
        }
    }
    
    // Eye comfort mode setter
    fun setEyeComfortMode(enabled: Boolean) {
        viewModelScope.launch {
            try {
                Timber.d("Setting eye comfort mode to: $enabled")
                _uiState.update { it.copy(isEyeComfortMode = enabled) }
                
                // Update through ThemeManager
                themeManager.updateEyeComfortLevel(
                    if (enabled) EyeComfortLevel.MEDIUM else EyeComfortLevel.OFF
                )
                
                Timber.d("Eye comfort mode updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save eye comfort mode")
                _uiState.update { it.copy(error = "Failed to save eye comfort mode: ${e.message}") }
            }
        }
    }
    
    // Language setter
    fun setLanguage(language: String) {
        viewModelScope.launch {
            try {
                Timber.d("Setting language to: $language")
                _uiState.update { it.copy(language = language) }
                preferencesRepository.setLanguage(language)
                
                Timber.d("Language updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save language")
                _uiState.update { it.copy(error = "Failed to save language: ${e.message}") }
            }
        }
    }
    
    // Exam target setter
    fun setExamTarget(target: String) {
        viewModelScope.launch {
            try {
                Timber.d("Setting exam target to: $target")
                _uiState.update { it.copy(examTarget = target) }
                preferencesRepository.setExamTarget(target)
                
                Timber.d("Exam target updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save exam target")
                _uiState.update { it.copy(error = "Failed to save exam target: ${e.message}") }
            }
        }
    }
    
    // Optional subject setter
    fun setOptionalSubject(subject: String) {
        viewModelScope.launch {
            try {
                Timber.d("Setting optional subject to: $subject")
                _uiState.update { it.copy(optionalSubject = subject) }
                preferencesRepository.setOptionalSubject(subject)
                
                Timber.d("Optional subject updated successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to save optional subject")
                _uiState.update { it.copy(error = "Failed to save optional subject: ${e.message}") }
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