// ... existing code ...
package com.example.upscmate.ui.viewmodel.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.ui.model.UiUserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
   private val profileRepository: ProfileRepository,
   private val studyRepository: StudyRepository,
   private val practiceRepository: PracticeRepository
) : ViewModel() {
   
   private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
   val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
   
   private val _userProfile = MutableStateFlow<UiUserProfile?>(null)
   val userProfile: StateFlow<UiUserProfile?> = _userProfile.asStateFlow()
   
   private val _studyStats = MutableStateFlow<StudyStats>(StudyStats())
   val studyStats: StateFlow<StudyStats> = _studyStats.asStateFlow()
   
   // Current user ID - in a real app would come from auth system
   private val currentUserId = "user_1"
   
   init {
       loadUserProfile()
       loadStudyStats()
   }
   
   private fun loadUserProfile() {
       viewModelScope.launch {
           _uiState.value = ProfileUiState.Loading
           
           profileRepository.getUserProfile()
               .flowOn(Dispatchers.IO)
               .catch { e ->
                   _uiState.value = ProfileUiState.Error("Failed to load profile: ${e.localizedMessage}")
               }
               .distinctUntilChanged()
               .map { profileEntity ->
                   if (profileEntity == null) {
                       // Create a default profile if none exists
                       val defaultProfile = UserProfileEntity(
                           userId = currentUserId,
                           name = "User",
                           email = "user@example.com",
                           photoUrl = null
                       )
                       profileRepository.createOrUpdateProfile(defaultProfile)
                       mapToUiModel(defaultProfile)
                   } else {
                       mapToUiModel(profileEntity)
                   }
               }
               .collect { uiProfile ->
                   _userProfile.value = uiProfile
                   _uiState.value = ProfileUiState.Success
               }
       }
   }
   
   private fun loadStudyStats() {
       viewModelScope.launch {
           try {
               // Calculate statistics from different repositories
               val totalStudyHours = calculateTotalStudyHours()
               val totalQuestions = calculateTotalQuestions()
               val totalTests = calculateTotalTests()
               val streakDays = calculateStreak()
               
               _studyStats.value = StudyStats(
                   studyHours = totalStudyHours,
                   questionsAnswered = totalQuestions,
                   testsCompleted = totalTests,
                   streakDays = streakDays
               )
               
           } catch (e: Exception) {
               // Log error but don't change UI state as profile could still be displayed
               android.util.Log.e("ProfileViewModel", "Error loading stats", e)
           }
       }
   }
   
   fun updateProfile(name: String, email: String, photoUrl: String?) {
       viewModelScope.launch {
           try {
               _uiState.value = ProfileUiState.Loading
               val currentProfile = _userProfile.value ?: return@launch
               
               val updatedEntity = UserProfileEntity(
                   userId = currentUserId,
                   name = name,
                   email = email,
                   photoUrl = photoUrl,
                   joinDate = currentProfile.joinDate,
                   lastActive = System.currentTimeMillis()
               )
               
               profileRepository.updateProfile(updatedEntity)
               _userProfile.value = mapToUiModel(updatedEntity)
               _uiState.value = ProfileUiState.Success
               
           } catch (e: Exception) {
               _uiState.value = ProfileUiState.Error("Failed to update profile: ${e.localizedMessage}")
           }
       }
   }
   
   fun updateUserPreference(category: String, key: String, value: String) {
       viewModelScope.launch {
           try {
               profileRepository.setPreference(currentUserId, category, key, value)
           } catch (e: Exception) {
               android.util.Log.e("ProfileViewModel", "Error updating preference", e)
           }
       }
   }
   
   private suspend fun calculateTotalStudyHours(): Int {
       // In a real implementation, would calculate from actual study sessions
       return 120 // Placeholder value
   }
   
   private suspend fun calculateTotalQuestions(): Int {
       // In a real implementation, would calculate from practice repository
       return 450 // Placeholder value
   }
   
   private suspend fun calculateTotalTests(): Int {
       // In a real implementation, would calculate from test repository
       return 24 // Placeholder value
   }
   
   private suspend fun calculateStreak(): Int {
       // In a real implementation, would calculate actual streak from study data
       return 10 // Placeholder value
   }
   
   private fun mapToUiModel(entity: UserProfileEntity): UiUserProfile {
       return UiUserProfile(
           id = 1,
           name = entity.name,
           email = entity.email,
           photoUrl = entity.photoUrl,
           joinDate = entity.joinDate,
           lastActive = entity.lastActive,
           streakDays = 10 // Using placeholder value instead of calling suspend function
       )
   }
}

sealed class ProfileUiState {
   object Loading : ProfileUiState()
   object Success : ProfileUiState()
   data class Error(val message: String) : ProfileUiState()
}

data class StudyStats(
   val studyHours: Int = 0,
   val questionsAnswered: Int = 0,
   val testsCompleted: Int = 0,
   val streakDays: Int = 0
)