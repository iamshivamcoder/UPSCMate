package com.example.upscmate.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate7To8() {
        // Create version 7 of the database
        helper.createDatabase(TEST_DB, 7).apply {
            // Add some data to version 7 if needed
            close()
        }

        // Migrate to version 8
        helper.runMigrationsAndValidate(
            TEST_DB,
            8,
            true,
            DatabaseMigrations.MIGRATION_7_8
        )

        // Open the migrated database and verify the new tables
        Room.databaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java,
            TEST_DB
        ).addMigrations(DatabaseMigrations.MIGRATION_7_8)
            .build()
            .apply {
                openHelper.writableDatabase
                close()
            }
    }
}