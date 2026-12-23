package com.example.upscmate.domain.mapper

import com.example.upscmate.domain.model.profile.UserProfile
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class UserProfileMapperTest {

    private val mapper = UserProfileMapper()

    @Test
    fun `round trip preserves all 16 UPSC, stats, and settings fields`() {
        val original = UserProfile(
            userId = "uid-42",
            displayName = "Aarav",
            email = "aarav@upscmate.in",
            photoUrl = "https://example.com/a.jpg",
            createdAt = 1_000L,
            lastLogin = 2_000L,
            bio = "CSE aspirant",
            phoneNumber = "9999999999",
            examType = "Civil Services Exam",
            targetYear = 2027,
            attemptNumber = 2,
            optionalSubject = "Anthropology",
            preparationStage = "Revision",
            dailyGoalMinutes = 240,
            weeklyGoalHours = 28,
            streakDays = 14,
            totalStudyHours = 120,
            questionsAttempted = 850,
            testsCompleted = 12,
            notificationsEnabled = false,
            dailyReminderTime = "07:30",
            weeklyReportEnabled = true,
            darkModeEnabled = true,
            appTheme = "dark"
        )

        val entity = mapper.mapToEntity(original)
        val restored = mapper.mapToDomain(entity)

        assertThat(restored).isEqualTo(original)
    }

    @Test
    fun `blank email maps to null in Room entity and back to empty string in domain`() {
        val original = UserProfile(
            userId = "uid-blank",
            displayName = "User",
            email = "",
            createdAt = 1_000L
        )

        val entity = mapper.mapToEntity(original)
        assertThat(entity.email).isNull()

        val restored = mapper.mapToDomain(entity)
        assertThat(restored.email).isEmpty()
    }
}
