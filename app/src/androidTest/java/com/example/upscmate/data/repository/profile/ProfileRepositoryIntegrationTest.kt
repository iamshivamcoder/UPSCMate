package com.example.upscmate.data.repository.profile

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.model.profile.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import com.google.common.truth.Truth.assertThat

@RunWith(AndroidJUnit4::class)
class ProfileRepositoryIntegrationTest {

    private lateinit var database: AppDatabase
    private lateinit var userProfileDao: UserProfileDao
    private lateinit var profileRepository: ProfileRepository
    private lateinit var userProfileMapper: UserProfileMapper

    // Mocks for Firebase dependencies since we only want to test local Room integrations in this specific test
    private val firebaseAuth: FirebaseAuth = Mockito.mock(FirebaseAuth::class.java)
    private val firestore: FirebaseFirestore = Mockito.mock(FirebaseFirestore::class.java)

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        userProfileDao = database.userProfileDao()
        userProfileMapper = UserProfileMapper()

        // Use the FirebaseProfileRepository implementation to test data flow between Repo -> Room
        profileRepository = FirebaseProfileRepository(
            userProfileDao = userProfileDao,
            userProfileMapper = userProfileMapper,
            firebaseAuth = firebaseAuth,
            firestore = firestore
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun saveUserProfile_and_retrieveIt_locally() = runBlocking {
        // Arrange
        val testUserId = "integrationTestUser123"
        val domainProfile = UserProfile(
            userId = testUserId,
            displayName = "Integration Tester",
            email = "tester@upscmate.app",
            examType = "UPSC CSE",
            targetYear = 2025
        )

        // Act
        profileRepository.saveUserProfile(domainProfile)

        // Assert - Fetch directly
        val retrievedDirectly = profileRepository.getUserProfileByIdDirectly(testUserId)
        assertThat(retrievedDirectly).isNotNull()
        assertThat(retrievedDirectly?.displayName).isEqualTo("Integration Tester")
        assertThat(retrievedDirectly?.email).isEqualTo("tester@upscmate.app")
        assertThat(retrievedDirectly?.targetYear).isEqualTo(2025)

        // Assert - Fetch as Flow
        val retrievedFlow = profileRepository.getUserProfileById(testUserId).first()
        assertThat(retrievedFlow).isNotNull()
        assertThat(retrievedFlow?.userId).isEqualTo(testUserId)
        assertThat(retrievedFlow?.displayName).isEqualTo("Integration Tester")
    }

    @Test
    fun updateExistingUserProfile_updatesLocally() = runBlocking {
        // Arrange
        val testUserId = "updateUser456"
        val initialProfile = UserProfile(
            userId = testUserId,
            displayName = "Original Name",
            email = "original@upscmate.app"
        )
        profileRepository.saveUserProfile(initialProfile)

        // Act - Update it
        val updatedProfile = initialProfile.copy(
            displayName = "Updated Name",
            preparationStage = "Advanced"
        )
        profileRepository.saveUserProfile(updatedProfile)

        // Assert
        val retrieved = profileRepository.getUserProfileByIdDirectly(testUserId)
        assertThat(retrieved).isNotNull()
        assertThat(retrieved?.displayName).isEqualTo("Updated Name")
        assertThat(retrieved?.email).isEqualTo("original@upscmate.app") // Should be unchanged
        assertThat(retrieved?.preparationStage).isEqualTo("Advanced")
    }
}
