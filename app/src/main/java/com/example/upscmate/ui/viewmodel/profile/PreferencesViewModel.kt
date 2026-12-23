package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.repository.profile.PreferencesKeys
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
    val examTarget: String = "UPSC CSE 2026",
    val dailyGoalMinutes: Int = 120,
    val weeklyGoalHours: Int = 14,
    override val isLoading: Boolean = false,
    override val error: String? = null,
    override val message: String? = null
) : UiState {
    override fun copyCommon(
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

        val defaultTarget = "UPSC CSE ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 1}"
        val examTargetValue = preferencesRepository.getPreference(
            key = PreferencesKeys.EXAM_TARGET.name,
            defaultValue = defaultTarget
        ) as? String ?: defaultTarget

        val dailyGoal = (preferencesRepository.getPreference(
            key = PreferencesKeys.DAILY_GOAL_MINUTES.name,
            defaultValue = 120
        ) as? Number)?.toInt() ?: 120

        val weeklyGoal = (preferencesRepository.getPreference(
            key = PreferencesKeys.WEEKLY_GOAL_HOURS.name,
            defaultValue = 14
        ) as? Number)?.toInt() ?: 14

        val theme = themeManager.themeConfig.value.themeType

        Timber.d("Preferences loaded - Theme: $theme, Exam Target: $examTargetValue, Daily: $dailyGoal, Weekly: $weeklyGoal")

        updateState { state ->
            state.copy(
                theme = theme,
                examTarget = examTargetValue,
                dailyGoalMinutes = dailyGoal,
                weeklyGoalHours = weeklyGoal
            )
        }
    }

    // Theme setter - uses ThemeManager to ensure consistency
    fun setTheme(theme: ThemeType) = launchWithLoading(
        onError = { setError("Failed to save theme: $it") }
    ) {
        Timber.d("Setting theme to: $theme")
        themeManager.updateThemeType(theme)
        preferencesRepository.setPreference(
            key = UserPreferencesRepository.KEY_THEME,
            value = theme.name.lowercase()
        )
        setMessage("Theme updated")
        Timber.d("Theme updated successfully")
    }

    // Exam target setter
    fun setExamTarget(target: String) = launchWithLoading(
        onError = { setError("Failed to save exam target: $it") }
    ) {
        Timber.d("Setting exam target to: $target")
        preferencesRepository.setPreference(
            key = PreferencesKeys.EXAM_TARGET.name,
            value = target
        )
        updateState { it.copy(examTarget = target, message = "Exam target saved") }
        Timber.d("Exam target updated successfully")
    }

    // Study goals setter
    fun updateStudyGoals(dailyGoalMinutes: Int, weeklyGoalHours: Int) = launchWithLoading(
        onError = { setError("Failed to save study goals: $it") }
    ) {
        val safeDaily = dailyGoalMinutes.coerceIn(30, 480)
        val safeWeekly = weeklyGoalHours.coerceIn(7, 56)
        Timber.d("Setting study goals - daily: $safeDaily minutes, weekly: $safeWeekly hours")
        preferencesRepository.setPreference(key = PreferencesKeys.DAILY_GOAL_MINUTES.name, value = safeDaily)
        preferencesRepository.setPreference(key = PreferencesKeys.WEEKLY_GOAL_HOURS.name, value = safeWeekly)
        updateState {
            it.copy(
                dailyGoalMinutes = safeDaily,
                weeklyGoalHours = safeWeekly,
                message = "Study goals saved"
            )
        }
        Timber.d("Study goals updated successfully")
    }

    fun clearMessage() {
        setMessage(null)
    }
}