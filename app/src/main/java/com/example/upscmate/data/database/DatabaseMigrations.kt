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
}