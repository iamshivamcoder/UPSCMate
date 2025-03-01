package com.example.upscmate.data.model.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class FirestoreStudySession(
    @DocumentId
    val id: String = "",
    
    @PropertyName("user_id")
    val userId: String = "",
    
    @PropertyName("subject")
    val subject: String = "",
    
    @PropertyName("topic")
    val topic: String = "",
    
    @PropertyName("start_time")
    val startTime: Timestamp = Timestamp.now(),
    
    @PropertyName("duration_minutes")
    val durationMinutes: Int = 0,
    
    @PropertyName("is_completed")
    val isCompleted: Boolean = false,
    
    @PropertyName("notes")
    val notes: String = "",
    
    @PropertyName("target_achieved")
    val targetAchieved: Boolean = false,
    
    @PropertyName("study_type")
    val studyType: String = StudyType.GENERAL.name,
    
    @PropertyName("created_at")
    val createdAt: Timestamp = Timestamp.now(),
    
    @PropertyName("updated_at")
    val updatedAt: Timestamp = Timestamp.now()
) {
    enum class StudyType {
        GENERAL,        // Regular study
        REVISION,       // Revision session
        PRACTICE,       // Practice questions
        NOTES_MAKING,   // Creating/organizing notes
        MIND_MAP,       // Mind mapping session
        FLASHCARDS      // Flashcard review
    }
    
    companion object {
        const val COLLECTION_NAME = "study_sessions"
    }
}