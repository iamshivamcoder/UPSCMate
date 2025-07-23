package com.example.upscmate.data.model.firestore

import com.google.firebase.firestore.PropertyName
import java.util.Date

/**
 * A lighter version of FirestoreUser containing only essential fields for basic profile display.
 * Used to reduce data transfer for initial profile screen load.
 */
data class FirestoreBasicUser(
    val uid: String = "",
    @PropertyName("display_name")
    val displayName: String = "",
    @PropertyName("profile_image_url")
    val profileImageUrl: String = "",
    val email: String = "",
    @PropertyName("last_active")
    val lastActive: Date = Date(),
    @PropertyName("created_at")
    val createdAt: Date = Date()
)
