package com.example.upscmate.data.model.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class FirestoreTopicRevision(
    @DocumentId
    val id: String = "",
    @PropertyName("user_id")
    val userId: String = "",
    @PropertyName("topic_id")
    val topicId: Long = 0L,
    @PropertyName("last_revised_date")
    val lastRevisedDate: Timestamp = Timestamp.now(),
    @PropertyName("next_revision_date")
    val nextRevisionDate: Timestamp = Timestamp.now(),
    @PropertyName("repetition_count")
    val repetitionCount: Int = 0,
    @PropertyName("ease_factor")
    val easeFactor: Float = 2.5f, // Default ease factor for SM-2
    @PropertyName("confidence")
    val confidence: Float = 0.0f // User's confidence in their recall
)