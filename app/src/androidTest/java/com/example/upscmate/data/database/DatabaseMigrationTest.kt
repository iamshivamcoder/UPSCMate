package com.example.upscmate.data.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.upscmate.data.database.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    private val TEST_DB = "migration-test"
    
    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Before
    fun setUp() {
        // Clean up before each test
        InstrumentationRegistry.getInstrumentation().targetContext
            .deleteDatabase(TEST_DB)
    }

    @Test
    @Throws(IOException::class)
    fun migrate13To14_EmptyDatabase() = runTest {
        // Create empty version 13 database
        helper.createDatabase(TEST_DB, 13).close()

        // Migrate to version 14
        val db = helper.runMigrationsAndValidate(TEST_DB, 14, true, AppDatabase.MIGRATION_13_14)

        // Verify tables exist
        val tablesCursor = db.query("SELECT name FROM sqlite_master WHERE type='table'")
        val tables = mutableListOf<String>()
        tablesCursor.use {
            while (it.moveToNext()) {
                tables.add(it.getString(0))
            }
        }
        
        // Verify required tables exist
        val message = buildString {
            append("Tables found: ")
            append(tables.joinToString())
        }
        assertTrue(message, tables.contains("mock_tests_new"))
        assertTrue(message, tables.contains("revision_schedule"))
    }

    @Test
    @Throws(IOException::class)
    fun migrate13To14_WithExistingData() = runTest {
        // Create version 13 database with data
        helper.createDatabase(TEST_DB, 13).apply {
            // Insert mock test data
            execSQL("""
                INSERT INTO mock_tests (
                    id, title, description, duration, total_questions, 
                    marks_per_question, negative_marking, difficulty, 
                    created_at, updated_at
                ) VALUES (
                    1, 'Test Mock', 'Test Description', 180, 100, 
                    2, 0.66, 'MEDIUM',
                    ${System.currentTimeMillis()}, ${System.currentTimeMillis()}
                )
            """.trimIndent())
            close()
        }

        // Migrate to version 14
        val db = helper.runMigrationsAndValidate(TEST_DB, 14, true, AppDatabase.MIGRATION_13_14)

        // Verify data still exists and new table structure
        val cursor = db.query("SELECT * FROM mock_tests_new WHERE id = 1")
        cursor.use {
            assertTrue("No data found after migration", it.moveToFirst())
            assertEquals("Title mismatch", "Test Mock", it.getString(it.getColumnIndexOrThrow("title")))
            assertEquals("Duration mismatch", 180L, it.getLong(it.getColumnIndexOrThrow("duration")))
            assertEquals("Question count mismatch", 100, it.getInt(it.getColumnIndexOrThrow("totalQuestions")))
            assertEquals("Marks mismatch", 2, it.getInt(it.getColumnIndexOrThrow("marksPerQuestion")))
            assertEquals("Negative marking mismatch", 0.66f, it.getFloat(it.getColumnIndexOrThrow("negativeMarking")))
            assertEquals("Difficulty mismatch", "MEDIUM", it.getString(it.getColumnIndexOrThrow("difficulty")))
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrate13To14_StressTest() = runTest {
        // Create version 13 database
        helper.createDatabase(TEST_DB, 13).apply {
            // Insert large number of mock tests
            for (i in 1..100) {
                execSQL("""
                    INSERT INTO mock_tests (
                        id, title, description, duration, total_questions, 
                        marks_per_question, negative_marking, difficulty,
                        created_at, updated_at
                    ) VALUES (
                        $i, 'Test Mock $i', 'Description $i', 180, 100,
                        2, 0.66, 'MEDIUM',
                        ${System.currentTimeMillis()}, ${System.currentTimeMillis()}
                    )
                """.trimIndent())
            }
            close()
        }

        // Migrate to version 14
        val db = helper.runMigrationsAndValidate(TEST_DB, 14, true, AppDatabase.MIGRATION_13_14)

        // Verify all data migrated correctly
        val cursor = db.query("SELECT COUNT(*) FROM mock_tests_new")
        cursor.use {
            assertTrue("Failed to read row count", it.moveToFirst())
            assertEquals("Incorrect number of migrated rows", 100, it.getInt(0))
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrate13To14_WithNullableFields() = runTest {
        // Create version 13 database
        helper.createDatabase(TEST_DB, 13).apply {
            // Insert mock test with nullable fields
            execSQL("""
                INSERT INTO mock_tests (
                    id, title, description, duration, total_questions, 
                    marks_per_question, negative_marking, difficulty,
                    instructions_html, completed_at, score,
                    created_at, updated_at
                ) VALUES (
                    1, 'Test Mock', 'Test Description', 180, 100,
                    2, 0.66, 'MEDIUM',
                    NULL, NULL, NULL,
                    ${System.currentTimeMillis()}, ${System.currentTimeMillis()}
                )
            """.trimIndent())
            close()
        }

        // Migrate to version 14
        val db = helper.runMigrationsAndValidate(TEST_DB, 14, true, AppDatabase.MIGRATION_13_14)

        // Verify nullable fields are handled correctly
        val cursor = db.query("SELECT * FROM mock_tests_new WHERE id = 1")
        cursor.use {
            assertTrue("No data found after migration", it.moveToFirst())
            assertTrue("instructionsHtml should be null", it.isNull(it.getColumnIndexOrThrow("instructionsHtml")))
            assertTrue("completedAt should be null", it.isNull(it.getColumnIndexOrThrow("completedAt")))
            assertTrue("score should be null", it.isNull(it.getColumnIndexOrThrow("score")))
        }
    }

    @Test
    @Throws(IOException::class)
    fun migrateAll() = runTest {
        // Create earliest version of the database
        helper.createDatabase(TEST_DB, 1).close()

        // Open latest version of the database. Room validates all migrations
        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java,
            TEST_DB
        ).addMigrations(AppDatabase.MIGRATION_13_14)
        .build().apply {
            openHelper.writableDatabase
            close()
        }
    }
}