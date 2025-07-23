package com.example.upscmate.data.model.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class FirestoreUser(
    @DocumentId
    val uid: String = "",
    
    @PropertyName("display_name")
    val displayName: String = "",
    
    @PropertyName("email")
    val email: String = "",
    
    @PropertyName("created_at")
    val createdAt: Timestamp = Timestamp.now(),
    
    @PropertyName("last_active")
    val lastActive: Timestamp = Timestamp.now(),
    
    @PropertyName("profile_image_url")
    val profileImageUrl: String = "",
    
    @PropertyName("study_streak")
    val studyStreak: Int = 0,
    
    @PropertyName("total_study_time")
    val totalStudyTime: Long = 0,
    
    @PropertyName("preferred_subjects")
    val preferredSubjects: List<String> = emptyList(),

    @PropertyName("preferences_map")
    val preferencesMap: Map<String, String> = emptyMap(),

    // UPSC-specific fields
    @PropertyName("exam_type")
    val examType: String? = null,
    @PropertyName("target_year")
    val targetYear: Int? = null,
    @PropertyName("attempt_number")
    val attemptNumber: Int? = null,
    @PropertyName("optional_subject")
    val optionalSubject: String? = null,
    @PropertyName("preparation_stage")
    val preparationStage: String? = null,
    @PropertyName("daily_goal_minutes")
    val dailyGoalMinutes: Int = 0,
    @PropertyName("weekly_goal_hours")
    val weeklyGoalHours: Int = 0,
    @PropertyName("questions_attempted")
    val questionsAttempted: Int = 0,
    @PropertyName("tests_completed")
    val testsCompleted: Int = 0
)