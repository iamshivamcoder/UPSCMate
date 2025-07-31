package com.example.upscmate.data.repository.profile

import com.example.upscmate.domain.model.profile.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    fun getUserProfile(): Flow<UserProfile?> // Gets current user's profile as Flow

    suspend fun getCurrentProfileDirectly(): UserProfile? // Gets current user's profile directly

    // New method for getting specific user's profile as Flow
    fun getUserProfileById(userId: String): Flow<UserProfile?>

    // New method for getting specific user's profile directly
    suspend fun getUserProfileByIdDirectly(userId: String): UserProfile?

    suspend fun saveUserProfile(userProfile: UserProfile) // Saves/updates a profile

    suspend fun syncProfileFromFirestore(userId: String): UserProfile?
}
