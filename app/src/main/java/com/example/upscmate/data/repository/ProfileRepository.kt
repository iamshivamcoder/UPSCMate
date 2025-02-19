package com.example.upscmate.data.repository

import com.example.upscmate.data.dao.ProfileDao
import com.example.upscmate.data.models.UserProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val profileDao: ProfileDao
) {
    fun getUserProfile(): Flow<UserProfile> = profileDao.getUserProfile()
    
    suspend fun updateUserProfile(profile: UserProfile) {
        profileDao.insertUserProfile(profile)
    }
}