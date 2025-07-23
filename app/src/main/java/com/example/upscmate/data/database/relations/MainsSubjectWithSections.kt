package com.example.upscmate.data.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.MainsSectionEntity

/**
 * Represents a UPSC Mains subject with its associated sections
 */
data class MainsSubjectWithSections(
    @Embedded val mainsSubject: MainsSubjectEntity,
    @Relation(
        parentColumn = "mainsSubjectId",
        entityColumn = "mainsSubjectId"
    )
    val sections: List<MainsSectionEntity>
)