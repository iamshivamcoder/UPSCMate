package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity

/**
 * Relationship class representing an Optional Subject with its associated Topics
 */
data class OptionalSubjectWithTopics(
    @Embedded val optionalSubject: OptionalSubjectEntity,
    @Relation(
        parentColumn = "optionalSubjectId",
        entityColumn = "subjectId"
    )
    val topics: List<TopicEntity> = emptyList()
)