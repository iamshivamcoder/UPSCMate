package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.profile.FirebaseProfileRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.study.FlashcardRepositoryImpl
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.study.StudyStreakRepositoryImpl
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepositoryImpl
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.repository.StudyStreakRepository
import com.example.upscmate.util.syllabus.SyllabusJsonLoader
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    @Singleton
    fun bindStudyStreakRepository(impl: StudyStreakRepositoryImpl): StudyStreakRepository

    @Binds
    @Singleton
    fun bindFlashcardRepository(impl: FlashcardRepositoryImpl): FlashcardRepository

    companion object {
        @Provides
        @Singleton
        fun provideStudyRepository(
            studySessionDao: StudySessionDao,
            userManager: com.example.upscmate.data.manager.UserManager
        ): StudyRepository = StudyRepository(studySessionDao, userManager)

        @Provides
        @Singleton
        fun provideSubjectRepository(
            subjectDao: SubjectDao,
            topicDao: TopicDao,
            @ApplicationContext context: Context,
            syllabusJsonLoader: SyllabusJsonLoader
        ): SubjectRepository = SubjectRepositoryImpl(
            subjectDao,
            topicDao,
            context,
            syllabusJsonLoader
        )

        @Provides
        @Singleton
        fun provideProfileRepository(
            userProfileDao: UserProfileDao,
            userProfileMapper: UserProfileMapper,
            firebaseAuth: FirebaseAuth,
            firestore: FirebaseFirestore
        ): ProfileRepository = FirebaseProfileRepository(
            userProfileDao,
            userProfileMapper,
            firebaseAuth,
            firestore
        )

        @Provides
        @Singleton
        fun provideUserPreferencesRepository(
            userPreferencesDao: UserPreferencesDao,
            profileRepository: ProfileRepository,
            auth: FirebaseAuth,
            firestoreRepository: FirestoreRepository,
            @Named("appPrefs") appPrefs: SharedPreferences
        ): UserPreferencesRepository {
            return UserPreferencesRepository(
                userPreferencesDao,
                profileRepository,
                auth,
                firestoreRepository,
                appPrefs
            )
        }

        @Provides
        @Singleton
        @Named("syllabusPrefs")
        fun provideSyllabusPreferences(@ApplicationContext context: Context): SharedPreferences {
            return context.getSharedPreferences("syllabus_preferences", Context.MODE_PRIVATE)
        }
    }
}
