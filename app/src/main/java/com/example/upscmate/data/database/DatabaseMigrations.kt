package com.example.upscmate.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // First, drop the existing indices and foreign keys
            database.execSQL("DROP INDEX IF EXISTS index_session_topic_refs_topicId")
            database.execSQL("DROP INDEX IF EXISTS index_session_topic_refs_sessionId")
            
            // Create temporary table with new schema
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS session_topic_refs_temp (
                    sessionId INTEGER NOT NULL,
                    topicId INTEGER NOT NULL,
                    timeSpent INTEGER NOT NULL DEFAULT 0,
                    lastInteraction INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    PRIMARY KEY(sessionId, topicId),
                    FOREIGN KEY(sessionId) REFERENCES study_sessions(sessionId) ON DELETE CASCADE,
                    FOREIGN KEY(topicId) REFERENCES topics(topicId) ON DELETE NO ACTION
                )
            """)

            // Copy data to temporary table
            database.execSQL("""
                INSERT INTO session_topic_refs_temp (sessionId, topicId, timeSpent, lastInteraction)
                SELECT sessionId, topicId, timeSpent, lastInteraction FROM session_topic_refs
            """)

            // Drop old table
            database.execSQL("DROP TABLE session_topic_refs")

            // Rename temp table to original
            database.execSQL("ALTER TABLE session_topic_refs_temp RENAME TO session_topic_refs")

            // Recreate indices
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_session_topic_refs_sessionId 
                ON session_topic_refs (sessionId)
            """)
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_session_topic_refs_topicId 
                ON session_topic_refs (topicId)
            """)

            // Add createdAt and updatedAt columns to TopicEntity
            database.execSQL(
                "ALTER TABLE topics ADD COLUMN createdAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()}"
            )
            database.execSQL(
                "ALTER TABLE topics ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()}"
            )

            // Ensure correct default value for status
            database.execSQL(
                "UPDATE topics SET status = 'NOT_STARTED' WHERE status IS NULL"
            )
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create study_goals table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS study_goals (
                    goalId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    userId INTEGER NOT NULL DEFAULT 1,
                    dailyTimeTarget INTEGER NOT NULL,
                    weeklyTimeTarget INTEGER NOT NULL,
                    startDate INTEGER NOT NULL,
                    endDate INTEGER,
                    isActive INTEGER NOT NULL DEFAULT 1,
                    createdAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updatedAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()}
                )
            """)

            // Create daily_progress table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS daily_progress (
                    date INTEGER NOT NULL,
                    userId INTEGER NOT NULL DEFAULT 1,
                    totalStudyTime INTEGER NOT NULL DEFAULT 0,
                    focusTime INTEGER NOT NULL DEFAULT 0,
                    breakTime INTEGER NOT NULL DEFAULT 0,
                    sessionsCompleted INTEGER NOT NULL DEFAULT 0,
                    goalAchieved INTEGER NOT NULL DEFAULT 0,
                    updatedAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    PRIMARY KEY(date, userId)
                )
            """)

            // Create index on date for daily_progress
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_daily_progress_date 
                ON daily_progress (date)
            """)
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create flashcards table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS flashcards (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    front TEXT NOT NULL,
                    back TEXT NOT NULL,
                    topic_id INTEGER NOT NULL,
                    difficulty TEXT NOT NULL DEFAULT 'MEDIUM',
                    next_review_date INTEGER NOT NULL,
                    review_count INTEGER NOT NULL DEFAULT 0,
                    last_reviewed INTEGER,
                    confidence_level INTEGER NOT NULL DEFAULT 0,
                    created_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updated_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    FOREIGN KEY(topic_id) REFERENCES topics(id) ON DELETE CASCADE
                )
            """)

            // Create indices for flashcards table
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_flashcards_topic_id 
                ON flashcards (topic_id)
            """)
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_flashcards_next_review_date 
                ON flashcards (next_review_date)
            """)
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_flashcards_created_at 
                ON flashcards (created_at)
            """)
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create question_attempts table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS question_attempts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    question_id INTEGER NOT NULL,
                    selected_option TEXT NOT NULL,
                    time_spent INTEGER NOT NULL,
                    timestamp INTEGER NOT NULL,
                    FOREIGN KEY(question_id) REFERENCES questions(id) ON DELETE CASCADE
                )
            """)

            // Create index for quick lookups
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_question_attempts_question_id 
                ON question_attempts (question_id)
            """)

            // Create index for timestamp-based queries
            database.execSQL("""
                CREATE INDEX IF NOT EXISTS index_question_attempts_timestamp 
                ON question_attempts (timestamp)
            """)
        }
    }
}