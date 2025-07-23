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
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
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
import com.example.upscmate.data.database.entity.study.TopicRevisionEntity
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
        TopicRevisionEntity::class,
        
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
    version = 25,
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
    abstract fun topicRevisionDao(): TopicRevisionDao
    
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
            .addMigrations(MIGRATION_13_14, MIGRATION_23_24, MIGRATION_24_25)
            // Temporarily disable destructive migration until we fix database issues
            //.fallbackToDestructiveMigration() 
            .build()
        }
        
        /**
         * Migration from database version 13 to 14
         * Changes:
         * 1. Renames mock_tests table to mock_tests_new with updated column names
         * 2. Creates revision_schedule table
         */
        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create the new mock_tests table with updated column names
                db.execSQL("""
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
                db.execSQL("""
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
                db.execSQL("DROP TABLE IF EXISTS mock_tests")
                
                // Create revision schedule table
                db.execSQL("""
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
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_revision_schedule_topic_id ON revision_schedule (topic_id)"
                )
                
                // Create index on scheduled_date for better queries
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_revision_schedule_date ON revision_schedule (scheduled_date)"
                )
            }
        }
        
        /**
         * Migration from database version 23 to 24
         * Changes:
         * 1. Creates topic_revisions table with proper schema
         */
        val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create topic_revisions table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS topic_revisions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        topic_id INTEGER NOT NULL,
                        last_revised_date INTEGER NOT NULL DEFAULT 0,
                        next_revision_date INTEGER NOT NULL,
                        repetition_count INTEGER NOT NULL DEFAULT 0,
                        ease_factor REAL NOT NULL DEFAULT 2.5,
                        confidence REAL NOT NULL DEFAULT 0.0,
                        preparation_type TEXT NOT NULL DEFAULT 'BOTH',
                        FOREIGN KEY (topic_id) REFERENCES topics (id) ON DELETE CASCADE
                    )
                """.trimIndent())
                
                // Create indices for better query performance
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_topic_revisions_topic_id ON topic_revisions (topic_id)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_topic_revisions_next_revision_date ON topic_revisions (next_revision_date)"
                )
            }
        }
        
        /**
         * Migration from database version 24 to 25
         * Fixes schema mismatch for subject/topic tables
         */
        val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Recreate subjects table with proper schema
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS subjects_new (
                        subject_id INTEGER PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT,
                        type TEXT NOT NULL,
                        icon_url TEXT,
                        total_topics INTEGER NOT NULL DEFAULT 0,
                        completed_topics INTEGER NOT NULL DEFAULT 0,
                        order_index INTEGER NOT NULL DEFAULT 0,
                        paper_code TEXT,
                        exam_type TEXT,
                        difficulty INTEGER,
                        popularity INTEGER,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                """.trimIndent())

                // Copy data from old table
                db.execSQL("""
                    INSERT INTO subjects_new (
                        subject_id, name, description, type, icon_url,
                        total_topics, completed_topics, order_index,
                        paper_code, exam_type, difficulty, popularity,
                        created_at, updated_at
                    )
                    SELECT
                        subject_id, name, description, type, icon_url,
                        total_topics, completed_topics, order_index,
                        paper_code, exam_type, difficulty, popularity,
                        created_at, updated_at
                    FROM subjects
                """.trimIndent())

                // Drop old table and rename new one
                db.execSQL("DROP TABLE subjects")
                db.execSQL("ALTER TABLE subjects_new RENAME TO subjects")

                // Recreate topics table with proper schema
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS topics_new (
                        topic_id INTEGER PRIMARY KEY NOT NULL,
                        subject_id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT,
                        parent_topic_id INTEGER,
                        order_index INTEGER NOT NULL DEFAULT 0,
                        is_completed INTEGER NOT NULL DEFAULT 0,
                        completion_date INTEGER,
                        estimated_time INTEGER NOT NULL DEFAULT 0,
                        actual_time INTEGER NOT NULL DEFAULT 0,
                        importance INTEGER NOT NULL DEFAULT 2,
                        difficulty INTEGER NOT NULL DEFAULT 2,
                        notes TEXT,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        FOREIGN KEY (subject_id) REFERENCES subjects (subject_id) ON DELETE CASCADE,
                        FOREIGN KEY (parent_topic_id) REFERENCES topics (topic_id) ON DELETE CASCADE
                    )
                """.trimIndent())

                // Copy data from old table
                db.execSQL("""
                    INSERT INTO topics_new (
                        topic_id, subject_id, name, description, parent_topic_id,
                        order_index, is_completed, completion_date,
                        estimated_time, actual_time, importance, difficulty,
                        notes, created_at, updated_at
                    )
                    SELECT
                        topic_id, subject_id, name, description, parent_topic_id,
                        order_index, is_completed, completion_date,
                        estimated_time, actual_time, importance, difficulty,
                        notes, created_at, updated_at
                    FROM topics
                """.trimIndent())

                // Drop old table and rename new one
                db.execSQL("DROP TABLE topics")
                db.execSQL("ALTER TABLE topics_new RENAME TO topics")

                // Recreate indices
                db.execSQL("CREATE INDEX IF NOT EXISTS index_topics_subject_id ON topics (subject_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_topics_parent_topic_id ON topics (parent_topic_id)")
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
        
        /**
        * Emergency recovery utility to reload syllabus data from assets
        * Call this when syllabus data is missing after database migrations
        */
        suspend fun recoverSyllabusData(context: Context) {
            withContext(Dispatchers.IO) {
                Timber.tag("AppDatabase").d("Starting emergency syllabus data recovery")
                
                try {
                    // First check if data is actually missing
                    val db = Room.databaseBuilder(
                        context,
                        AppDatabase::class.java,
                        DATABASE_NAME
                    ).build()
                    
                    // Check for existence of preliminary subjects
                    val prelimCount = db.preliminarySubjectDao().getPreliminarySubjectCount()
                    val mainsCount = db.mainsSubjectDao().getMainsSubjectCount()
                    val optionalCount = db.optionalSubjectDao().getOptionalSubjectCount()
                    val topicCount = db.topicDao().getTopicCount()
                    
                    Timber.tag("AppDatabase").d("Data check: Prelim=$prelimCount, Mains=$mainsCount, Optional=$optionalCount, Topics=$topicCount")
                    
                    if (prelimCount == 0 || mainsCount == 0 || topicCount == 0) {
                        Timber.tag("AppDatabase").w("Missing syllabus data detected, initiating recovery")
                        
                        // Ensure required mains subjects exist
                        ensureMainsSubjects(db)
                        
                        // Ensure required optional subjects exist
                        ensureOptionalSubjects(db) 
                         
                        // Verify data was loaded
                        val newTopicCount = db.topicDao().getTopicCount()
                        Timber.tag("AppDatabase").d("Recovery complete: $newTopicCount topics loaded")
                    } else {
                        Timber.tag("AppDatabase").d("Syllabus data appears to be intact, recovery not needed")
                    }
                    
                    db.close()
                    
                } catch (e: Exception) {
                    Timber.tag("AppDatabase").e(e, "Error during syllabus recovery: ${e.message}")
                }
            }
        }
        
        /**
         * Ensure required mains subjects exist in the database
         */
        private suspend fun ensureMainsSubjects(db: AppDatabase) {
            val mainsSubjects = listOf(
                MainsSubjectEntity(
                    mainsSubjectId = 11L,
                    name = "General Studies Paper I",
                    description = "Indian Heritage & Culture, History and Geography",
                    paperCode = "GS-M1",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 1,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 12L,
                    name = "General Studies Paper II",
                    description = "Governance, Constitution & Polity",
                    paperCode = "GS-M2",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 2,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 13L,
                    name = "General Studies Paper III",
                    description = "Technology, Economic Development, Bio-diversity, Security and Disaster Management",
                    paperCode = "GS-M3",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 6,
                    completedSections = 0,
                    orderIndex = 3,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 14L,
                    name = "General Studies Paper IV",
                    description = "Ethics, Integrity and Aptitude",
                    paperCode = "GS-M4",
                    paperType = "GS",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 4,
                    totalMarks = 250,
                    duration = 180
                ),
                MainsSubjectEntity(
                    mainsSubjectId = 15L,
                    name = "Essay Paper",
                    description = "Essay Writing",
                    paperCode = "ESSAY",
                    paperType = "ESSAY",
                    syllabus = null,
                    iconUrl = null,
                    totalSections = 0,
                    completedSections = 0,
                    orderIndex = 5,
                    totalMarks = 250,
                    duration = 180
                )
            )
            
            for (subject in mainsSubjects) {
                try {
                    db.mainsSubjectDao().insertMainsSubject(subject)
                    
                    // Also ensure subject exists in main subject table
                    val mainSubject = SubjectEntity(
                        subjectId = subject.mainsSubjectId,
                        name = subject.name,
                        description = subject.description,
                        type = com.example.upscmate.data.model.syllabus.SubjectType.MAINS,
                        iconUrl = subject.iconUrl,
                        totalTopics = subject.totalSections,
                        completedTopics = subject.completedSections,
                        orderIndex = subject.orderIndex,
                        paperCode = subject.paperCode,
                        examType = subject.paperType
                    )
                    db.subjectDao().insertSubject(mainSubject)
                    
                    Timber.tag("AppDatabase").d("Created mains subject: ${subject.name}")
                } catch (e: Exception) {
                    Timber.tag("AppDatabase").e("Error creating mains subject ${subject.name}: ${e.message}")
                }
            }
        }
        
        /**
         * Ensure required optional subjects exist in the database 
         */
        private suspend fun ensureOptionalSubjects(db: AppDatabase) {
            val optionalSubjects = listOf(
                OptionalSubjectEntity(
                    optionalSubjectId = 21L,
                    name = "Psychology Paper I",
                    description = "Foundations of Psychology",
                    code = "PSY-1",
                    difficulty = 3,
                    popularity = 0,
                    paperOneSyllabus = null,
                    paperTwoSyllabus = null,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 1
                ),
                OptionalSubjectEntity(
                    optionalSubjectId = 22L,
                    name = "Psychology Paper II",
                    description = "Psychology: Applications and Issues",
                    code = "PSY-2",
                    difficulty = 3,
                    popularity = 0,
                    paperOneSyllabus = null,
                    paperTwoSyllabus = null,
                    iconUrl = null,
                    totalTopics = 0,
                    completedTopics = 0,
                    orderIndex = 2
                )
            )
            
            for (subject in optionalSubjects) {
                try {
                    db.optionalSubjectDao().insertOptionalSubject(subject)
                    
                    // Also ensure subject exists in main subject table
                    val mainSubject = SubjectEntity(
                        subjectId = subject.optionalSubjectId,
                        name = subject.name,
                        description = subject.description,
                        type = com.example.upscmate.data.model.syllabus.SubjectType.OPTIONAL,
                        iconUrl = subject.iconUrl,
                        totalTopics = subject.totalTopics,
                        completedTopics = subject.completedTopics,
                        orderIndex = subject.orderIndex,
                        paperCode = subject.code,
                        difficulty = subject.difficulty,
                        popularity = subject.popularity
                    )
                    db.subjectDao().insertSubject(mainSubject)
                    
                    Timber.tag("AppDatabase").d("Created optional subject: ${subject.name}")
                } catch (e: Exception) {
                    Timber.tag("AppDatabase").e("Error creating optional subject ${subject.name}: ${e.message}")
                }
            }
        }
    }
}
