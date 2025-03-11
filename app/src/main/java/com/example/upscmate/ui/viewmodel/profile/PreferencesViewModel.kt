package com.example.upscmate.ui.viewmodel.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.ui.theme.config.ThemeType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PreferencesUiState(isLoading = true))
    val uiState: StateFlow<PreferencesUiState> = _uiState.asStateFlow()
    
    init {
        loadPreferences()
    }
    
    private fun loadPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // Load all preferences in parallel
                val theme = preferencesRepository.getThemePreference()
                val eyeComfortMode = preferencesRepository.getEyeComfortMode()
                val language = preferencesRepository.getLanguage()
                val examTarget = preferencesRepository.getExamTarget()
                val optionalSubject = preferencesRepository.getOptionalSubject()
                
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
                
                // Update ThemeManager
                ThemeManager.getInstance(context).updateThemeType(theme)
                
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = "Failed to load preferences: ${e.message}"
                    )
                }
            }
        }
    }
    
    // Theme setter
    fun setTheme(theme: ThemeType) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(theme = theme) }
                preferencesRepository.setThemePreference(theme)
                
                // Update ThemeManager
                ThemeManager.getInstance(context).updateThemeType(theme)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save theme: ${e.message}") }
            }
        }
    }
    
    // Eye comfort mode setter
    fun setEyeComfortMode(enabled: Boolean) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isEyeComfortMode = enabled) }
                preferencesRepository.setEyeComfortMode(enabled)
                
                // Also update the ThemeConfig singleton for immediate UI updates
                ThemeConfig.isEyeComfortMode = enabled
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save eye comfort mode: ${e.message}") }
            }
        }
    }
    
    // Language setter
    fun setLanguage(language: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(language = language) }
                preferencesRepository.setLanguage(language)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save language: ${e.message}") }
            }
        }
    }
    
    // Exam target setter
    fun setExamTarget(target: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(examTarget = target) }
                preferencesRepository.setExamTarget(target)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save exam target: ${e.message}") }
            }
        }
    }
    
    // Optional subject setter
    fun setOptionalSubject(subject: String) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(optionalSubject = subject) }
                preferencesRepository.setOptionalSubject(subject)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to save optional subject: ${e.message}") }
            }
        }
    }
    
    // Clear error
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}