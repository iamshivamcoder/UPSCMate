package com.example.upscmate.data.database

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.entity.study.SessionType

class Converters {
    @TypeConverter
    fun toSessionType(value: String?): SessionType? =
        value?.let { enumValueOf<SessionType>(it) }

    @TypeConverter
    fun fromSessionType(value: SessionType?): String? =
        value?.name

    @TypeConverter
    fun toTopicStatus(value: String?): TopicStatus? =
        value?.let { enumValueOf<TopicStatus>(it) }

    @TypeConverter
    fun fromTopicStatus(value: TopicStatus?): String? =
        value?.name
}