package com.example.upscmate.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.practice.MockTestDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.entity.practice.MockTestEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.study.FlashcardEntity
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.converter.FlashcardConverters
import com.example.upscmate.data.database.entity.practice.AttemptEntity

@Database(
    entities = [
        // Study Module
        StudySessionEntity::class,
        StudySessionTopicCrossRef::class,
        StudyGoalEntity::class,
        DailyProgressEntity::class,
        FlashcardEntity::class,  
        
        // Practice Module
        QuestionEntity::class,
        QuestionOptionEntity::class,
        AttemptEntity::class,
        MockTestEntity::class,
        
        // Syllabus Module
        SubjectEntity::class,
        TopicEntity::class,
        
        // Profile Module
        UserProfileEntity::class,
        UserPreferencesEntity::class
    ],
    version = 6, 
    exportSchema = true
)
@TypeConverters(
    Converters::class,
    FlashcardConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    // Study Module DAOs
    abstract fun studySessionDao(): StudySessionDao
    abstract fun studyProgressDao(): StudyProgressDao
    abstract fun flashcardDao(): FlashcardDao  
    
    // Practice Module DAOs
    abstract fun questionDao(): QuestionDao
    abstract fun mockTestDao(): MockTestDao
    
    // Syllabus Module DAOs
    abstract fun subjectDao(): SubjectDao
    abstract fun topicDao(): TopicDao
    
    // Profile Module DAOs
    abstract fun profileDao(): ProfileDao

    companion object {
        const val DATABASE_NAME = "upsc_mate.db"
        const val VERSION = 5  
    }
}