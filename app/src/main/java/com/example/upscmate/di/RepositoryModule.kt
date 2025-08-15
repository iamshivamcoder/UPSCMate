package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
// import com.example.upscmate.data.database.dao.profile.ProfileDao // No longer providing ProfileDao directly here
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.remote.FirebaseQuestionRepository
import com.example.upscmate.data.repository.MockTestRepositoryImpl
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.practice.IPracticeRepository
import com.example.upscmate.data.repository.practice.IQuestionRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.practice.QuestionRepository
import com.example.upscmate.data.repository.profile.FirebaseProfileRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.study.FlashcardRepositoryImpl
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.study.StudyStreakRepositoryImpl
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepositoryImpl
import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager
import com.example.upscmate.domain.mapper.UserProfileMapper
import com.example.upscmate.domain.mapper.practice.MockTestMapper
import com.example.upscmate.domain.mapper.practice.QuestionMapper
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import com.example.upscmate.domain.repository.MockTestRepository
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
    fun bindMockTestRepository(impl: MockTestRepositoryImpl): MockTestRepository

    companion object {
        @Provides
        @Singleton
        fun provideStudyRepository(
            studySessionDao: StudySessionDao,
            userManager: com.example.upscmate.data.manager.UserManager
        ): StudyRepository = StudyRepository(studySessionDao, userManager)

        @Provides
        @Singleton
        fun provideFlashcardRepository(
            flashcardDao: FlashcardDao,
            mapper: FlashcardMapper
        ): FlashcardRepository = FlashcardRepositoryImpl(flashcardDao, mapper)

        @Provides
        @Singleton
        fun provideStudyStreakRepository(
            firestore: FirebaseFirestore,
            auth: FirebaseAuth
        ): StudyStreakRepository = StudyStreakRepositoryImpl(firestore, auth)

        @Provides
        @Singleton
        fun providePracticeRepository(
            questionDao: QuestionDao
        ): IPracticeRepository = PracticeRepository(questionDao)

        @Provides
        @Singleton
        fun provideSubjectRepository(
            subjectDao: SubjectDao,
            topicRepository: TopicRepository
        ): SubjectRepository = SubjectRepositoryImpl(
            subjectDao,
            topicRepository
        )

        @Provides
        @Singleton
        fun provideSyllabusJsonManager(
            syllabusJsonLoader: SyllabusJsonLoader,
            topicRepository: TopicRepository,
            subjectDao: SubjectDao
        ): SyllabusJsonManager =
            SyllabusJsonManager(
                syllabusJsonLoader,
                topicRepository,
                subjectDao
            )

        @Provides
        @Singleton
        fun provideProfileRepository(
            userProfileDao: UserProfileDao, // Correct: FirebaseProfileRepository needs UserProfileDao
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
            firestoreRepository: FirestoreRepository
        ): UserPreferencesRepository {
           return UserPreferencesRepository(
               userPreferencesDao,
               profileRepository,
               auth,
               firestoreRepository
           )
        }

        // Removed the incorrect provideProfileDao method
        // ProfileDao is provided by AppDatabase via DatabaseModule

        @Provides
        @Singleton
        fun provideMockTestMapper(): MockTestMapper = MockTestMapper()

        @Provides
        @Singleton
        fun provideQuestionRepository(
            questionDao: QuestionDao,
            firebaseQuestionRepository: FirebaseQuestionRepository,
            questionMapper: QuestionMapper
        ): IQuestionRepository = QuestionRepository(questionDao, firebaseQuestionRepository, questionMapper)

        @Provides
        @Singleton
        fun provideApplicationContext(@ApplicationContext context: Context): Context {
            return context
        }

        @Provides
        @Singleton
        @Named("syllabusPrefs")
        fun provideSyllabusPreferences(@ApplicationContext context: Context): SharedPreferences {
            return context.getSharedPreferences("syllabus_preferences", Context.MODE_PRIVATE)
        }
    }
}
