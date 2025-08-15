package com.example.upscmate.di

import com.example.upscmate.data.database.dao.study.TopicRevisionDao // Keep if TopicRepositoryImpl *actually* needs it and it was a mistake in the pasted constructor
import com.example.upscmate.data.database.dao.syllabus.MainsSubjectDao // Keep if TopicRepositoryImpl *actually* needs it
import com.example.upscmate.data.database.dao.syllabus.OptionalSubjectDao // Keep if TopicRepositoryImpl *actually* needs it
import com.example.upscmate.data.database.dao.syllabus.PreliminarySubjectDao // Keep if TopicRepositoryImpl *actually* needs it
import com.example.upscmate.data.database.dao.syllabus.SubjectDao // Keep if TopicRepositoryImpl *actually* needs it
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.repository.AuthRepository // Keep if TopicRepositoryImpl *actually* needs it
import com.example.upscmate.data.repository.firestore.FirestoreRepository // Keep if TopicRepositoryImpl *actually* needs it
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
        topicDao: TopicDao
        // Removed other parameters as TopicRepositoryImpl only takes topicDao based on pasted constructor
        // If TopicRepositoryImpl from the actual file needs more, add them back here
        // and ensure its constructor matches.
    ): TopicRepository = TopicRepositoryImpl(
        topicDao = topicDao
        // Pass only topicDao, or update if TopicRepositoryImpl's actual constructor is different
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
