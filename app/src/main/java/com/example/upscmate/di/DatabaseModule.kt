package com.example.upscmate.di

import android.content.Context
import androidx.room.Room
import com.example.upscmate.data.dao.ProfileDao
import com.example.upscmate.data.dao.StudyDao
import com.example.upscmate.data.dao.SyllabusDao
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.utils.DatabaseCleaner
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .fallbackToDestructiveMigration() // This will clear database if schema changes
        // Add this back when you have initial data prepared
        // .createFromAsset("database/initial.db")
        .addCallback(object : androidx.room.RoomDatabase.Callback() {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onCreate(db)
                DatabaseCleaner.onDatabaseCreate(db)
            }
        })
        .build()
    }

    @Provides
    fun provideProfileDao(database: AppDatabase): ProfileDao {
        return database.profileDao()
    }

    @Provides
    fun provideStudyDao(database: AppDatabase): StudyDao {
        return database.studyDao()
    }

    @Provides
    fun provideSyllabusDao(database: AppDatabase): SyllabusDao {
        return database.syllabusDao()
    }
}
