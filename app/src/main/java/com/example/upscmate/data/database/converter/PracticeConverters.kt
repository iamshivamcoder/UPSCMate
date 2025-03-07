package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Date

/**
 * Type converters for practice-related types
 */
class PracticeConverters {
    private val gson = Gson()

    // String List Converters for ActiveRecallEntity and ReviewSessionEntity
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