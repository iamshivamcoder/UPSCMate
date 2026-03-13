package com.example.upscmate.ui.viewmodel.profile

import app.cash.turbine.test
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.storage.FirebaseStorage
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@ExperimentalCoroutinesApi
class MainCoroutineRule : TestWatcher() {
    private val dispatcher = StandardTestDispatcher()
    override fun starting(description: Description) {
        super.starting(description)
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        super.finished(description)
        Dispatchers.resetMain()
    }
    fun advanceUntilIdle() = dispatcher.scheduler.advanceUntilIdle()
}

@ExperimentalCoroutinesApi
class ProfileViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var viewModel: ProfileViewModel

    private val authRepository: AuthRepository = mockk()
    private val profileRepository: ProfileRepository = mockk()
    private val practiceRepository: PracticeRepository = mockk()
    private val userProfileMapper: UserProfileMapper = mockk()
    private val firebaseStorage: FirebaseStorage = mockk()

    @Before
    fun setUp() {
        val mockUserDomain = UserProfile(userId = "testUserId", displayName = "Test User", email = "test@example.com", photoUrl = null)

        every { authRepository.isUserSignedIn() } returns true
        every { authRepository.getCurrentUserId() } returns "testUserId"

        val mockUiModel = mockk<com.example.upscmate.ui.model.UiUserProfile>(relaxed = true)

        // This makes sure we return a non-null UserProfile which is required by the repository signature
        coEvery { profileRepository.getUserProfile() } returns flowOf(mockUserDomain)
        coEvery { profileRepository.getCurrentProfileDirectly() } returns mockUserDomain
        coEvery { userProfileMapper.mapToUiModel(any()) } returns mockUiModel

        viewModel = ProfileViewModel(
            authRepository,
            profileRepository,
            practiceRepository,
            userProfileMapper,
            firebaseStorage
        )
    }

    @Test
    fun `initial profile load updates state successfully`() = runTest {
        val mockUserDomain = UserProfile(userId = "testUserId", displayName = "Test User", email = "test@example.com")
        
        coEvery { authRepository.getCurrentUserId() } returns "testUserId"
        coEvery { profileRepository.getUserProfile() } returns flowOf(mockUserDomain)
        coEvery { profileRepository.getCurrentProfileDirectly() } returns mockUserDomain

        // Assume mapping works
        val mockUiModel = mockk<com.example.upscmate.ui.model.UiUserProfile>(relaxed = true)
        every { mockUiModel.userId } returns "testUserId"
        every { mockUiModel.displayName } returns "Test User"
        every { mockUiModel.email } returns "test@example.com"

        coEvery { userProfileMapper.mapToUiModel(any()) } returns mockUiModel

        // Let it initialize
        mainCoroutineRule.advanceUntilIdle()
        
        viewModel.uiState.test {
            val item = awaitItem()
            assertThat(item).isInstanceOf(ProfileUiState.Success::class.java)
            cancelAndConsumeRemainingEvents()
        }
    }
}
