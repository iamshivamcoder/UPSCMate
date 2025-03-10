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
    version = 21,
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

    companion object {
        const val DATABASE_NAME = "upsc_mate.db"
        const val DATABASE_VERSION = 21
        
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
        
        // Migration from 16 to 17
        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add parent_id and level columns to topics table if they don't exist
                try {
                    database.execSQL("ALTER TABLE topics ADD COLUMN IF NOT EXISTS parent_id INTEGER DEFAULT NULL")
                    database.execSQL("ALTER TABLE topics ADD COLUMN IF NOT EXISTS level INTEGER NOT NULL DEFAULT 1")
                    
                    // Add indexes for faster hierarchical queries
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_parent_id ON topics(parent_id)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_level ON topics(level)")
                    
                    // Add combined index for efficient hierarchical filtering
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_topics_hierarchy " +
                        "ON topics(subject_id, parent_id, level)"
                    )
                    
                    android.util.Log.d("AppDatabase", "Migration 16 to 17 completed successfully")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error in migration 16 to 17: ${e.message}")
                    throw e
                }
            }
        }
        
        // Migration from 17 to 18
        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    // Drop the old topics table
                    database.execSQL("DROP TABLE IF EXISTS topics_old")
                    
                    // Rename the current topics table
                    database.execSQL("ALTER TABLE topics RENAME TO topics_old")
                    
                    // Create new topics table with correct column names
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS topics (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            subjectId INTEGER NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            importance INTEGER NOT NULL,
                            status TEXT NOT NULL DEFAULT 'NOT_STARTED',
                            last_studied INTEGER,
                            revision_count INTEGER NOT NULL DEFAULT 0,
                            prelims_progress REAL NOT NULL DEFAULT 0,
                            mains_progress REAL NOT NULL DEFAULT 0,
                            last_studied_for TEXT,
                            prelims_revision_count INTEGER NOT NULL DEFAULT 0,
                            mains_revision_count INTEGER NOT NULL DEFAULT 0,
                            next_revision_due INTEGER,
                            difficulty_level INTEGER NOT NULL DEFAULT 0,
                            confidence_level INTEGER NOT NULL DEFAULT 0,
                            avg_study_time INTEGER NOT NULL DEFAULT 0,
                            is_flagged INTEGER NOT NULL DEFAULT 0,
                            last_test_score REAL,
                            parent_id INTEGER,
                            level INTEGER NOT NULL DEFAULT 1,
                            created_at INTEGER NOT NULL,
                            updated_at INTEGER NOT NULL
                        )
                    """)
                    
                    // Copy data from old table to new table
                    database.execSQL("""
                        INSERT INTO topics (
                            id, subjectId, name, description, importance, status,
                            last_studied, revision_count, prelims_progress, mains_progress,
                            last_studied_for, prelims_revision_count, mains_revision_count,
                            next_revision_due, difficulty_level, confidence_level,
                            avg_study_time, is_flagged, last_test_score, parent_id,
                            level, created_at, updated_at
                        )
                        SELECT 
                            id, subject_id, name, description, importance, status,
                            last_studied, revision_count, prelims_progress, mains_progress,
                            last_studied_for, prelims_revision_count, mains_revision_count,
                            next_revision_due, difficulty_level, confidence_level,
                            avg_study_time, is_flagged, last_test_score, parent_id,
                            level, created_at, updated_at
                        FROM topics_old
                    """)
                    
                    // Recreate indices
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_subjectId ON topics(subjectId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_name ON topics(name)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_status ON topics(status)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_next_revision_due ON topics(next_revision_due)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_is_flagged ON topics(is_flagged)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_parent_id ON topics(parent_id)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_level ON topics(level)")
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_topics_hierarchy " +
                        "ON topics(subjectId, parent_id, level)"
                    )
                    
                    // Drop the old table
                    database.execSQL("DROP TABLE IF EXISTS topics_old")
                    
                    android.util.Log.d("AppDatabase", "Migration 17 to 18 completed successfully")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error in migration 17 to 18: ${e.message}", e)
                    throw e
                }
            }
        }
        
        // Migration from 18 to 19
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // No schema changes needed for study_sessions table
                // We just changed how sessionType is handled in code 
                // (from String to SessionType enum with TypeConverter)
                
                // Add user profile tables if they don't exist
                try {
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS user_profiles (
                            userId TEXT PRIMARY KEY NOT NULL,
                            name TEXT NOT NULL,
                            email TEXT NOT NULL,
                            photoUrl TEXT,
                            joinDate INTEGER NOT NULL,
                            lastActive INTEGER NOT NULL
                        )
                    """)
                    
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_user_profiles_email ON user_profiles(email)")
                    
                    // Create user preferences table
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS user_preferences (
                            prefId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            userId TEXT NOT NULL,
                            category TEXT NOT NULL,
                            prefKey TEXT NOT NULL,
                            value TEXT NOT NULL,
                            updatedAt INTEGER NOT NULL,
                            FOREIGN KEY(userId) REFERENCES user_profiles(userId) ON DELETE CASCADE
                        )
                    """)
                    
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_user_preferences_userId ON user_preferences(userId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_user_preferences_category_key ON user_preferences(category, prefKey)")
                    
                    android.util.Log.d("AppDatabase", "User profiles tables created successfully")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error creating user profile tables: ${e.message}")
                    // Continue even if this fails - the app can still work without these tables
                }
                
                // Add columns for storing analytics data in mock_tests_new table
                try {
                    database.execSQL("ALTER TABLE mock_tests_new ADD COLUMN IF NOT EXISTS subjectWisePerformance TEXT NULL")
                    database.execSQL("ALTER TABLE mock_tests_new ADD COLUMN IF NOT EXISTS difficultyWiseAccuracy TEXT NULL")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error adding columns to mock_tests_new: ${e.message}")
                    // Continue even if this fails - the app can still work without these columns
                }
            }
        }
        
        // Migration from 19 to 20
        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    // Check if subjects table exists
                    val cursor = database.query("SELECT name FROM sqlite_master WHERE type='table' AND name='subjects'")
                    val tableExists = cursor.moveToFirst()
                    cursor.close()
                    
                    if (tableExists) {
                        // Rename the existing subjects table
                        database.execSQL("ALTER TABLE subjects RENAME TO subjects_old")
                    }
                    
                    // Create new subjects table with correct schema
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS subjects (
                            subjectId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            type TEXT NOT NULL,
                            iconUrl TEXT,
                            totalTopics INTEGER NOT NULL DEFAULT 0,
                            completedTopics INTEGER NOT NULL DEFAULT 0,
                            orderIndex INTEGER NOT NULL,
                            paperCode TEXT,
                            examType TEXT,
                            syllabus TEXT,
                            totalSections INTEGER,
                            completedSections INTEGER,
                            totalMarks INTEGER,
                            duration INTEGER,
                            popularity INTEGER NOT NULL DEFAULT 0,
                            difficulty INTEGER NOT NULL DEFAULT 0,
                            paperOneSyllabus TEXT,
                            paperTwoSyllabus TEXT,
                            createdAt INTEGER NOT NULL,
                            updatedAt INTEGER NOT NULL
                        )
                    """)
                    
                    // Create indices
                    database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_subjects_name ON subjects(name)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_subjects_orderIndex ON subjects(orderIndex)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_subjects_type ON subjects(type)")
                    database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_subjects_paperCode ON subjects(paperCode)")
                    
                    // Copy data if the old table exists
                    if (tableExists) {
                        try {
                            database.execSQL("""
                                INSERT INTO subjects 
                                SELECT * FROM subjects_old
                            """)
                            
                            // Drop the old table
                            database.execSQL("DROP TABLE subjects_old")
                            
                            android.util.Log.d("AppDatabase", "Migrated subjects data successfully")
                        } catch (e: Exception) {
                            android.util.Log.e("AppDatabase", "Failed to migrate subjects data: ${e.message}", e)
                            // Continue without copying data, we'll reinitialize
                        }
                    }
                    
                    android.util.Log.d("AppDatabase", "Migration 19 to 20 completed successfully")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error in migration 19 to 20: ${e.message}", e)
                    throw e
                }
            }
        }
        
        // Migration from 20 to 21
        val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(database: SupportSQLiteDatabase) {
                try {
                    // Drop existing tables if they exist
                    database.execSQL("DROP TABLE IF EXISTS preliminary_subjects")
                    database.execSQL("DROP TABLE IF EXISTS mains_subjects")
                    database.execSQL("DROP TABLE IF EXISTS optional_subjects")
                    database.execSQL("DROP TABLE IF EXISTS topics")

                    // Create preliminary_subjects table
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS preliminary_subjects (
                            preliminarySubjectId INTEGER PRIMARY KEY NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            paperCode TEXT,
                            examType TEXT NOT NULL,
                            syllabus TEXT,
                            iconUrl TEXT,
                            totalTopics INTEGER NOT NULL DEFAULT 0,
                            completedTopics INTEGER NOT NULL DEFAULT 0,
                            orderIndex INTEGER NOT NULL DEFAULT 0,
                            createdAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now')),
                            updatedAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now'))
                        )
                    """)

                    // Create mains_subjects table
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS mains_subjects (
                            mainsSubjectId INTEGER PRIMARY KEY NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            paperCode TEXT,
                            paperType TEXT NOT NULL,
                            syllabus TEXT,
                            iconUrl TEXT,
                            totalSections INTEGER NOT NULL DEFAULT 0,
                            completedSections INTEGER NOT NULL DEFAULT 0,
                            orderIndex INTEGER NOT NULL DEFAULT 0,
                            totalMarks INTEGER,
                            duration INTEGER,
                            createdAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now')),
                            updatedAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now'))
                        )
                    """)

                    // Create optional_subjects table
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS optional_subjects (
                            optionalSubjectId INTEGER PRIMARY KEY NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            code TEXT,
                            difficulty INTEGER NOT NULL DEFAULT 3,
                            popularity INTEGER NOT NULL DEFAULT 0,
                            paperOneSyllabus TEXT,
                            paperTwoSyllabus TEXT,
                            iconUrl TEXT,
                            totalTopics INTEGER NOT NULL DEFAULT 0,
                            completedTopics INTEGER NOT NULL DEFAULT 0,
                            orderIndex INTEGER NOT NULL DEFAULT 0,
                            createdAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now')),
                            updatedAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now'))
                        )
                    """)

                    // Create topics table
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS topics (
                            id INTEGER PRIMARY KEY NOT NULL,
                            subjectId INTEGER NOT NULL,
                            name TEXT NOT NULL,
                            description TEXT,
                            importance INTEGER NOT NULL DEFAULT 3,
                            status TEXT NOT NULL DEFAULT 'NOT_STARTED',
                            prelimsProgress REAL NOT NULL DEFAULT 0,
                            mainsProgress REAL NOT NULL DEFAULT 0,
                            lastStudiedFor TEXT,
                            prelimsRevisionCount INTEGER NOT NULL DEFAULT 0,
                            mainsRevisionCount INTEGER NOT NULL DEFAULT 0,
                            lastStudied INTEGER,
                            parentId INTEGER,
                            level INTEGER NOT NULL DEFAULT 1,
                            createdAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now')),
                            updatedAt INTEGER NOT NULL DEFAULT (strftime('%s', 'now'))
                        )
                    """)

                    // Create indices
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_subjectId ON topics(subjectId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_parentId ON topics(parentId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_level ON topics(level)")
                    
                    android.util.Log.d("AppDatabase", "Migration 20 to 21 completed successfully")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error in migration 20 to 21: ${e.message}", e)
                    throw e
                }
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
                    
                    android.util.Log.d("AppDatabase", "Cleared all syllabus data")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error clearing syllabus data: ${e.message}")
                } finally {
                    db.close()
                }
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
                MIGRATION_15_16,
                MIGRATION_16_17,
                MIGRATION_17_18,
                MIGRATION_18_19,
                MIGRATION_19_20,
                MIGRATION_20_21
            )
            .fallbackToDestructiveMigration()
            .build()
        }
    }
}