package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.viewmodel.common.BaseViewModelTest
import com.example.upscmate.util.Resource
import com.google.common.truth.Truth.assertThat
import com.google.firebase.storage.FirebaseStorage
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest : BaseViewModelTest() {

    @Test
    fun `loads cached profile, computes real study hours and streak, and completes onboarding`() = runTest {
        val authRepo = mockk<AuthRepository>(relaxed = true)
        val profileRepo = mockk<ProfileRepository>(relaxed = true)
        val practiceRepo = mockk<PracticeRepository>(relaxed = true)
        val storage = mockk<FirebaseStorage>(relaxed = true)
        val sessionDao = mockk<StudySessionDao>(relaxed = true)
        val progressDao = mockk<StudyProgressDao>(relaxed = true)
        val userManager = mockk<UserManager>(relaxed = true)

        val incompleteProfile = UserProfile(
            userId = "uid-1",
            displayName = "Shivam",
            email = "shivam@upscmate.in",
            createdAt = 1L,
            examType = null,
            targetYear = null
        )

        every { authRepo.getCurrentUserId() } returns "uid-1"
        every { authRepo.getCurrentUserEmail() } returns "shivam@upscmate.in"
        coEvery { profileRepo.getCurrentProfileDirectly() } returns incompleteProfile
        coEvery { profileRepo.syncProfileFromFirestore("uid-1") } returns null
        every { userManager.userIdForDatabase } returns 7L
        every { sessionDao.getSessionsBetweenDates(any(), any(), 7L) } returns flowOf(
            listOf(
                StudySessionEntity(userId = 7L, startTime = 100L, duration = 7_200_000, sessionType = SessionType.FOCUS),
                StudySessionEntity(userId = 7L, startTime = 200L, duration = 3_600_000, sessionType = SessionType.FOCUS)
            )
        )
        every { progressDao.getStreakCount("uid-1", any(), any()) } returns flowOf(5)
        coEvery { practiceRepo.getPracticeStats() } returns Resource.Error("offline")

        val vm = ProfileViewModel(
            authRepository = authRepo,
            profileRepository = profileRepo,
            practiceRepository = practiceRepo,
            userProfileMapper = UserProfileMapper(),
            firebaseStorage = storage,
            studySessionDao = sessionDao,
            studyProgressDao = progressDao,
            userManager = userManager
        )
        advanceUntilIdle()

        assertThat(vm.uiState.value).isEqualTo(ProfileUiState.Success)
        assertThat(vm.onboardingState.value).isEqualTo(OnboardingState.Required)
        assertThat(vm.studyStats.value.studyHours).isEqualTo(3)
        assertThat(vm.studyStats.value.streakDays).isEqualTo(5)

        val completedProfile = incompleteProfile.copy(
            examType = "Civil Services Exam",
            targetYear = 2027,
            attemptNumber = 1,
            optionalSubject = "Sociology",
            preparationStage = "Intermediate",
            dailyGoalMinutes = 180,
            weeklyGoalHours = 21
        )
        coEvery { authRepo.updateUserProfile(any()) } returns Result.success(completedProfile)

        vm.completeOnboarding(
            displayName = "Shivam",
            photoUrl = null,
            examType = "Civil Services Exam",
            targetYear = 2027,
            attemptNumber = 1,
            optionalSubject = "Sociology",
            preparationStage = "Intermediate",
            dailyGoalMinutes = 180,
            weeklyGoalHours = 21
        )
        advanceUntilIdle()

        // completeOnboarding switches briefly to Dispatchers.IO, so wait for the state transition
        var attempts = 0
        while (vm.onboardingState.value != OnboardingState.Completed && attempts < 40) {
            Thread.sleep(25)
            advanceUntilIdle()
            attempts++
        }

        assertThat(vm.onboardingState.value).isEqualTo(OnboardingState.Completed)
        assertThat(vm.uiState.value).isEqualTo(ProfileUiState.Success)
        assertThat(vm.userProfile.value?.optionalSubject).isEqualTo("Sociology")
    }
}
