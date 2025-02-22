package com.example.upscmate.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.upscmate.data.dao.ProfileDao
import com.example.upscmate.data.dao.StudyDao
import com.example.upscmate.data.dao.SyllabusDao
import com.example.upscmate.data.models.*
import com.example.upscmate.data.utils.Converters

@Database(
    entities = [
        UserProfile::class,
        StudySession::class,
        DailyJournal::class,
        SyllabusNode::class,
        Subject::class,
        Chapter::class,
        Topic::class,
        Subtopic::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun studyDao(): StudyDao
    abstract fun syllabusDao(): SyllabusDao

    companion object {
        const val DATABASE_NAME = "upsc_mate.db"
    }
}