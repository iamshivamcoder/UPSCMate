package com.example.upscmate.domain.mapper

import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.domain.model.profile.UserProfile
import com.example.upscmate.ui.model.UiUserProfile
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

/**
 * Mapper class to convert between domain, entity, and Firebase models for user profiles.
 */
class UserProfileMapper @Inject constructor() {

    /**
     * Maps a domain model to a database entity model
     */
    fun mapToEntity(domainModel: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            userId = domainModel.userId,
            name = domainModel.name,
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            joinDate = domainModel.joinDate,
            lastActive = domainModel.lastActive,
            examType = domainModel.examType,
            targetYear = domainModel.targetYear,
            attemptNumber = domainModel.attemptNumber,
            optionalSubject = domainModel.optionalSubject,
            preparationStage = domainModel.preparationStage,
            dailyGoalMinutes = domainModel.dailyGoalMinutes,
            weeklyGoalHours = domainModel.weeklyGoalHours,
            streakDays = domainModel.streakDays,
            totalStudyHours = domainModel.totalStudyHours,
            questionsAttempted = domainModel.questionsAttempted,
            testsCompleted = domainModel.testsCompleted,
            notificationsEnabled = domainModel.notificationsEnabled,
            dailyReminderTime = domainModel.dailyReminderTime,
            weeklyReportEnabled = domainModel.weeklyReportEnabled,
            darkModeEnabled = domainModel.darkModeEnabled,
            appTheme = domainModel.appTheme
        )
    }
    
    /**
     * Maps a database entity model to a domain model
     */
    fun mapToDomain(entityModel: UserProfileEntity): UserProfile {
        return UserProfile(
            userId = entityModel.userId,
            name = entityModel.name,
            email = entityModel.email,
            photoUrl = entityModel.photoUrl,
            joinDate = entityModel.joinDate,
            lastActive = entityModel.lastActive,
            examType = entityModel.examType,
            targetYear = entityModel.targetYear,
            attemptNumber = entityModel.attemptNumber,
            optionalSubject = entityModel.optionalSubject,
            preparationStage = entityModel.preparationStage,
            dailyGoalMinutes = entityModel.dailyGoalMinutes,
            weeklyGoalHours = entityModel.weeklyGoalHours,
            streakDays = entityModel.streakDays,
            totalStudyHours = entityModel.totalStudyHours,
            questionsAttempted = entityModel.questionsAttempted,
            testsCompleted = entityModel.testsCompleted,
            notificationsEnabled = entityModel.notificationsEnabled,
            dailyReminderTime = entityModel.dailyReminderTime,
            weeklyReportEnabled = entityModel.weeklyReportEnabled,
            darkModeEnabled = entityModel.darkModeEnabled,
            appTheme = entityModel.appTheme
        )
    }
    
    /**
     * Maps a FirebaseUser to a domain UserProfile model
     * Used when authenticating with Firebase
     */
    fun mapFromFirebaseUser(firebaseUser: FirebaseUser, name: String? = null): UserProfile {
        return UserProfile(
            userId = firebaseUser.uid,
            name = name ?: firebaseUser.displayName ?: "User",
            email = firebaseUser.email ?: "",
            photoUrl = firebaseUser.photoUrl?.toString(),
            joinDate = System.currentTimeMillis(),
            lastActive = System.currentTimeMillis(),
            // Default values for new users
            preparationStage = "Beginner",
            dailyGoalMinutes = 120,
            weeklyGoalHours = 14
        )
    }
    
    /**
     * Maps domain model to UI model
     */
    fun mapToUiModel(domainModel: UserProfile): UiUserProfile {
        return UiUserProfile(
            id = 1, // UI model requires an ID, but we use userId string in domain
            name = domainModel.name,
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            joinDate = domainModel.joinDate,
            lastActive = domainModel.lastActive,
            examType = domainModel.examType,
            targetYear = domainModel.targetYear,
            attemptNumber = domainModel.attemptNumber,
            optionalSubject = domainModel.optionalSubject,
            preparationStage = domainModel.preparationStage,
            dailyGoalMinutes = domainModel.dailyGoalMinutes,
            weeklyGoalHours = domainModel.weeklyGoalHours,
            streakDays = domainModel.streakDays,
            totalStudyHours = domainModel.totalStudyHours,
            questionsAttempted = domainModel.questionsAttempted,
            testsCompleted = domainModel.testsCompleted
        )
    }
    
    /**
     * Maps UI model back to domain model
     */
    fun mapFromUiModel(uiModel: UiUserProfile): UserProfile {
        return UserProfile(
            userId = "user_${uiModel.id}", // Since UI model doesn't have userId, use a convention
            name = uiModel.name,
            email = uiModel.email,
            photoUrl = uiModel.photoUrl,
            joinDate = uiModel.joinDate,
            lastActive = uiModel.lastActive,
            examType = uiModel.examType,
            targetYear = uiModel.targetYear,
            dailyGoalMinutes = uiModel.dailyGoalMinutes,
            weeklyGoalHours = uiModel.weeklyGoalHours,
            streakDays = uiModel.streakDays,
            attemptNumber = uiModel.attemptNumber,
            optionalSubject = uiModel.optionalSubject,
            preparationStage = uiModel.preparationStage ?: "Intermediate",
            totalStudyHours = uiModel.totalStudyHours ?: 0,
            questionsAttempted = uiModel.questionsAttempted ?: 0,
            testsCompleted = uiModel.testsCompleted ?: 0,
            notificationsEnabled = true,
            dailyReminderTime = null,
            weeklyReportEnabled = true,
            darkModeEnabled = false,
            appTheme = "default"
        )
    }
}