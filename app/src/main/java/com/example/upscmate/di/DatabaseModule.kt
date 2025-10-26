package com.example.upscmate.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.dao.practice.MockTestDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.UserMappingDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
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
    .fallbackToDestructiveMigration() // Always rebuild database on schema changes
    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)  // Enable WAL mode for better performance
    .enableMultiInstanceInvalidation()  // Add multi-instance support
    .setQueryExecutor(Dispatchers.IO.asExecutor())
    .build()

    // Grouped DAOs for better organization and performance
    data class SyllabusDAOs(
        val subjectDao: SubjectDao,
        val topicDao: TopicDao,
        val preliminaryDao: PreliminarySubjectDao,
        val mainsDao: MainsSubjectDao,
        val optionalDao: OptionalSubjectDao,
        val mainsSectionDao: MainsSectionDao
    )

    @Provides
    @Singleton
    fun provideSyllabusDAOs(db: AppDatabase) = SyllabusDAOs(
        subjectDao = db.subjectDao(),
        topicDao = db.topicDao(),
        preliminaryDao = db.preliminarySubjectDao(),
        mainsDao = db.mainsSubjectDao(),
        optionalDao = db.optionalSubjectDao(),
        mainsSectionDao = db.mainsSectionDao()
    )

    // Study Module DAOs
    @Provides
    @Singleton
    fun provideStudySessionDao(database: AppDatabase): StudySessionDao =
        database.studySessionDao()

    @Provides
    @Singleton
    fun provideStudyProgressDao(database: AppDatabase): StudyProgressDao =
        database.studyProgressDao()

    // Flashcard Module DAOs
    @Provides
    @Singleton
    fun provideFlashcardDao(database: AppDatabase): FlashcardDao =
        database.flashcardDao()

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
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao =
        database.userProfileDao()

    @Provides
    @Singleton
    fun provideUserPreferencesDao(database: AppDatabase): UserPreferencesDao =
        database.userPreferencesDao()

    @Provides
    @Singleton
    fun provideRevisionScheduleDao(database: AppDatabase): RevisionScheduleDao =
        database.revisionScheduleDao()

    @Provides
    @Singleton
    fun provideTopicRevisionDao(database: AppDatabase): TopicRevisionDao =
        database.topicRevisionDao()

    @Provides
    @Singleton
    fun provideUserMappingDao(database: AppDatabase): UserMappingDao =
        database.userMappingDao()
}