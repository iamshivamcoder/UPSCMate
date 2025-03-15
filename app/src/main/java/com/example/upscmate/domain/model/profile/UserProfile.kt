package com.example.upscmate.domain.model.profile

/**
 * Domain model representing a user profile in the application.
 * Contains essential user information required across the app.
 */
data class UserProfile(
    val userId: String,  // Firebase UID or custom ID
    val name: String,
    val email: String,
    val photoUrl: String? = null,
    val joinDate: Long = System.currentTimeMillis(),
    val lastActive: Long = System.currentTimeMillis()
)