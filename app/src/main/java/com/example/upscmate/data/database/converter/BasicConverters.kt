package com.example.upscmate.data.database.converter

import androidx.room.TypeConverter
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