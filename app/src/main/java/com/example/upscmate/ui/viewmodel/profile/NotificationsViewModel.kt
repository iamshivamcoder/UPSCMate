package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository.NotificationPreferences
import com.example.upscmate.ui.viewmodel.common.BaseViewModel
import com.example.upscmate.ui.viewmodel.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

/**
 * UI State for Notifications screen
 */
data class NotificationsUiState(
    val preferences: NotificationPreferences = NotificationPreferences(),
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
 * ViewModel for managing notification preferences
 * MIGRATED TO BaseViewModel
 */
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : BaseViewModel<NotificationsUiState>(NotificationsUiState()) {

    @Volatile
    private var isObserving = false

    /**
     * Load notification preferences from the repository (idempotent — avoids duplicate collectors)
     */
    fun loadNotificationPreferences() {
        if (isObserving) return
        isObserving = true
        launch {
            userPreferencesRepository.getNotificationPreferences()
                .catch { e ->
                    isObserving = false
                    setError("Error loading notification preferences: ${e.message}")
                }
                .collectLatest { preferences ->
                    updateState { it.copy(preferences = preferences) }
                }
        }
    }

    /**
     * Update a specific notification preference
     */
    fun updateNotificationPreference(key: String, enabled: Boolean) = launchWithLoading {
        userPreferencesRepository.updateNotificationPreference(key, enabled)

        // Update local state based on key
        updateState { state ->
            val updated = when (key) {
                UserPreferencesRepository.KEY_NOTIFICATIONS_ENABLED ->
                    state.preferences.copy(notificationsEnabled = enabled)
                UserPreferencesRepository.KEY_STUDY_REMINDERS ->
                    state.preferences.copy(studyRemindersEnabled = enabled)
                UserPreferencesRepository.KEY_GOAL_UPDATES ->
                    state.preferences.copy(goalUpdatesEnabled = enabled)
                UserPreferencesRepository.KEY_REVISION_ALERTS ->
                    state.preferences.copy(revisionAlertsEnabled = enabled)
                UserPreferencesRepository.KEY_TEST_RESULTS ->
                    state.preferences.copy(testResultsEnabled = enabled)
                UserPreferencesRepository.KEY_NEW_CONTENT ->
                    state.preferences.copy(newContentEnabled = enabled)
                else -> state.preferences
            }
            state.copy(preferences = updated, message = "Notification preference saved")
        }
    }

    fun clearMessage() {
        setMessage(null)
    }
}