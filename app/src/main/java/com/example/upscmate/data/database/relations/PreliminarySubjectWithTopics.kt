package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

/**
 * Relationship class representing a Preliminary Subject with all its Topics
 */
data class PreliminarySubjectWithTopics(
    @Embedded
    val preliminarySubject: PreliminarySubjectEntity,
    
    @Relation(
        parentColumn = "preliminarySubjectId",
        entityColumn = "subject_id"
    )
    val topics: List<TopicEntity>
)