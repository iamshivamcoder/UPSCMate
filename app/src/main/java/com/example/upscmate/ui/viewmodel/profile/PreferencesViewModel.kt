package com.example.upscmate.ui.viewmodel.profile

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.ui.theme.config.ThemeType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
// import kotlinx.coroutines.flow.first // Not needed if getPreference returns T directly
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
    private val EXAM_TARGET_KEY = stringPreferencesKey("exam_target")
    private val DAILY_GOAL_KEY = intPreferencesKey("daily_study_goal_minutes")
    private val WEEKLY_GOAL_KEY = intPreferencesKey("weekly_study_goal_hours")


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

                // Load exam target preference
                val examTargetValue = preferencesRepository.getPreference(
                    key = EXAM_TARGET_KEY.name, 
                    defaultValue = "UPSC CSE 2025"
                ) as String // Assuming getPreference returns Any, so cast to String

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
                themeManager.updateThemeType(theme) // This should internally use UserPreferencesRepository.setPreference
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
                    key = EXAM_TARGET_KEY.name, 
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
                preferencesRepository.setPreference(key = DAILY_GOAL_KEY.name, value = dailyGoalMinutes) 
                preferencesRepository.setPreference(key = WEEKLY_GOAL_KEY.name, value = weeklyGoalHours) 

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