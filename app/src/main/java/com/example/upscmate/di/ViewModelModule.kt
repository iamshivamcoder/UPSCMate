package com.example.upscmate.di

import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusDataManager
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusProgressManager
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusTopicManager
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusUiStateManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ViewModelModule {
    
    @Provides
    @Singleton
    fun provideSyllabusUiStateManager(): SyllabusUiStateManager {
        return SyllabusUiStateManager()
    }
    
    @Provides
    @Singleton
    fun provideSyllabusTopicManager(
        topicMapper: TopicMapper,
        topicRepository: TopicRepository
    ): SyllabusTopicManager {
        return SyllabusTopicManager(topicMapper, topicRepository)
    }
    
    @Provides
    @Singleton
    fun provideSyllabusProgressManager(
        updateTopicProgressUseCase: UpdateTopicProgressUseCase,
        topicManager: SyllabusTopicManager,
        errorLogger: com.example.upscmate.analytics.ErrorLogger
    ): SyllabusProgressManager {
        return SyllabusProgressManager(updateTopicProgressUseCase, topicManager, errorLogger)
    }
    
    @Provides
    @Singleton
    fun provideSyllabusDataManager(
        subjectRepository: SubjectRepository,
        topicRepository: TopicRepository,
        topicMapper: TopicMapper,
        getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase,
        syllabusJsonManager: SyllabusJsonManager,
        topicManager: SyllabusTopicManager
    ): SyllabusDataManager {
        return SyllabusDataManager(
            subjectRepository,
            topicRepository,
            topicMapper,
            getTopicsBySubjectUseCase,
            syllabusJsonManager,
            topicManager
        )
    }
}