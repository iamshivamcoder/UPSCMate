package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.model.syllabus.SubjectType

class SyllabusConverters {
    @TypeConverter
    fun fromSubjectType(value: SubjectType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toSubjectType(value: String?): SubjectType? {
        return value?.let { SubjectType.valueOf(it) }
    }

    @TypeConverter
    fun fromPreparationType(value: PreparationType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toPreparationType(value: String?): PreparationType? {
        return value?.let { PreparationType.valueOf(it) }
    }
}