package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import androidx.room.Room
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.dao.practice.MockTestDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.UserMappingDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.dao.study.StudyProgressDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSectionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.util.FirebaseAppCheckDebugHelper
import com.example.upscmate.util.FirebaseAppCheckManager
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Named
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [FirebaseModule::class, DatabaseModule::class, AppCheckModule::class, PreferencesModule::class]
)
object TestAppModule {

    @Provides
    @Singleton
    fun provideInMemoryDb(@ApplicationContext context: Context): AppDatabase {
        return Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    // Provide all DAOs for testing
    @Provides
    @Singleton
    fun provideQuestionDao(database: AppDatabase): QuestionDao = database.questionDao()

    @Provides
    @Singleton
    fun provideMockTestDao(database: AppDatabase): MockTestDao = database.mockTestDao()

    @Provides
    @Singleton
    fun provideSubjectDao(database: AppDatabase): SubjectDao = database.subjectDao()

    @Provides
    @Singleton
    fun provideTopicDao(database: AppDatabase): TopicDao = database.topicDao()

    @Provides
    @Singleton
    fun provideFlashcardDao(database: AppDatabase): FlashcardDao = database.flashcardDao()

    @Provides
    @Singleton
    fun provideStudySessionDao(database: AppDatabase): StudySessionDao = database.studySessionDao()

    @Provides
    @Singleton
    fun provideUserPreferencesDao(database: AppDatabase): UserPreferencesDao =
        database.userPreferencesDao()

    @Provides
    @Singleton
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao = database.userProfileDao()

    @Provides
    @Singleton
    fun provideUserMappingDao(database: AppDatabase): UserMappingDao = database.userMappingDao()

    @Provides
    @Singleton
    fun provideStudyProgressDao(database: AppDatabase): StudyProgressDao =
        database.studyProgressDao()

    @Provides
    @Singleton
    fun providePreliminarySubjectDao(database: AppDatabase): PreliminarySubjectDao =
        database.preliminarySubjectDao()

    @Provides
    @Singleton
    fun provideMainsSubjectDao(database: AppDatabase): MainsSubjectDao = database.mainsSubjectDao()

    @Provides
    @Singleton
    fun provideOptionalSubjectDao(database: AppDatabase): OptionalSubjectDao =
        database.optionalSubjectDao()

    @Provides
    @Singleton
    fun provideMainsSectionDao(database: AppDatabase): MainsSectionDao = database.mainsSectionDao()

    @Provides
    @Singleton
    fun provideTopicRevisionDao(database: AppDatabase): TopicRevisionDao =
        database.topicRevisionDao()

    // Firebase services for testing - provide mock implementations
    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore {
        // Return a new instance for testing
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        // Return a new instance for testing
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        // Return a new instance for testing
        return FirebaseStorage.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseAppCheck(): FirebaseAppCheck {
        // Return a new instance for testing
        return FirebaseAppCheck.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseAppCheckManager(
        firebaseAppCheck: FirebaseAppCheck
    ): FirebaseAppCheckManager {
        return FirebaseAppCheckManager(firebaseAppCheck)
    }

    @Provides
    @Singleton
    fun provideAppPreferences(@ApplicationContext context: Context): SharedPreferences {
        return PreferenceManager.getDefaultSharedPreferences(context)
    }

    @Provides
    @Singleton
    @Named("appPrefs")
    fun provideNamedAppPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("appPrefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    @Named("dataInitPrefs")
    fun provideDataInitPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("dataInitPrefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    fun provideFirebaseAppCheckDebugHelper(
        @Named("appPrefs") sharedPreferences: SharedPreferences
    ): FirebaseAppCheckDebugHelper {
        return FirebaseAppCheckDebugHelper(sharedPreferences)
    }
}
