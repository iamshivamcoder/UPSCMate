package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository.NotificationPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _notificationPreferences = MutableStateFlow(NotificationPreferences())
    val notificationPreferences: StateFlow<NotificationPreferences> = _notificationPreferences.asStateFlow()

    /**
     * Load notification preferences from the repository
     */
    fun loadNotificationPreferences() {
        viewModelScope.launch {
            userPreferencesRepository.getNotificationPreferences()
                .catch { e ->
                    Timber.e(e, "Error loading notification preferences")
                }
                .collectLatest { preferences ->
                    _notificationPreferences.value = preferences
                }
        }
    }

    /**
     * Update a specific notification preference
     */
    fun updateNotificationPreference(key: String, enabled: Boolean) {
        viewModelScope.launch {
            try {
                userPreferencesRepository.updateNotificationPreference(key, enabled)
                
                // Update local state
                when (key) {
                    UserPreferencesRepository.KEY_NOTIFICATIONS_ENABLED ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            notificationsEnabled = enabled
                        )
                    UserPreferencesRepository.KEY_STUDY_REMINDERS ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            studyRemindersEnabled = enabled
                        )
                    UserPreferencesRepository.KEY_GOAL_UPDATES ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            goalUpdatesEnabled = enabled
                        )
                    UserPreferencesRepository.KEY_REVISION_ALERTS ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            revisionAlertsEnabled = enabled
                        )
                    UserPreferencesRepository.KEY_TEST_RESULTS ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            testResultsEnabled = enabled
                        )
                    UserPreferencesRepository.KEY_NEW_CONTENT ->
                        _notificationPreferences.value = _notificationPreferences.value.copy(
                            newContentEnabled = enabled
                        )
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to update notification preference: $key")
            }
        }
    }
}