package com.example.upscmate.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.DatabaseMigrations
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSectionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.RevisionScheduleDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.repository.syllabus.SubjectRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
        DatabaseMigrations.MIGRATION_5_6,
        DatabaseMigrations.MIGRATION_6_7,
        DatabaseMigrations.MIGRATION_7_8,
        DatabaseMigrations.MIGRATION_8_9,
        DatabaseMigrations.MIGRATION_9_10,
        DatabaseMigrations.MIGRATION_10_11,
        DatabaseMigrations.MIGRATION_11_12,
        DatabaseMigrations.MIGRATION_12_13,
        AppDatabase.MIGRATION_13_14,
        AppDatabase.MIGRATION_14_15,
        AppDatabase.MIGRATION_15_16,
        AppDatabase.MIGRATION_16_17,
        AppDatabase.MIGRATION_17_18,
        AppDatabase.MIGRATION_18_19
    )
    .fallbackToDestructiveMigration()
    .addCallback(object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Populate database in the background
            CoroutineScope(Dispatchers.IO).launch {
                val database = provideDatabase(context)
                val subjectRepository = SubjectRepositoryImpl(
                    database.subjectDao(),
                    database.preliminarySubjectDao(),
                    database.mainsSubjectDao(),
                    database.optionalSubjectDao()
                )
                subjectRepository.populateUPSCSyllabus()
            }
        }
    })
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

    @Provides
    @Singleton
    fun providePreliminarySubjectDao(database: AppDatabase): PreliminarySubjectDao =
        database.preliminarySubjectDao()

    @Provides
    @Singleton
    fun provideMainsSubjectDao(database: AppDatabase): MainsSubjectDao =
        database.mainsSubjectDao()

    @Provides
    @Singleton
    fun provideOptionalSubjectDao(database: AppDatabase): OptionalSubjectDao =
        database.optionalSubjectDao()

    @Provides
    @Singleton
    fun provideMainsSectionDao(database: AppDatabase): MainsSectionDao =
        database.mainsSectionDao()

    // Profile Module DAOs
    @Provides
    @Singleton
    fun provideProfileDao(database: AppDatabase): ProfileDao =
        database.profileDao()

    @Provides
    @Singleton
    fun provideRevisionScheduleDao(database: AppDatabase): RevisionScheduleDao =
        database.revisionScheduleDao()
    
    // This is now provided in the RepositoryModule
    /*
    @Provides
    @Singleton
    fun provideMockTestRepository(
        mockTestDao: com.example.upscmate.data.database.dao.mocktest.MockTestDao,
        mockTestMapper: MockTestMapper
    ): MockTestRepository = MockTestRepositoryImpl(mockTestDao, mockTestMapper)
    */
}