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

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create notes table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    content TEXT NOT NULL,
                    topic_id INTEGER NOT NULL,
                    tags TEXT,
                    created_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updated_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    is_favorite INTEGER NOT NULL DEFAULT 0,
                    last_reviewed_at INTEGER,
                    review_count INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(topic_id) REFERENCES topics(id) ON DELETE CASCADE
                )
            """)

            // Create resources table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS resources (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    type TEXT NOT NULL,
                    url TEXT,
                    local_path TEXT,
                    topic_id INTEGER NOT NULL,
                    download_status TEXT NOT NULL DEFAULT 'NOT_DOWNLOADED',
                    file_size INTEGER,
                    mime_type TEXT,
                    created_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updated_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    last_accessed_at INTEGER,
                    access_count INTEGER NOT NULL DEFAULT 0,
                    is_favorite INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(topic_id) REFERENCES topics(id) ON DELETE CASCADE
                )
            """)

            // Create mind_maps table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mind_maps (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL DEFAULT '',
                    topic_id INTEGER NOT NULL,
                    nodes TEXT NOT NULL,
                    created_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updated_at INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    last_accessed_at INTEGER,
                    is_favorite INTEGER NOT NULL DEFAULT 0,
                    layout_type TEXT NOT NULL DEFAULT 'HIERARCHICAL',
                    FOREIGN KEY(topic_id) REFERENCES topics(id) ON DELETE CASCADE
                )
            """)

            // Create indices for notes table
            database.execSQL("CREATE INDEX IF NOT EXISTS index_notes_topic_id ON notes(topic_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_notes_created_at ON notes(created_at)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_notes_updated_at ON notes(updated_at)")

            // Create indices for resources table
            database.execSQL("CREATE INDEX IF NOT EXISTS index_resources_topic_id ON resources(topic_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_resources_type ON resources(type)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_resources_created_at ON resources(created_at)")

            // Create indices for mind_maps table
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mind_maps_topic_id ON mind_maps(topic_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mind_maps_created_at ON mind_maps(created_at)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mind_maps_updated_at ON mind_maps(updated_at)")
        }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create mock_tests table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mock_tests (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    duration INTEGER NOT NULL,
                    total_questions INTEGER NOT NULL,
                    marks_per_question INTEGER NOT NULL,
                    negative_marking REAL NOT NULL,
                    difficulty TEXT NOT NULL,
                    instructions_html TEXT,
                    passing_percentage REAL NOT NULL DEFAULT 35,
                    time_per_question INTEGER NOT NULL DEFAULT 2,
                    created_at INTEGER NOT NULL,
                    updated_at INTEGER NOT NULL,
                    started_at INTEGER,
                    completed_at INTEGER,
                    paused_at INTEGER,
                    remaining_time INTEGER,
                    is_completed INTEGER NOT NULL DEFAULT 0,
                    score INTEGER,
                    accuracy REAL,
                    time_taken INTEGER,
                    attempted_questions INTEGER,
                    correct_answers INTEGER,
                    incorrect_answers INTEGER,
                    skipped_questions INTEGER,
                    average_time_per_question REAL,
                    subject_wise_performance TEXT,
                    difficulty_wise_accuracy TEXT
                )
            """)

            // Create mock_test_questions table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mock_test_questions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    mock_test_id INTEGER NOT NULL,
                    question_id INTEGER,
                    order_number INTEGER NOT NULL,
                    question_text TEXT NOT NULL,
                    explanation TEXT,
                    subject TEXT NOT NULL,
                    topic TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    options TEXT NOT NULL,
                    correct_option_index INTEGER NOT NULL,
                    time_limit INTEGER,
                    marks INTEGER,
                    negative_marks REAL,
                    FOREIGN KEY(mock_test_id) REFERENCES mock_tests(id) ON DELETE CASCADE,
                    FOREIGN KEY(question_id) REFERENCES questions(id) ON DELETE CASCADE
                )
            """)

            // Create mock_test_attempts table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mock_test_attempts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    mock_test_id INTEGER NOT NULL,
                    question_id INTEGER NOT NULL,
                    selected_option_index INTEGER,
                    is_correct INTEGER,
                    time_taken INTEGER NOT NULL DEFAULT 0,
                    is_marked_for_review INTEGER NOT NULL DEFAULT 0,
                    is_guesswork INTEGER NOT NULL DEFAULT 0,
                    confidence INTEGER,
                    notes TEXT,
                    time_to_first_response INTEGER,
                    option_change_count INTEGER NOT NULL DEFAULT 0,
                    visit_count INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY(mock_test_id) REFERENCES mock_tests(id) ON DELETE CASCADE,
                    FOREIGN KEY(question_id) REFERENCES mock_test_questions(id) ON DELETE CASCADE
                )
            """)

            // Create indices for mock_tests
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_created_at ON mock_tests(created_at)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_started_at ON mock_tests(started_at)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_completed_at ON mock_tests(completed_at)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_difficulty ON mock_tests(difficulty)")

            // Create indices for mock_test_questions
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_mock_test_id ON mock_test_questions(mock_test_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_question_id ON mock_test_questions(question_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_subject ON mock_test_questions(subject)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_difficulty ON mock_test_questions(difficulty)")

            // Create indices for mock_test_attempts
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_attempts_mock_test_id ON mock_test_attempts(mock_test_id)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_attempts_question_id ON mock_test_attempts(question_id)")
            
            // Create new tables for updated mock test implementation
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
                    passingPercentage REAL NOT NULL DEFAULT 35,
                    timePerQuestion INTEGER NOT NULL DEFAULT 2,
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
                    averageTimePerQuestion REAL,
                    subjectWisePerformance TEXT,
                    difficultyWiseAccuracy TEXT
                )
            """)
        }
    }
    
    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create indices for mock_tests_new
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_new_createdAt ON mock_tests_new(createdAt)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_new_startedAt ON mock_tests_new(startedAt)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_new_completedAt ON mock_tests_new(completedAt)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_tests_new_difficulty ON mock_tests_new(difficulty)")
            
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mock_test_questions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    mockTestId INTEGER NOT NULL,
                    questionId INTEGER,
                    orderNumber INTEGER NOT NULL,
                    questionText TEXT NOT NULL,
                    explanation TEXT,
                    subject TEXT NOT NULL,
                    topic TEXT NOT NULL,
                    difficulty TEXT NOT NULL,
                    options TEXT NOT NULL,
                    correctOptionIndex INTEGER NOT NULL,
                    timeLimit INTEGER,
                    marks INTEGER,
                    negativeMarks REAL,
                    FOREIGN KEY(mockTestId) REFERENCES mock_tests_new(id) ON DELETE CASCADE
                )
            """
            )
            
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mock_test_attempts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    mockTestId INTEGER NOT NULL,
                    questionId INTEGER NOT NULL,
                    selectedOptionIndex INTEGER,
                    isCorrect INTEGER,
                    timeTaken INTEGER NOT NULL DEFAULT 0,
                    isMarkedForReview INTEGER NOT NULL DEFAULT 0,
                    isGuesswork INTEGER NOT NULL DEFAULT 0,
                    confidence INTEGER,
                    notes TEXT,
                    FOREIGN KEY(mockTestId) REFERENCES mock_tests_new(id) ON DELETE CASCADE,
                    FOREIGN KEY(questionId) REFERENCES mock_test_questions(id) ON DELETE CASCADE
                )
            """
            )
            
            // Create indices for new mock test tables
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_mockTestId ON mock_test_questions(mockTestId)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_orderNumber ON mock_test_questions(orderNumber)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_questions_difficulty ON mock_test_questions(difficulty)")
            
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_attempts_mockTestId ON mock_test_attempts(mockTestId)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_attempts_questionId ON mock_test_attempts(questionId)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mock_test_attempts_mockTestId_questionId ON mock_test_attempts(mockTestId, questionId)")
        }
    }
    
    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create mains_sections table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS mains_sections (
                    sectionId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    mainsSubjectId INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    marksAllocation INTEGER,
                    orderIndex INTEGER NOT NULL,
                    status TEXT NOT NULL DEFAULT 'NOT_STARTED',
                    completionPercentage REAL NOT NULL DEFAULT 0.0,
                    createdAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    updatedAt INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()},
                    FOREIGN KEY(mainsSubjectId) REFERENCES mains_subjects(mainsSubjectId) ON DELETE CASCADE
                )
            """)
            
            // Create indices for mains_sections
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mains_sections_mainsSubjectId ON mains_sections(mainsSubjectId)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mains_sections_title ON mains_sections(title)")
            database.execSQL("CREATE INDEX IF NOT EXISTS index_mains_sections_mainsSubjectId_orderIndex ON mains_sections(mainsSubjectId, orderIndex)")
        }
    }
}