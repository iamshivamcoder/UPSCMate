package com.example.upscmate.domain.mapper

import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.domain.model.profile.UserProfile // Assuming UserProfile might still have more fields
import com.example.upscmate.ui.model.UiUserProfile
import com.google.firebase.auth.FirebaseUser
import javax.inject.Inject

class UserProfileMapper @Inject constructor() {

    fun mapToEntity(domainModel: UserProfile): UserProfileEntity {
        return UserProfileEntity(
            userId = domainModel.userId,
            displayName = domainModel.displayName, // Corrected from name
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt, // Corrected from joinDate
            lastLogin = domainModel.lastLogin, // Corrected from lastActive
            bio = domainModel.bio,
            phoneNumber = domainModel.phoneNumber
            // Fields like examType, targetYear, streakDays, etc., are no longer in UserProfileEntity
        )
    }
    
    fun mapToDomain(entityModel: UserProfileEntity): UserProfile {
        return UserProfile(
            userId = entityModel.userId,
            displayName = entityModel.displayName, // Corrected from name
            email = entityModel.email,
            photoUrl = entityModel.photoUrl,
            createdAt = entityModel.createdAt, // Corrected from joinDate
            lastLogin = entityModel.lastLogin, // Corrected from lastActive
            bio = entityModel.bio,
            phoneNumber = entityModel.phoneNumber,
            // Fields not in UserProfileEntity will need defaults or be populated from elsewhere
            examType = null, // Example default
            targetYear = null, // Example default
            attemptNumber = null, // Example default
            optionalSubject = null, // Example default
            preparationStage = "", // Example default
            dailyGoalMinutes = 0, // Example default
            weeklyGoalHours = 0, // Example default
            streakDays = 0, // Example default
            totalStudyHours = 0, // Example default
            questionsAttempted = 0, // Example default
            testsCompleted = 0, // Example default
            notificationsEnabled = true, // Example default
            dailyReminderTime = null, // Example default
            weeklyReportEnabled = false, // Example default
            darkModeEnabled = false, // Example default
            appTheme = "system" // Example default
        )
    }
    
    fun mapFromFirebaseUser(firebaseUser: FirebaseUser, name: String? = null): UserProfile {
        // This mapping should align with the UserProfile domain model's fields
        return UserProfile(
            userId = firebaseUser.uid,
            displayName = name ?: firebaseUser.displayName ?: "User",
            email = firebaseUser.email ?: "",
            photoUrl = firebaseUser.photoUrl?.toString(),
            createdAt = System.currentTimeMillis(), 
            lastLogin = System.currentTimeMillis(),
            bio = null,
            phoneNumber = firebaseUser.phoneNumber, // FirebaseUser has phoneNumber
            // Initialize other fields with defaults or fetch them if necessary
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
    
    // Assuming UiUserProfile and UserProfile domain model might have diverged.
    // These mappings need to be reviewed based on the actual fields of UiUserProfile and UserProfile.
    fun mapToUiModel(domainModel: UserProfile): UiUserProfile {
        return UiUserProfile(
            // id = domainModel.userId, // This needs clarification, UiUserProfile had 'id: Int'
            userId = domainModel.userId, // Assuming UiUserProfile is updated to use userId String
            displayName = domainModel.displayName,
            email = domainModel.email,
            photoUrl = domainModel.photoUrl,
            createdAt = domainModel.createdAt,
            lastLogin = domainModel.lastLogin,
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
            totalStudyHours = domainModel.totalStudyHours,
            questionsAttempted = domainModel.questionsAttempted,
            testsCompleted = domainModel.testsCompleted
        )
    }
    
    fun mapFromUiModel(uiModel: UiUserProfile): UserProfile {
        return UserProfile(
            userId = uiModel.userId, // Assuming UiUserProfile now has userId String
            displayName = uiModel.displayName,
            email = uiModel.email,
            photoUrl = uiModel.photoUrl,
            createdAt = uiModel.createdAt,
            lastLogin = uiModel.lastLogin,
            bio = uiModel.bio,
            phoneNumber = uiModel.phoneNumber,
            examType = uiModel.examType,
            targetYear = uiModel.targetYear,
            attemptNumber = uiModel.attemptNumber,
            optionalSubject = uiModel.optionalSubject,
            preparationStage = uiModel.preparationStage ?: "Intermediate",
            dailyGoalMinutes = uiModel.dailyGoalMinutes,
            weeklyGoalHours = uiModel.weeklyGoalHours,
            streakDays = uiModel.streakDays,
            totalStudyHours = uiModel.totalStudyHours,
            questionsAttempted = uiModel.questionsAttempted,
            testsCompleted = uiModel.testsCompleted,
            // Ensure all UserProfile fields are covered, using defaults if not in UiModel
            notificationsEnabled = true, // Example default
            dailyReminderTime = null, // Example default
            weeklyReportEnabled = true, // Example default
            darkModeEnabled = false, // Example default
            appTheme = "system" // Example default
        )
    }
}