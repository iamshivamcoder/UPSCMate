package com.example.upscmate.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.upscmate.data.database.converter.BasicConverters
import com.example.upscmate.data.database.converter.PracticeConverters
import com.example.upscmate.data.database.converter.StudyConverters
import com.example.upscmate.data.database.converter.SyllabusConverters
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.dao.study.MindMapDao
import com.example.upscmate.data.database.dao.study.NoteDao
import com.example.upscmate.data.database.dao.study.ResourceDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSectionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.RevisionScheduleDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.practice.AttemptEntity
import com.example.upscmate.data.database.entity.practice.QuestionEntity
import com.example.upscmate.data.database.entity.practice.QuestionOptionEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestAttemptEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity
import com.example.upscmate.data.database.entity.practice.mocktest.MockTestQuestionEntity
import com.example.upscmate.data.database.entity.profile.UserPreferencesEntity
import com.example.upscmate.data.database.entity.profile.UserProfileEntity
import com.example.upscmate.data.database.entity.study.DailyProgressEntity
import com.example.upscmate.data.database.entity.study.FlashcardEntity
import com.example.upscmate.data.database.entity.study.MindMapEntity
import com.example.upscmate.data.database.entity.study.NoteEntity
import com.example.upscmate.data.database.entity.study.ResourceEntity
import com.example.upscmate.data.database.entity.study.StudyGoalEntity
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.entity.syllabus.MainsSectionEntity
import com.example.upscmate.data.database.entity.syllabus.MainsSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.OptionalSubjectEntity
import com.example.upscmate.data.database.entity.syllabus.PreliminarySubjectEntity
import com.example.upscmate.data.database.entity.syllabus.RevisionScheduleEntity
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

@Database(
    entities = [
        // Study Module
        StudySessionEntity::class,
        StudySessionTopicCrossRef::class,
        StudyGoalEntity::class,
        DailyProgressEntity::class,
        FlashcardEntity::class,
        NoteEntity::class,
        ResourceEntity::class,
        MindMapEntity::class,
        
        // Practice Module
        QuestionEntity::class,
        QuestionOptionEntity::class,
        AttemptEntity::class,
        
        // Mock Test Module
        MockTestEntity::class,
        MockTestQuestionEntity::class,
        MockTestAttemptEntity::class,
        
        // Syllabus Module
        SubjectEntity::class,
        TopicEntity::class,
        PreliminarySubjectEntity::class,
        MainsSubjectEntity::class,
        MainsSectionEntity::class,
        OptionalSubjectEntity::class,
        RevisionScheduleEntity::class,
        
        // Profile Module
        UserProfileEntity::class,
        UserPreferencesEntity::class
    ],
    version = 23,
    exportSchema = true 
)
@TypeConverters(
    BasicConverters::class,
    StudyConverters::class,
    SyllabusConverters::class,
    PracticeConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    // Study Module DAOs
    abstract fun studySessionDao(): StudySessionDao
    abstract fun studyProgressDao(): StudyProgressDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun noteDao(): NoteDao
    abstract fun resourceDao(): ResourceDao
    abstract fun mindMapDao(): MindMapDao
    
    // Practice Module DAOs
    abstract fun questionDao(): QuestionDao
    abstract fun mockTestDao(): MockTestDao
    
    // Syllabus Module DAOs
    abstract fun subjectDao(): SubjectDao
    abstract fun topicDao(): TopicDao
    abstract fun preliminarySubjectDao(): PreliminarySubjectDao
    abstract fun mainsSubjectDao(): MainsSubjectDao
    abstract fun mainsSectionDao(): MainsSectionDao
    abstract fun optionalSubjectDao(): OptionalSubjectDao
    abstract fun revisionScheduleDao(): RevisionScheduleDao

    // Profile Module DAOs
    abstract fun profileDao(): ProfileDao
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        const val DATABASE_NAME = "upsc_mate.db"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        @JvmStatic
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }
        
        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
            .addMigrations(MIGRATION_13_14)
            .fallbackToDestructiveMigration() // Always rebuild database on schema changes
            .build()
        }
        
        /**
         * Migration from database version 13 to 14
         * Changes:
         * 1. Renames mock_tests table to mock_tests_new with updated column names
         * 2. Creates revision_schedule table
         */
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create the new mock_tests table with updated column names
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS mock_tests_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT,
                        duration INTEGER NOT NULL,
                        totalQuestions INTEGER NOT NULL,
                        marksPerQuestion INTEGER NOT NULL,
                        negativeMarking REAL NOT NULL,
                        difficulty TEXT NOT NULL,
                        instructionsHtml TEXT,
                        completedAt INTEGER,
                        score INTEGER,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                """.trimIndent())
                
                // Copy data from old table to new table
                database.execSQL("""
                    INSERT INTO mock_tests_new (
                        id, title, description, duration, totalQuestions,
                        marksPerQuestion, negativeMarking, difficulty, 
                        instructionsHtml, completedAt, score,
                        created_at, updated_at
                    )
                    SELECT 
                        id, title, description, duration, total_questions,
                        marks_per_question, negative_marking, difficulty,
                        instructions_html, completed_at, score,
                        created_at, updated_at
                    FROM mock_tests
                """.trimIndent())
                
                // Drop the old table
                database.execSQL("DROP TABLE IF EXISTS mock_tests")
                
                // Create revision schedule table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS revision_schedule (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        topic_id INTEGER NOT NULL,
                        scheduled_date INTEGER NOT NULL,
                        revision_count INTEGER NOT NULL DEFAULT 0,
                        last_revised_at INTEGER,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        FOREIGN KEY (topic_id) REFERENCES topics (id) ON DELETE CASCADE
                    )
                """.trimIndent())
                
                // Create index on topic_id for better performance
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_revision_schedule_topic_id ON revision_schedule (topic_id)"
                )
                
                // Create index on scheduled_date for better queries
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_revision_schedule_date ON revision_schedule (scheduled_date)"
                )
            }
        }
        
        /**
        * Utility method to clear all syllabus-related tables and start fresh
        * This can be called when there are issues with syllabus data
        */
        suspend fun clearAllSyllabusData(context: Context) {
            withContext(Dispatchers.IO) {
                val db = Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build()
                
                try {
                    // Clear all syllabus-related tables
                    db.preliminarySubjectDao().deleteAllPreliminarySubjects()
                    db.mainsSubjectDao().deleteAllMainsSubjects()
                    db.optionalSubjectDao().deleteAllOptionalSubjects()
                    db.topicDao().deleteAllTopics()

                    Timber.tag("AppDatabase").d("Cleared all syllabus data")
                } catch (e: Exception) {
                    Timber.tag("AppDatabase").e("Error clearing syllabus data: ${e.message}")
                } finally {
                    db.close()
                }
            }
        }
    }
}