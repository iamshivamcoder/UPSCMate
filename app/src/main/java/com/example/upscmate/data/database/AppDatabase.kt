package com.example.upscmate.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.upscmate.data.database.converter.DatabaseConverters
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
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
    version = 16,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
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

    companion object {
        const val DATABASE_NAME = "upsc_mate.db"
        const val DATABASE_VERSION = 16
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        // Migration from 13 to 14
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create new mock test tables
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS mock_tests_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        duration INTEGER NOT NULL,
                        totalQuestions INTEGER NOT NULL,
                        marksPerQuestion INTEGER NOT NULL,
                        negativeMarking REAL NOT NULL,
                        difficulty TEXT NOT NULL,
                        instructionsHtml TEXT,
                        passingPercentage REAL NOT NULL,
                        timePerQuestion INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        startedAt INTEGER,
                        completedAt INTEGER,
                        pausedAt INTEGER,
                        remainingTime INTEGER,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        score INTEGER,
                        accuracy REAL,
                        timeTaken INTEGER,
                        attemptedQuestions INTEGER,
                        correctAnswers INTEGER,
                        incorrectAnswers INTEGER,
                        skippedQuestions INTEGER,
                        averageTimePerQuestion REAL
                    )
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_mock_tests_new_createdAt` 
                    ON `mock_tests_new` (`createdAt`)
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_mock_tests_new_startedAt` 
                    ON `mock_tests_new` (`startedAt`)
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_mock_tests_new_completedAt` 
                    ON `mock_tests_new` (`completedAt`)
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_mock_tests_new_difficulty` 
                    ON `mock_tests_new` (`difficulty`)
                """)
                
                // Create revision schedule table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `revision_schedule` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `topic_id` INTEGER NOT NULL,
                        `scheduled_date` INTEGER NOT NULL,
                        `revision_type` TEXT NOT NULL,
                        `is_completed` INTEGER NOT NULL DEFAULT 0,
                        `created_at` INTEGER NOT NULL,
                        FOREIGN KEY(`topic_id`) REFERENCES `topics`(`id`) ON DELETE CASCADE
                    )
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_revision_schedule_topic_id` 
                    ON `revision_schedule` (`topic_id`)
                """)
                
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS `index_revision_schedule_scheduled_date` 
                    ON `revision_schedule` (`scheduled_date`)
                """)
            }
        }
        
        // Migration from 14 to 15
        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // This is an empty migration to update the schema version without changing the database
                // It's required because we changed something in our code that affects the schema hash
            }
        }
        
        // Migration from 15 to 16
        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add new columns to the topics table for enhanced progress tracking
                database.execSQL("ALTER TABLE topics ADD COLUMN next_revision_due INTEGER")
                database.execSQL("ALTER TABLE topics ADD COLUMN difficulty_level INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE topics ADD COLUMN confidence_level INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE topics ADD COLUMN avg_study_time INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE topics ADD COLUMN is_flagged INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE topics ADD COLUMN last_test_score REAL")
                
                // Create index for efficient revision scheduling queries
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_topics_next_revision_due ON topics(next_revision_due)"
                )
                
                // Create index for flagged topics
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_topics_is_flagged ON topics(is_flagged)"
                )
                
                android.util.Log.d("AppDatabase", "Migration 15 to 16 completed successfully")
            }
        }
        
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
            .addMigrations(
                MIGRATION_13_14,
                MIGRATION_14_15,
                MIGRATION_15_16
            )
            .build()
        }
    }
}