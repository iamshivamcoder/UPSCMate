package com.example.upscmate.ui.viewmodel.profile

import app.cash.turbine.test
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyProgressRepository
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.model.UiUserProfile
import com.google.firebase.storage.FirebaseStorage
import io.mockk.coEvery
import io.mockk.coVerify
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

// --- MainCoroutineRule ---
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
    fun advanceTimeBy(delayMillis: Long) = dispatcher.scheduler.advanceTimeBy(delayMillis)
}

// --- Placeholder Data Classes (adjust to actual project structures if different) ---
// These would ideally be imported from the main source set if they are complex,
// or defined here if simple enough for test purposes.

// Assuming UserProfile domain model looks something like this:
data class TestUserProfileDomain(
    val userId: String,
    val name: String,
    val email: String?,
    val photoUrl: String?,
    val examType: String? = null,
    val targetYear: Int? = null,
    val attemptNumber: Int? = null,
    val optionalSubject: String? = null,
    val preparationStage: String? = null,
    val dailyGoalMinutes: Int = 0,
    val weeklyGoalHours: Int = 0,
    val lastActive: Long = 0L,
    val joinDate: Long = 0L,
    // Stats
    val totalStudyHours: Int = 0,
    val questionsAttempted: Int = 0,
    val testsCompleted: Int = 0,
    val streakDays: Int = 0
)

@ExperimentalCoroutinesApi
class ProfileViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()

    private lateinit var viewModel: ProfileViewModel

    // MockK Mocks
    private val authRepository: AuthRepository = mockk()
    private val profileRepository: ProfileRepository = mockk()
    private val studyProgressRepository: StudyProgressRepository = mockk()
    private val practiceRepository: PracticeRepository = mockk()
    private val userProfileMapper: UserProfileMapper = mockk()
    private val firebaseStorage: FirebaseStorage = mockk() // Mocked but not used in this specific test

    @Before
    fun setUp() {
        // Default mock behaviors
        every { authRepository.isUserSignedIn() } returns true
        every { authRepository.getCurrentUserId() } returns "testUserId"
        // For getAuthenticatedUserEmail, ProfileViewModel uses FirebaseAuth.getInstance().currentUser directly.
        // We will mock authRepository.currentUserFlow as per instruction for testing other parts.
        val mockUserDomain = UserProfile(userId = "testUserId", name = "Test User", email = "test@example.com", photoUrl = null)
        every { authRepository.currentUserFlow } returns flowOf(mockUserDomain)

        viewModel = ProfileViewModel(
            authRepository,
            profileRepository,
            studyProgressRepository,
            practiceRepository,
            userProfileMapper,
            firebaseStorage
        )
    }

    @After
    fun tearDown() {
        // Optional: Clear mocks or other cleanup
    }

    @Test
    fun `initialProfileLoad_userExists_profileLoadedSuccessfully`() = runTest {
        // Arrange
        val testUserId = "testUserId"
        val sampleEmail = "test@example.com"

        val sampleUserProfileEntity = UserProfileEntity(
            userId = testUserId,
            name = "Test User",
            email = sampleEmail, // Email in entity
            photoUrl = null,
            examType = "CSE",
            targetYear = 2025
        )
        // Use the actual domain UserProfile if available, otherwise the test one
        val sampleDomainProfile = com.example.upscmate.domain.model.profile.UserProfile(
            userId = testUserId,
            name = "Test User",
            email = sampleEmail, // Email from domain
            photoUrl = null,
            examType = "CSE",
            targetYear = 2025
        )
        // Mock UiUserProfile completely since we can't access the actual class
        val sampleUiUserProfile = mockk<UiUserProfile>(relaxed = true) {
            every { id } returns testUserId.hashCode() // Generate consistent Int id from String
            every { name } returns "Test User"
            every { email } returns sampleEmail
            every { photoUrl } returns null
            every { examType } returns "CSE"
            every { targetYear } returns 2025
        }
        
        // Mock the mapper to return our mocked UiUserProfile
        coEvery { userProfileMapper.mapToUiModel(any()) } returns sampleUiUserProfile

        coEvery { profileRepository.getUserProfile() } returns flowOf(sampleUserProfileEntity)
        // Mapper mocks
        coEvery { userProfileMapper.mapToDomain(sampleUserProfileEntity) } returns sampleDomainProfile
        coEvery { userProfileMapper.mapToUiModel(sampleDomainProfile) } returns sampleUiUserProfile
        
        // Act - ViewModel is already instantiated in setUp, which triggers init and loadUserProfile.
        // We need to ensure enough time for the Turbine to collect.
        mainCoroutineRule.advanceUntilIdle() // Process initial coroutines

        // Assert
        viewModel.uiState.test {
            assertThat(awaitItem()).isInstanceOf(ProfileUiState.Loading::class.java) // Initial state from constructor/init
            // The collect block in init {} of ProfileViewModel will process the profile.
            // If profileEntity is not null, it updates _userProfile and then _uiState.
            // It also calls checkOnboardingState.
            val successState = awaitItem()
            assertThat(successState).isAnyOf(ProfileUiState.Success, ProfileUiState.NeedsOnboarding)
            cancelAndConsumeRemainingEvents()
        }

        viewModel.userProfile.test {
            val emittedProfile = awaitItem()
            assertThat(emittedProfile).isNotNull()
            assertThat(emittedProfile?.id).isEqualTo(sampleUiUserProfile.id)
            assertThat(emittedProfile?.name).isEqualTo(sampleUiUserProfile.name)
            // The email in _userProfile.value is set by combining profile data and getAuthenticatedUserEmail().
            // Since getAuthenticatedUserEmail() uses static Firebase call, we rely on the email from profileRepository
            // and the authEmail parameter in the copy() to be the one from profileEntity/domainProfile for this test.
            assertThat(emittedProfile?.email).isEqualTo(sampleEmail)
            cancelAndConsumeRemainingEvents()
        }

        coVerify { profileRepository.getUserProfile() }
        coVerify { userProfileMapper.mapToDomain(sampleUserProfileEntity) }
        coVerify { userProfileMapper.mapToUiModel(sampleDomainProfile) }
    }
}
