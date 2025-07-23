package com.example.upscmate.di

import com.example.upscmate.data.database.dao.study.TopicRevisionDao
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.repository.AuthRepository
import com.example.upscmate.data.repository.firestore.FirestoreRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.data.repository.syllabus.TopicRepositoryImpl
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetInProgressTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetStudiedTopicsUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicByIdUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsByPreparationTypeUseCase
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsCompletedUseCase
import com.example.upscmate.domain.usecase.syllabus.MarkTopicAsStudiedUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SyllabusModule {
    
    @Provides
    @Singleton
    fun provideTopicMapper(): TopicMapper = TopicMapper()
   
    @Provides
    @Singleton
    fun provideTopicRepository(
        topicDao: TopicDao,
        subjectDao: SubjectDao,
        preliminaryDao: PreliminarySubjectDao,
        mainsDao: MainsSubjectDao,
        optionalDao: OptionalSubjectDao,
        topicRevisionDao: TopicRevisionDao,
        firestoreRepository: FirestoreRepository,
        authRepository: AuthRepository
    ): TopicRepository = TopicRepositoryImpl(
        topicDao = topicDao,
        subjectDao = subjectDao,
        preliminaryDao = preliminaryDao,
        mainsDao = mainsDao,
        optionalDao = optionalDao,
        topicRevisionDao = topicRevisionDao,
        firestoreRepository = firestoreRepository,
        authRepository = authRepository
    )

    @Provides
    @Singleton
    fun provideGetTopicsByPreparationTypeUseCase(
        repository: TopicRepository,
        mapper: TopicMapper
    ): GetTopicsByPreparationTypeUseCase {
        return GetTopicsByPreparationTypeUseCase(repository, mapper)
    }

    @Provides
    @Singleton
    fun provideUpdateTopicProgressUseCase(
        repository: TopicRepository,
        errorLogger: com.example.upscmate.analytics.ErrorLogger
    ): UpdateTopicProgressUseCase {
        return UpdateTopicProgressUseCase(repository, errorLogger)
    }

    @Provides
    @Singleton
    fun provideGetTopicsBySubjectUseCase(
        repository: TopicRepository,
        mapper: TopicMapper
    ): GetTopicsBySubjectUseCase {
        return GetTopicsBySubjectUseCase(repository, mapper)
    }

    @Provides
    @Singleton
    fun provideGetTopicByIdUseCase(
        repository: TopicRepository,
        mapper: TopicMapper
    ): GetTopicByIdUseCase {
        return GetTopicByIdUseCase(repository, mapper)
    }

    @Provides
    @Singleton
    fun provideMarkTopicAsStudiedUseCase(
        repository: TopicRepository
    ): MarkTopicAsStudiedUseCase {
        return MarkTopicAsStudiedUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideMarkTopicAsCompletedUseCase(
        repository: TopicRepository
    ): MarkTopicAsCompletedUseCase {
        return MarkTopicAsCompletedUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetInProgressTopicsUseCase(
        repository: TopicRepository,
        mapper: TopicMapper
    ): GetInProgressTopicsUseCase {
        return GetInProgressTopicsUseCase(repository, mapper)
    }

    @Provides
    @Singleton
    fun provideGetStudiedTopicsUseCase(
        repository: TopicRepository,
        mapper: TopicMapper
    ): GetStudiedTopicsUseCase {
        return GetStudiedTopicsUseCase(repository, mapper)
    }
}
