package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.database.entity.study.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

/**
 * Centralized converter class for all Room type conversions.
 * Includes converters for:
 * - Basic types (Date, List<String>, Map<String, String>, Map<String, Float>)
 * - Study module types (SessionType, MindMapNode, etc.)
 * - Resource types (ResourceType, DownloadStatus)
 * - Syllabus types (TopicStatus)
 */
class DatabaseConverters {
    private val gson = Gson()

    // Basic Type Converters
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromStringList(value: List<String>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value == null) return emptyList()
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String> {
        if (value == null) return emptyMap()
        val mapType = object : TypeToken<Map<String, String>>() {}.type
        return gson.fromJson(value, mapType)
    }

    @TypeConverter
    fun fromFloatMap(value: Map<String, Float>?): String? =
        value?.let { gson.toJson(it) }

    @TypeConverter
    fun toFloatMap(value: String?): Map<String, Float> {
        if (value == null) return emptyMap()
        val mapType = object : TypeToken<Map<String, Float>>() {}.type
        return gson.fromJson(value, mapType)
    }

    // Study Module Converters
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

    // Resource Converters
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

    // Syllabus Module Converters
    @TypeConverter
    fun toTopicStatus(value: String?): TopicStatus? =
        value?.let { enumValueOf<TopicStatus>(it) }

    @TypeConverter
    fun fromTopicStatus(value: TopicStatus?): String? =
        value?.name

    // Flashcard Converters
    @TypeConverter
    fun toFlashcardDifficulty(value: String?): FlashcardDifficulty? =
        value?.let { enumValueOf<FlashcardDifficulty>(it) }

    @TypeConverter
    fun fromFlashcardDifficulty(value: FlashcardDifficulty?): String? =
        value?.name
}