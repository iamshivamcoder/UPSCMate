package com.example.upscmate.domain.mapper

import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.domain.model.profile.UserProfile 
import com.example.upscmate.ui.model.UiUserProfile
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class UserProfileMapper @Inject constructor() {

    fun mapToEntity(domainModel: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            userId = domainModel.userId,
            displayName = domainModel.displayName,
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt,
            lastLogin = domainModel.lastLogin ?: 0L, // Added default for nullable Long
            bio = domainModel.bio,
            phoneNumber = domainModel.phoneNumber
        )
    }
    
    fun mapToDomain(entityModel: UserProfileEntity): UserProfile {
        return UserProfile(
            userId = entityModel.userId,
            displayName = entityModel.displayName,
            email = entityModel.email,
            photoUrl = entityModel.photoUrl,
            createdAt = entityModel.createdAt,
            lastLogin = entityModel.lastLogin,
            bio = entityModel.bio,
            phoneNumber = entityModel.phoneNumber,
            // Fields not in UserProfileEntity will need defaults or be populated from elsewhere
            examType = null, 
            targetYear = null, 
            attemptNumber = null,
            optionalSubject = null,
            preparationStage = "beginner", // Default from UserProfile
            dailyGoalMinutes = 0, 
            weeklyGoalHours = 0,
            streakDays = 0, 
            totalStudyHours = 0,
            questionsAttempted = 0,
            testsCompleted = 0,
            notificationsEnabled = true,
            dailyReminderTime = null,
            weeklyReportEnabled = false,
            darkModeEnabled = false,
            appTheme = "system"
        )
    }
    
    fun mapFromFirebaseUser(firebaseUser: FirebaseUser, name: String? = null): UserProfile {
        return UserProfile(
            userId = firebaseUser.uid,
            displayName = name ?: firebaseUser.displayName ?: "User",
            email = firebaseUser.email ?: "",
            photoUrl = firebaseUser.photoUrl?.toString(),
            createdAt = System.currentTimeMillis(), 
            lastLogin = System.currentTimeMillis(),
            bio = null,
            phoneNumber = firebaseUser.phoneNumber, 
            examType = null,
            targetYear = null,
            attemptNumber = null,
            optionalSubject = null,
            preparationStage = "Beginner",
            dailyGoalMinutes = 120,
            weeklyGoalHours = 14,
            streakDays = 0,
            totalStudyHours = 0,
            questionsAttempted = 0,
            testsCompleted = 0,
            notificationsEnabled = true,
            dailyReminderTime = null,
            weeklyReportEnabled = false,
            darkModeEnabled = false,
            appTheme = "system"
        )
    }
    
    fun mapToUiModel(domainModel: UserProfile): UiUserProfile {
        return UiUserProfile(
            userId = domainModel.userId,
            displayName = domainModel.displayName,
            email = domainModel.email, 
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt,
            lastLogin = domainModel.lastLogin ?: 0L, // Handle nullable to non-nullable
            bio = domainModel.bio,
            phoneNumber = domainModel.phoneNumber,
            examType = domainModel.examType,
            targetYear = domainModel.targetYear,
            attemptNumber = domainModel.attemptNumber,
            optionalSubject = domainModel.optionalSubject,
            preparationStage = domainModel.preparationStage, // String to String? is fine
            dailyGoalMinutes = domainModel.dailyGoalMinutes,
            weeklyGoalHours = domainModel.weeklyGoalHours,
            streakDays = domainModel.streakDays,
            totalStudyHours = domainModel.totalStudyHours.toDouble(), // Int to Double
            questionsAttempted = domainModel.questionsAttempted,
            testsCompleted = domainModel.testsCompleted
        )
    }
    
    fun mapFromUiModel(uiModel: UiUserProfile): UserProfile {
        return UserProfile(
            userId = uiModel.userId, 
            displayName = uiModel.displayName,
            email = uiModel.email,
            photoUrl = uiModel.photoUrl,
            createdAt = uiModel.createdAt,
            lastLogin = uiModel.lastLogin, // Long to Long? is fine
            bio = uiModel.bio,
            phoneNumber = uiModel.phoneNumber,
            examType = uiModel.examType,
            targetYear = uiModel.targetYear,
            attemptNumber = uiModel.attemptNumber,
            optionalSubject = uiModel.optionalSubject,
            preparationStage = uiModel.preparationStage ?: "beginner", // Handle String? to String
            dailyGoalMinutes = uiModel.dailyGoalMinutes,
            weeklyGoalHours = uiModel.weeklyGoalHours,
            streakDays = uiModel.streakDays,
            totalStudyHours = uiModel.totalStudyHours.toInt(), // Double to Int
            questionsAttempted = uiModel.questionsAttempted,
            testsCompleted = uiModel.testsCompleted,
            notificationsEnabled = true, 
            dailyReminderTime = null, 
            weeklyReportEnabled = false, 
            darkModeEnabled = false, 
            appTheme = "system"
        )
    }
}