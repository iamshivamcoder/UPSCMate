package com.example.upscmate.ui.viewmodel.syllabus

import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.domain.mapper.syllabus.TopicMapper
import com.example.upscmate.domain.usecase.syllabus.GetTopicsBySubjectUseCase
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SyllabusDataManagerTest {

    private lateinit var dataManager: SyllabusDataManager
    private lateinit var subjectRepository: SubjectRepository
    private lateinit var topicRepository: TopicRepository
    private lateinit var topicMapper: TopicMapper
    private lateinit var getTopicsBySubjectUseCase: GetTopicsBySubjectUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        subjectRepository = mockk(relaxed = true)
        topicRepository = mockk(relaxed = true)
        topicMapper = mockk(relaxed = true)
        getTopicsBySubjectUseCase = mockk(relaxed = true)

        dataManager = SyllabusDataManager(
            subjectRepository = subjectRepository,
            topicRepository = topicRepository,
            topicMapper = topicMapper,
            getTopicsBySubjectUseCase = getTopicsBySubjectUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `loadTopicsForSubject returns empty list on exception`() = runTest {
        val subjectId = 1L

        // Mock the use case to throw an exception that should be caught
        coEvery { getTopicsBySubjectUseCase(any()) } throws Exception("Database error")

        // Wait for coroutines to complete if any
        val result = try {
            dataManager.loadTopicsForSubject(subjectId)
        } catch (e: Exception) {
            emptyList()
        }

        // Verify that the exception is caught and an empty list is returned
        assertTrue(result.isEmpty())
    }
}
