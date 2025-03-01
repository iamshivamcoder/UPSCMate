package com.example.upscmate.di

import android.content.Context
import androidx.room.Room
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.DatabaseMigrations
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.practice.MockTestDao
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
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    )
    .addMigrations(
        DatabaseMigrations.MIGRATION_2_3,
        DatabaseMigrations.MIGRATION_3_4,
        DatabaseMigrations.MIGRATION_4_5,
        DatabaseMigrations.MIGRATION_5_6
    )
    .fallbackToDestructiveMigration() // As a safety net if migration fails
    .build()

    // Study Module DAOs
    @Provides
    @Singleton
    fun provideStudySessionDao(database: AppDatabase): StudySessionDao =
        database.studySessionDao()

    @Provides
    @Singleton
    fun provideStudyProgressDao(database: AppDatabase): StudyProgressDao =
        database.studyProgressDao()

    // Practice Module DAOs
    @Provides
    @Singleton
    fun provideQuestionDao(database: AppDatabase): QuestionDao =
        database.questionDao()

    @Provides
    @Singleton
    fun provideMockTestDao(database: AppDatabase): MockTestDao =
        database.mockTestDao()

    // Syllabus Module DAOs
    @Provides
    @Singleton
    fun provideSubjectDao(database: AppDatabase): SubjectDao =
        database.subjectDao()

    @Provides
    @Singleton
    fun provideTopicDao(database: AppDatabase): TopicDao =
        database.topicDao()

    // Profile Module DAOs
    @Provides
    @Singleton
    fun provideProfileDao(database: AppDatabase): ProfileDao =
        database.profileDao()
}