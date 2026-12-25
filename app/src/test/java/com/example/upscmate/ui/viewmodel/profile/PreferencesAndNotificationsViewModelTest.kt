package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.repository.profile.PreferencesKeys
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository.NotificationPreferences
import com.example.upscmate.ui.theme.config.ThemeConfig
import com.example.upscmate.ui.theme.config.ThemeManager
import com.example.upscmate.ui.theme.config.ThemeType
import com.example.upscmate.ui.viewmodel.common.BaseViewModelTest
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesAndNotificationsViewModelTest : BaseViewModelTest() {

    private fun waitUntil(timeoutMs: Long = 2000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate() && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
        }
    }

    @Test
    fun `preferencesViewModel clamps and persists study goals and exam target`() = runTest(testDispatcher) {
        val repo = mockk<UserPreferencesRepository>(relaxed = true)
        val themeManager = mockk<ThemeManager>(relaxed = true)
        val themeFlow = MutableStateFlow(ThemeConfig(themeType = ThemeType.SYSTEM))
        every { themeManager.themeConfig } returns themeFlow
        coEvery { repo.getPreference(key = PreferencesKeys.EXAM_TARGET.name, defaultValue = any()) } returns "UPSC CSE 2027"
        coEvery { repo.getPreference(key = PreferencesKeys.DAILY_GOAL_MINUTES.name, defaultValue = any()) } returns 120
        coEvery { repo.getPreference(key = PreferencesKeys.WEEKLY_GOAL_HOURS.name, defaultValue = any()) } returns 14

        val vm = PreferencesViewModel(repo, themeManager)
        waitUntil { !vm.uiState.value.isLoading }

        vm.updateStudyGoals(dailyGoalMinutes = 999, weeklyGoalHours = 2)
        waitUntil { vm.uiState.value.dailyGoalMinutes == 480 && vm.uiState.value.weeklyGoalHours == 7 }

        assertThat(vm.uiState.value.dailyGoalMinutes).isEqualTo(480)
        assertThat(vm.uiState.value.weeklyGoalHours).isEqualTo(7)
        coVerify { repo.setPreference(key = PreferencesKeys.DAILY_GOAL_MINUTES.name, value = 480) }
        coVerify { repo.setPreference(key = PreferencesKeys.WEEKLY_GOAL_HOURS.name, value = 7) }

        vm.setExamTarget("UPSC CSE 2028")
        waitUntil { vm.uiState.value.examTarget == "UPSC CSE 2028" }
        assertThat(vm.uiState.value.examTarget).isEqualTo("UPSC CSE 2028")
        coVerify { repo.setPreference(key = PreferencesKeys.EXAM_TARGET.name, value = "UPSC CSE 2028") }
    }

    @Test
    fun `notificationsViewModel guards duplicate collectors and persists toggles`() = runTest(testDispatcher) {
        val repo = mockk<UserPreferencesRepository>(relaxed = true)
        every { repo.getNotificationPreferences() } returns flowOf(
            NotificationPreferences(
                notificationsEnabled = true,
                revisionAlertsEnabled = true,
                goalUpdatesEnabled = false
            )
        )

        val vm = NotificationsViewModel(repo)
        vm.loadNotificationPreferences()
        vm.loadNotificationPreferences()
        vm.loadNotificationPreferences()
        waitUntil { !vm.uiState.value.preferences.goalUpdatesEnabled }

        verify(exactly = 1) { repo.getNotificationPreferences() }

        vm.updateNotificationPreference(UserPreferencesRepository.KEY_REVISION_ALERTS, false)
        waitUntil { !vm.uiState.value.preferences.revisionAlertsEnabled }

        assertThat(vm.uiState.value.preferences.revisionAlertsEnabled).isFalse()
        assertThat(vm.uiState.value.message).isNotNull()
        coVerify(exactly = 1) {
            repo.updateNotificationPreference(UserPreferencesRepository.KEY_REVISION_ALERTS, false)
        }
    }
}
