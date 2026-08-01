package com.example.upscmate.util

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import com.google.firebase.analytics.FirebaseAnalytics
import java.io.File
import java.io.FileOutputStream
import java.util.Date

/**
 * Utility class to recover data from the database
 */
import com.example.upscmate.util.AnalyticsManager

/**
 * Utility class to recover data from the database
 */
class DatabaseRecoveryUtil(
    private val context: Context,
    private val analyticsManager: AnalyticsManager? = null
) {
    
    private val TAG = "DatabaseRecoveryUtil"
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    
    /**
     * Check if the database file exists
     */
    fun databaseFileExists(): Boolean {
        val dbFile = context.getDatabasePath("upsc_mate.db")
        return dbFile.exists()
    }
    
    /**
     * Get information about the database file
     */
    fun getDatabaseInfo(): String {
        val dbFile = context.getDatabasePath("upsc_mate.db")
        if (!dbFile.exists()) {
            return "Database file does not exist"
        }
        
        return "Database file exists: ${dbFile.absolutePath}\n" +
               "Size: ${dbFile.length()} bytes\n" +
               "Last modified: ${Date(dbFile.lastModified())}"
    }
    
    /**
     * Attempt to recover mock test data from the database
     */
    suspend fun attemptMockTestDataRecovery(): RecoveryResult = withContext(Dispatchers.IO) {
        try {
            FirebaseAnalytics.getInstance(context).logEvent("database_recovery_attempt", null)
        } catch (e: Exception) {
            Timber.e(e, "Failed to log database recovery analytic event")
        }
        try {
            val dbFile = context.getDatabasePath("upsc_mate.db")
            if (!dbFile.exists()) {
                return@withContext RecoveryResult.Error("Database file does not exist")
            }
            
            val mockTestsData = mutableListOf<Map<String, Any?>>()
            val newMockTestsData = mutableListOf<Map<String, Any?>>()
            val questionsData = mutableListOf<Map<String, Any?>>()
            val attemptsData = mutableListOf<Map<String, Any?>>()
            
            val database = try {
                SQLiteDatabase.openDatabase(
                    dbFile.absolutePath,
                    null,
                    SQLiteDatabase.OPEN_READONLY
                )
            } catch (e: Exception) {
                Timber.e(e, "Failed to open database")
                return@withContext RecoveryResult.Error("Failed to open database: ${e.message}")
            }
            
            try {
                // Check if tables exist
                val tables = getTables(database)
                Timber.d("Found tables: $tables")
                
                // Try to read from original mock_tests table
                if (tables.contains("mock_tests")) {
                    val cursor = database.query(
                        "mock_tests",
                        null, null, null, null, null, null
                    )
                    
                    cursor?.use { c ->
                        if (c.moveToFirst()) {
                            do {
                                val mockTest = mutableMapOf<String, Any?>()
                                for (i in 0 until c.columnCount) {
                                    val columnName = c.getColumnName(i)
                                    when (c.getType(i)) {
                                        android.database.Cursor.FIELD_TYPE_STRING -> mockTest[columnName] = c.getString(i)
                                        android.database.Cursor.FIELD_TYPE_INTEGER -> mockTest[columnName] = c.getLong(i)
                                        android.database.Cursor.FIELD_TYPE_FLOAT -> mockTest[columnName] = c.getDouble(i)
                                        android.database.Cursor.FIELD_TYPE_BLOB -> mockTest[columnName] = "[BLOB]"
                                        android.database.Cursor.FIELD_TYPE_NULL -> mockTest[columnName] = null
                                    }
                                }
                                mockTestsData.add(mockTest)
                            } while (c.moveToNext())
                        }
                    }
                }
                
                // Try to read from new mock_tests_new table
                if (tables.contains("mock_tests_new")) {
                    val cursor = database.query(
                        "mock_tests_new",
                        null, null, null, null, null, null
                    )
                    
                    cursor?.use { c ->
                        if (c.moveToFirst()) {
                            do {
                                val mockTest = mutableMapOf<String, Any?>()
                                for (i in 0 until c.columnCount) {
                                    val columnName = c.getColumnName(i)
                                    when (c.getType(i)) {
                                        android.database.Cursor.FIELD_TYPE_STRING -> mockTest[columnName] = c.getString(i)
                                        android.database.Cursor.FIELD_TYPE_INTEGER -> mockTest[columnName] = c.getLong(i)
                                        android.database.Cursor.FIELD_TYPE_FLOAT -> mockTest[columnName] = c.getDouble(i)
                                        android.database.Cursor.FIELD_TYPE_BLOB -> mockTest[columnName] = "[BLOB]"
                                        android.database.Cursor.FIELD_TYPE_NULL -> mockTest[columnName] = null
                                    }
                                }
                                newMockTestsData.add(mockTest)
                            } while (c.moveToNext())
                        }
                    }
                }
                
                // Try to read from mock_test_questions table
                if (tables.contains("mock_test_questions")) {
                    val cursor = database.query(
                        "mock_test_questions",
                        null, null, null, null, null, null
                    )
                    
                    cursor?.use { c ->
                        if (c.moveToFirst()) {
                            do {
                                val questionData = mutableMapOf<String, Any?>()
                                for (i in 0 until c.columnCount) {
                                    val columnName = c.getColumnName(i)
                                    when (c.getType(i)) {
                                        android.database.Cursor.FIELD_TYPE_STRING -> questionData[columnName] = c.getString(i)
                                        android.database.Cursor.FIELD_TYPE_INTEGER -> questionData[columnName] = c.getLong(i)
                                        android.database.Cursor.FIELD_TYPE_FLOAT -> questionData[columnName] = c.getDouble(i)
                                        android.database.Cursor.FIELD_TYPE_BLOB -> questionData[columnName] = "[BLOB]"
                                        android.database.Cursor.FIELD_TYPE_NULL -> questionData[columnName] = null
                                    }
                                }
                                questionsData.add(questionData)
                            } while (c.moveToNext())
                        }
                    }
                }
                
                // Try to read from mock_test_attempts table
                if (tables.contains("mock_test_attempts")) {
                    val cursor = database.query(
                        "mock_test_attempts",
                        null, null, null, null, null, null
                    )
                    
                    cursor?.use { c ->
                        if (c.moveToFirst()) {
                            do {
                                val attemptData = mutableMapOf<String, Any?>()
                                for (i in 0 until c.columnCount) {
                                    val columnName = c.getColumnName(i)
                                    when (c.getType(i)) {
                                        android.database.Cursor.FIELD_TYPE_STRING -> attemptData[columnName] = c.getString(i)
                                        android.database.Cursor.FIELD_TYPE_INTEGER -> attemptData[columnName] = c.getLong(i)
                                        android.database.Cursor.FIELD_TYPE_FLOAT -> attemptData[columnName] = c.getDouble(i)
                                        android.database.Cursor.FIELD_TYPE_BLOB -> attemptData[columnName] = "[BLOB]"
                                        android.database.Cursor.FIELD_TYPE_NULL -> attemptData[columnName] = null
                                    }
                                }
                                attemptsData.add(attemptData)
                            } while (c.moveToNext())
                        }
                    }
                }
            } finally {
                database.close()
            }
            
            // Save the recovered data to files
            exportDataToJson("mock_tests.json", mockTestsData)
            exportDataToJson("mock_tests_new.json", newMockTestsData)
            exportDataToJson("mock_test_questions.json", questionsData)
            exportDataToJson("mock_test_attempts.json", attemptsData)
            
            val summary = """
                Data Recovery Summary:
                - Original Mock Tests: ${mockTestsData.size}
                - New Mock Tests: ${newMockTestsData.size}
                - Mock Test Questions: ${questionsData.size}
                - Mock Test Attempts: ${attemptsData.size}
                
                Data has been exported to the following files in the app's external files directory:
                - mock_tests.json
                - mock_tests_new.json
                - mock_test_questions.json
                - mock_test_attempts.json
            """.trimIndent()
            
            val result = RecoveryResult.Success(
                summary = summary,
                mockTests = mockTestsData,
                newMockTests = newMockTestsData,
                questions = questionsData,
                attempts = attemptsData
            )
            
            return@withContext result
        } catch (e: Exception) {
            Timber.e(e, "Error recovering data")
            analyticsManager?.logEvent("db_recovery_error", mapOf(
                "error_message" to (e.message ?: "Unknown error"),
                "database_name" to "upsc_mate.db"
            ))
            return@withContext RecoveryResult.Error("Error recovering data: ${e.message}")
        }
    }
    
    /**
     * Get all table names in the database
     */
    private fun getTables(database: SQLiteDatabase): List<String> {
        val tables = mutableListOf<String>()
        database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'android_%' AND name NOT LIKE 'room_%'",
                null
            ).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    tables.add(cursor.getString(0))
                } while (cursor.moveToNext())
            }
        }
        
        return tables
    }
    
    /**
     * Export data to a JSON file
     */
    private fun exportDataToJson(filename: String, data: List<Map<String, Any?>>) {
        try {
            val json = gson.toJson(data)
            val file = File(context.getExternalFilesDir(null), filename)
            FileOutputStream(file).use { output ->
                output.write(json.toByteArray())
            }
            Timber.d("Exported data to ${file.absolutePath}")
        } catch (e: Exception) {
            Timber.e(e, "Error exporting data to $filename")
        }
    }
    
    /**
     * Result class for the recovery operation
     */
    sealed class RecoveryResult {
        data class Success(
            val summary: String,
            val mockTests: List<Map<String, Any?>>,
            val newMockTests: List<Map<String, Any?>>,
            val questions: List<Map<String, Any?>>,
            val attempts: List<Map<String, Any?>>
        ) : RecoveryResult()
        
        data class Error(val message: String) : RecoveryResult()
    }
}