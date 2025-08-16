package com.example.upscmate.domain.mapper

import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.model.UiUserProfile // Ensure this is the correct import
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class UserProfileMapper @Inject constructor() {

    fun mapToEntity(domainModel: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            userId = domainModel.userId,
            displayName = domainModel.displayName, // Domain UserProfile.displayName should be String
            email = domainModel.email,         // Domain UserProfile.email should be String
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt,
            lastLogin = domainModel.lastLogin ?: 0L, 
            bio = domainModel.bio,
            phoneNumber = domainModel.phoneNumber
            // Ensure UserProfileEntity matches all fields persisted from UserProfile domain model
        )
    }
    
    fun mapToDomain(entityModel: UserProfileEntity): UserProfile {
        return UserProfile(
            userId = entityModel.userId,
            displayName = entityModel.displayName ?: "", // Handle possible null from older entities
            email = entityModel.email ?: "",       // Handle possible null from older entities
            photoUrl = entityModel.photoUrl,
            createdAt = entityModel.createdAt,
            lastLogin = entityModel.lastLogin,
            bio = entityModel.bio,
            phoneNumber = entityModel.phoneNumber,
            examType = null, 
            targetYear = null, 
            attemptNumber = null,
            optionalSubject = null,
            preparationStage = "beginner", 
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
            displayName = domainModel.displayName, // Domain.displayName (String) to Ui.displayName (String?)
            email = domainModel.email,         // Domain.email (String) to Ui.email (String?)
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt,
            lastLogin = domainModel.lastLogin ?: 0L, 
            bio = domainModel.bio,
            phoneNumber = domainModel.phoneNumber,
            examType = domainModel.examType,
            targetYear = domainModel.targetYear,
            attemptNumber = domainModel.attemptNumber,
            optionalSubject = domainModel.optionalSubject,
            preparationStage = domainModel.preparationStage, 
            dailyGoalMinutes = domainModel.dailyGoalMinutes,
            weeklyGoalHours = domainModel.weeklyGoalHours,
            streakDays = domainModel.streakDays,
            totalStudyHours = domainModel.totalStudyHours.toDouble(), // Domain Int to UI Double
            questionsAttempted = domainModel.questionsAttempted,
            testsCompleted = domainModel.testsCompleted
        )
    }
    
    fun mapFromUiModel(uiModel: UiUserProfile): UserProfile {
        return UserProfile(
            userId = uiModel.userId, 
            displayName = uiModel.displayName ?: "", // UI String? to Domain String
            email = uiModel.email ?: "",       // UI String? to Domain String
            photoUrl = uiModel.photoUrl,
            createdAt = uiModel.createdAt,
            lastLogin = uiModel.lastLogin, 
            bio = uiModel.bio,
            phoneNumber = uiModel.phoneNumber,
            examType = uiModel.examType,
            targetYear = uiModel.targetYear,
            attemptNumber = uiModel.attemptNumber,
            optionalSubject = uiModel.optionalSubject,
            preparationStage = uiModel.preparationStage ?: "beginner", 
            dailyGoalMinutes = uiModel.dailyGoalMinutes,
            weeklyGoalHours = uiModel.weeklyGoalHours,
            streakDays = uiModel.streakDays,
            totalStudyHours = uiModel.totalStudyHours.toInt(), // UI Double to Domain Int
            questionsAttempted = uiModel.questionsAttempted,
            testsCompleted = uiModel.testsCompleted,
            // Fields below are part of UserProfile domain but not UiUserProfile, set defaults
            notificationsEnabled = true, 
            dailyReminderTime = null, 
            weeklyReportEnabled = false, 
            darkModeEnabled = false, 
            appTheme = "system" 
        )
    }
}
