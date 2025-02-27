package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef

data class StudySessionWithTopics(
    @Embedded 
    val session: StudySessionEntity,
    
    @Relation(
        parentColumn = "sessionId",
        entityColumn = "topicId",
        associateBy = Junction(
            value = StudySessionTopicCrossRef::class,
            parentColumn = "sessionId",
            entityColumn = "topicId"
        )
    )
    val topics: List<TopicEntity>
)