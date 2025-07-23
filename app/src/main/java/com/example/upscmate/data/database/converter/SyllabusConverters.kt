package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType

/**
 * Type converters for syllabus-related enums and types
 */
class SyllabusConverters {
    @TypeConverter
    fun fromSubjectType(value: SubjectType?): String? = value?.name

    @TypeConverter
    fun toSubjectType(value: String?): SubjectType? = 
        value?.let { enumValueOf<SubjectType>(it) }

    @TypeConverter
    fun toTopicStatus(value: String?): TopicStatus? =
        value?.let { enumValueOf<TopicStatus>(it) }

    @TypeConverter
    fun fromTopicStatus(value: TopicStatus?): String? =
        value?.name

    @TypeConverter
    fun toPreparationType(value: String?): PreparationType? =
        value?.let { enumValueOf<PreparationType>(it) }

    @TypeConverter
    fun fromPreparationType(value: PreparationType?): String? =
        value?.name
}