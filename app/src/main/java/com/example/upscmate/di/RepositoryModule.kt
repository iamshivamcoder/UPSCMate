package com.example.upscmate.di

import android.content.Context
import android.content.SharedPreferences
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.remote.FirebaseQuestionRepository
import com.example.upscmate.data.repository.MockTestRepositoryImpl
import com.example.upscmate.data.repository.practice.IPracticeRepository
import com.example.upscmate.data.repository.practice.IQuestionRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.practice.QuestionRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.profile.UserPreferencesRepository
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.study.FlashcardRepositoryImpl
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.study.StudyStreakRepositoryImpl
import com.example.upscmate.data.repository.syllabus.MainsSubjectRepository
import com.example.upscmate.data.repository.syllabus.OptionalSubjectRepository
import com.example.upscmate.data.repository.syllabus.PreliminarySubjectRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepositoryImpl
import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager
import com.example.upscmate.data.repository.syllabus.TopicRepository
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
            topicDao: TopicDao,
            subjectDao: SubjectDao,
            userManager: com.example.upscmate.data.manager.UserManager
        ): StudyRepository = StudyRepository(studySessionDao, topicDao, subjectDao, userManager)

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
            preliminarySubjectRepository: PreliminarySubjectRepository,
            mainsSubjectRepository: MainsSubjectRepository,
            optionalSubjectRepository: OptionalSubjectRepository,
            syllabusJsonManager: SyllabusJsonManager,
            topicRepository: TopicRepository
        ): SubjectRepository = SubjectRepositoryImpl(
            subjectDao,
            preliminarySubjectRepository,
            mainsSubjectRepository,
            optionalSubjectRepository,
            syllabusJsonManager,
            topicRepository
        )

        @Provides
        @Singleton
        fun providePreliminarySubjectRepository(
            preliminarySubjectDao: PreliminarySubjectDao
        ): PreliminarySubjectRepository =
            PreliminarySubjectRepository(preliminarySubjectDao)
            
        @Provides
        @Singleton
        fun provideMainsSubjectRepository(
            mainsSubjectDao: MainsSubjectDao
        ): MainsSubjectRepository =
            MainsSubjectRepository(mainsSubjectDao)
            
        @Provides
        @Singleton
        fun provideOptionalSubjectRepository(
            optionalSubjectDao: OptionalSubjectDao
        ): OptionalSubjectRepository =
            OptionalSubjectRepository(optionalSubjectDao)
            
        @Provides
        @Singleton
        fun provideSyllabusJsonManager(
            syllabusJsonLoader: SyllabusJsonLoader,
            preliminarySubjectRepository: PreliminarySubjectRepository,
            mainsSubjectRepository: MainsSubjectRepository,
            optionalSubjectRepository: OptionalSubjectRepository,
            topicRepository: TopicRepository
        ): SyllabusJsonManager =
            SyllabusJsonManager(
                syllabusJsonLoader,
                preliminarySubjectRepository,
                mainsSubjectRepository,
                optionalSubjectRepository,
                topicRepository
            )

        @Provides
        @Singleton
        fun provideProfileRepository(
            profileDao: ProfileDao
        ): ProfileRepository = ProfileRepository(profileDao)

        @Provides
        @Singleton
        fun provideUserPreferencesRepository(
            userPreferencesDao: UserPreferencesDao,
            profileRepository: ProfileRepository,
            @Named("appPrefs") sharedPreferences: SharedPreferences
        ): UserPreferencesRepository {
           // Get FirebaseAuth from Android framework directly
           return UserPreferencesRepository(
               userPreferencesDao, 
               profileRepository, 
               sharedPreferences, 
               FirebaseAuth.getInstance()
           )
        }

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
        @Named("syllabusPrefs")
        fun provideSyllabusPreferences(@ApplicationContext context: Context): SharedPreferences {
            return context.getSharedPreferences("syllabus_preferences", Context.MODE_PRIVATE)
        }
    }
}