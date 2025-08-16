package com.example.upscmate.di

import com.example.upscmate.data.repository.syllabus.SubjectRepository
// import com.example.upscmate.data.repository.syllabus.SyllabusJsonManager // Removed
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import com.example.upscmate.domain.usecase.syllabus.UpdateTopicProgressUseCase
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusDataManager
// import com.example.upscmate.ui.viewmodel.syllabus.SyllabusProgressManager // Class is now empty, merged into SyllabusViewModel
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

    // Removed provideSyllabusTopicManager as SyllabusTopicManager likely uses @Inject constructor

    /*
    @Provides
    @Singleton
    fun provideSyllabusProgressManager(
        updateTopicProgressUseCase: UpdateTopicProgressUseCase,
        dataManager: SyllabusDataManager, // This was topicManager previously, then dataManager
        errorLogger: com.example.upscmate.analytics.ErrorLogger
    ): SyllabusProgressManager {
        // SyllabusProgressManager functionality has been merged into SyllabusViewModel.
        // This provider is no longer needed.
        // If SyllabusProgressManager were still a class, its constructor would need SyllabusTopicManager.
        // return SyllabusProgressManager(updateTopicProgressUseCase, topicManager, errorLogger)
        throw IllegalStateException("SyllabusProgressManager should not be provided via Hilt module anymore.")
    }
    */

    @Provides
    @Singleton
    fun provideSyllabusDataManager(
        subjectRepository: SubjectRepository,
        topicRepository: TopicRepository,
        topicMapper: TopicMapper,
        getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase
        // syllabusJsonManager: SyllabusJsonManager, // Removed
        // topicManager: SyllabusTopicManager // Removed, SyllabusDataManager doesn't need it directly
    ): SyllabusDataManager {
        return SyllabusDataManager(
            subjectRepository,
            topicRepository,
            topicMapper,
            getTopicsBySubjectUseCase
            // syllabusJsonManager, // Removed
            // topicManager // Removed
        )
    }
}
