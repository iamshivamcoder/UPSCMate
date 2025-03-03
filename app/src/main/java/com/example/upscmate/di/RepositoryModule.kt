package com.example.upscmate.di

import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.practice.QuestionDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.dao.profile.ProfileDao
import com.example.upscmate.data.database.dao.study.FlashcardDao
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.syllabus.SyllabusRepository
import com.example.upscmate.data.repository.profile.ProfileRepository
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.study.FlashcardRepositoryImpl
import com.example.upscmate.domain.mapper.study.FlashcardMapper
import com.example.upscmate.data.database.dao.mocktest.MockTestDao
import com.example.upscmate.data.database.dao.practice.MockTestDao as PracticeMockTestDao
import com.example.upscmate.data.remote.FirebaseQuestionRepository
import com.example.upscmate.domain.repository.MockTestRepository
import com.example.upscmate.data.repository.MockTestRepositoryImpl
import com.example.upscmate.data.repository.practice.QuestionRepository
import com.example.upscmate.domain.mapper.practice.QuestionMapper
import com.example.upscmate.data.mapper.mocktest.MockTestMapper
import com.example.upscmate.domain.mapper.practice.MockTestMapper as PracticeMockTestMapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideStudyRepository(
        studySessionDao: StudySessionDao,
        topicDao: TopicDao,
        subjectDao: SubjectDao
    ): StudyRepository = StudyRepository(studySessionDao, topicDao, subjectDao)

    @Provides
    @Singleton
    fun provideFlashcardRepository(
        flashcardDao: FlashcardDao,
        mapper: FlashcardMapper
    ): FlashcardRepository = FlashcardRepositoryImpl(flashcardDao, mapper)

    @Provides
    @Singleton
    fun providePracticeRepository(
        questionDao: QuestionDao
    ): PracticeRepository = PracticeRepository(questionDao)

    @Provides
    @Singleton
    fun provideSyllabusRepository(
        subjectDao: SubjectDao,
        topicDao: TopicDao
    ): SyllabusRepository = SyllabusRepository(subjectDao, topicDao)

    @Provides
    @Singleton
    fun provideProfileRepository(
        profileDao: ProfileDao
    ): ProfileRepository = ProfileRepository(profileDao)

    @Provides
    @Singleton
    fun provideMockTestMapper(): MockTestMapper = MockTestMapper()

    @Provides
    @Singleton
    fun provideMockTestRepository(
        mockTestDao: MockTestDao,
        mapper: MockTestMapper
    ): MockTestRepository = MockTestRepositoryImpl(mockTestDao, mapper)

    @Provides
    @Singleton
    fun providePracticeMockTestRepository(
        mockTestDao: PracticeMockTestDao
    ): com.example.upscmate.data.repository.practice.MockTestRepository = 
        com.example.upscmate.data.repository.practice.MockTestRepositoryImpl(mockTestDao)

    @Provides
    @Singleton
    fun provideQuestionRepository(
        questionDao: QuestionDao,
        firebaseQuestionRepository: FirebaseQuestionRepository,
        questionMapper: QuestionMapper
    ): QuestionRepository {
        return QuestionRepository(questionDao, firebaseQuestionRepository, questionMapper)
    }
}