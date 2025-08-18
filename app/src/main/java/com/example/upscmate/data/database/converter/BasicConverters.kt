package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.study.DownloadStatus
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.database.entity.study.MindMapLayoutType
import com.example.upscmate.data.database.entity.study.MindMapNode
import com.example.upscmate.data.database.entity.study.ResourceType
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

/**
 * Type converters for basic types like Date, Long, etc.
 */
class BasicConverters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time
}

/**
 * Type converters for study-related types
 */
class StudyConverters {
    private val gson = Gson()

    @TypeConverter
    fun toSessionType(value: String?): SessionType? =
        value?.let { enumValueOf<SessionType>(it) }

    @TypeConverter
    fun fromSessionType(value: SessionType?): String? =
        value?.name

    @TypeConverter
    fun fromMindMapNode(value: List<MindMapNode>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toMindMapNode(value: String?): List<MindMapNode> {
        if (value == null) return emptyList()
        val listType = object : TypeToken<List<MindMapNode>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromMindMapLayoutType(value: MindMapLayoutType?): String? =
        value?.name

    @TypeConverter
    fun toMindMapLayoutType(value: String?): MindMapLayoutType? =
        value?.let { enumValueOf<MindMapLayoutType>(it) }

    @TypeConverter
    fun fromResourceType(value: ResourceType?): String? =
        value?.name

    @TypeConverter
    fun toResourceType(value: String?): ResourceType? =
        value?.let { enumValueOf<ResourceType>(it) }

    @TypeConverter
    fun fromDownloadStatus(value: DownloadStatus?): String? =
        value?.name

    @TypeConverter
    fun toDownloadStatus(value: String?): DownloadStatus? =
        value?.let { enumValueOf<DownloadStatus>(it) }

    @TypeConverter
    fun toFlashcardDifficulty(value: String?): FlashcardDifficulty? =
        value?.let { enumValueOf<FlashcardDifficulty>(it) }

    @TypeConverter
    fun fromFlashcardDifficulty(value: FlashcardDifficulty?): String? =
        value?.name
}

/**
 * Type converters for practice-related types
 */
class PracticeConverters {
    private val gson = Gson()

    // String List Converters for practice-related entities
    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value == null) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
    
    // Map<String, Float> Converters for MockTestEntity
    @TypeConverter
    fun fromStringFloatMap(value: Map<String, Float>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringFloatMap(value: String?): Map<String, Float> {
        if (value == null) return emptyMap()
        val mapType = object : TypeToken<Map<String, Float>>() {}.type
        return gson.fromJson(value, mapType)
    }
    
    // Removed Date Converters to avoid conflict with BasicConverters
}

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
