package com.example.upscmate.ui.viewmodel.profile

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import timber.log.Timber
import javax.inject.Inject

/**
 * UI State for Preferences screen
 */
data class PreferencesUiState(
    val theme: ThemeType = ThemeType.SYSTEM,
    val examTarget: String = "UPSC CSE 2025",
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copy(
        isLoading: Boolean,
        error: String?,
        message: String?
    ): UiState = copy(
        isLoading = isLoading,
        error = error,
        message = message
    )
}

/**
 * ViewModel for the preference screen.
 * Optimized to work with ThemeManager instead of duplicating logic.
 * 
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val themeManager: ThemeManager
) : BaseViewModel<PreferencesUiState>(PreferencesUiState(isLoading = true)) {

    // Define keys for preferences
    private val EXAM_TARGET_KEY = stringPreferencesKey("exam_target")
    private val DAILY_GOAL_KEY = intPreferencesKey("daily_study_goal_minutes")
    private val WEEKLY_GOAL_KEY = intPreferencesKey("weekly_study_goal_hours")

    init {
        loadPreferences()

        // Observe theme from ThemeManager to keep UI in sync
        launch {
            themeManager.themeConfig.collect { config ->
                updateState { it.copy(theme = config.themeType) }
            }
        }
    }

    private fun loadPreferences() = launchWithLoading {
        Timber.d("Loading preferences...")

        // Load exam target preference
        val examTargetValue = preferencesRepository.getPreference(
            key = EXAM_TARGET_KEY.name, 
            defaultValue = "UPSC CSE 2025"
        ) as String

        // Get theme directly from ThemeManager to avoid duplication
        val theme = themeManager.themeConfig.value.themeType

        Timber.d("Preferences loaded - Theme: $theme, Exam Target: $examTargetValue")

        updateState { state ->
            state.copy(
                theme = theme,
                examTarget = examTargetValue
            )
        }
    }

    // Theme setter - uses ThemeManager to ensure consistency
    fun setTheme(theme: ThemeType) = launchWithLoading(
        onError = { setError("Failed to save theme: $it") }
    ) {
        Timber.d("Setting theme to: $theme")
        themeManager.updateThemeType(theme)
        Timber.d("Theme updated successfully")
    }

    // Exam target setter
    fun setExamTarget(target: String) = launchWithLoading(
        onError = { setError("Failed to save exam target: $it") }
    ) {
        Timber.d("Setting exam target to: $target")
        preferencesRepository.setPreference( 
            key = EXAM_TARGET_KEY.name, 
            value = target
        )
        updateState { it.copy(examTarget = target) }
        Timber.d("Exam target updated successfully")
    }

    // Study goals setter
    fun updateStudyGoals(dailyGoalMinutes: Int, weeklyGoalHours: Int) = launchWithLoading(
        onError = { setError("Failed to save study goals: $it") }
    ) {
        Timber.d("Setting study goals - daily: $dailyGoalMinutes minutes, weekly: $weeklyGoalHours hours")
        preferencesRepository.setPreference(key = DAILY_GOAL_KEY.name, value = dailyGoalMinutes) 
        preferencesRepository.setPreference(key = WEEKLY_GOAL_KEY.name, value = weeklyGoalHours) 
        Timber.d("Study goals updated successfully")
    }
}