package com.example.upscmate.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.upscmate.data.dao.ProfileDao
import com.example.upscmate.data.dao.StudyDao
import com.example.upscmate.data.dao.SyllabusDao
import com.example.upscmate.data.models.Chapter
import com.example.upscmate.data.models.DailyJournal
import com.example.upscmate.data.models.StudySession
import com.example.upscmate.data.models.Subject
import com.example.upscmate.data.models.Subtopic
import com.example.upscmate.data.models.SyllabusNode
import com.example.upscmate.data.models.Topic
import com.example.upscmate.data.models.UserProfile
import com.example.upscmate.data.utils.Converters

@Database(
    entities = [
        UserProfile::class,
        StudySession::class,
        DailyJournal::class,
        Subject::class,
        Chapter::class,
        Topic::class,
        Subtopic::class,
        SyllabusNode::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun studyDao(): StudyDao
    abstract fun syllabusDao(): SyllabusDao
}