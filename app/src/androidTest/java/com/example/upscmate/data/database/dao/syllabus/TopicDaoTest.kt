package com.example.upscmate.data.database.dao.syllabus

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

class TopicDaoTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: AppDatabase
    private lateinit var topicDao: TopicDao
    private lateinit var subjectDao: SubjectDao

    private val testSubject = SubjectEntity(
        subjectId = 1,
        name = "Test Subject",
        description = "Test Description",
        iconUrl = null,
        orderIndex = 1
    )

    private val testTopic = TopicEntity(
        topicId = 1,
        subjectId = 1,
        name = "Test Topic",
        description = "Test Description",
        importance = 5
    )

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()

        topicDao = database.topicDao()
        subjectDao = database.subjectDao()

        // Insert test data
        runTest {
            subjectDao.insertSubject(testSubject)
            topicDao.insertTopic(testTopic)
        }
    }

    @After
    fun cleanup() {
        database.close()
    }

    @Test
    fun updatePrelimsProgress_updatesCorrectly() = runTest {
        // Given
        val progress = 0.5f

        // When
        topicDao.updatePrelimsProgress(testTopic.topicId, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.topicId)
        assertEquals(progress, updatedTopic?.prelimsProgress)
        assertEquals(PreparationType.PRELIMS, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.prelimsRevisionCount)
    }

    @Test
    fun updateMainsProgress_updatesCorrectly() = runTest {
        // Given
        val progress = 0.7f

        // When
        topicDao.updateMainsProgress(testTopic.topicId, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.topicId)
        assertEquals(progress, updatedTopic?.mainsProgress)
        assertEquals(PreparationType.MAINS, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.mainsRevisionCount)
    }

    @Test
    fun updateBothProgress_updatesCorrectly() = runTest {
        // Given
        val progress = 0.8f

        // When
        topicDao.updateBothProgress(testTopic.topicId, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.topicId)
        assertEquals(progress, updatedTopic?.prelimsProgress)
        assertEquals(progress, updatedTopic?.mainsProgress)
        assertEquals(PreparationType.BOTH, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.prelimsRevisionCount)
        assertEquals(1, updatedTopic?.mainsRevisionCount)
    }

    @Test
    fun getStudiedTopics_returnsOnlyStudiedTopics() = runTest {
        // Given
        val topic2 = testTopic.copy(topicId = 2)
        val topic3 = testTopic.copy(topicId = 3)
        topicDao.insertTopic(topic2)
        topicDao.insertTopic(topic3)

        // When
        topicDao.updatePrelimsProgress(topic2.topicId, 0.5f)
        topicDao.updateMainsProgress(topic3.topicId, 0.7f)

        // Then
        val studiedTopics = topicDao.getStudiedTopics(testSubject.subjectId).first()
        assertEquals(2, studiedTopics.size)
        assertTrue(studiedTopics.any { it.topicId == topic2.topicId })
        assertTrue(studiedTopics.any { it.topicId == topic3.topicId })
    }

    @Test
    fun getTopicsByPreparationType_returnsCorrectTopics() = runTest {
        // Given
        val topic2 = testTopic.copy(topicId = 2)
        topicDao.insertTopic(topic2)
        topicDao.updatePrelimsProgress(testTopic.topicId, 0.5f)
        topicDao.updateMainsProgress(topic2.topicId, 0.7f)

        // When
        val prelimsTopics = topicDao.getTopicsByPreparationType(
            testSubject.subjectId,
            PreparationType.PRELIMS
        ).first()
        val mainsTopics = topicDao.getTopicsByPreparationType(
            testSubject.subjectId,
            PreparationType.MAINS
        ).first()

        // Then
        assertEquals(1, prelimsTopics.size)
        assertEquals(testTopic.topicId, prelimsTopics[0].topicId)
        assertEquals(1, mainsTopics.size)
        assertEquals(topic2.topicId, mainsTopics[0].topicId)
    }
}