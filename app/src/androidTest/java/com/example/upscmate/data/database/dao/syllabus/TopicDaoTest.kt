package com.example.upscmate.data.database.dao.syllabus

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.entity.syllabus.PreparationType
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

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
        type = SubjectType.PRELIMINARY,
        iconUrl = null,
        orderIndex = 1
    )

    private val testTopic = TopicEntity(
        id = 1,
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
        ).build()

        topicDao = database.topicDao()
        subjectDao = database.subjectDao()

        // Insert test data
        runBlocking {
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
        topicDao.updatePrelimsProgress(testTopic.id, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.id)
        assertEquals(progress, updatedTopic?.prelimsProgress)
        assertEquals(PreparationType.PRELIMS, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.prelimsRevisionCount)
    }

    @Test
    fun updateMainsProgress_updatesCorrectly() = runTest {
        // Given
        val progress = 0.7f

        // When
        topicDao.updateMainsProgress(testTopic.id, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.id)
        assertEquals(progress, updatedTopic?.mainsProgress)
        assertEquals(PreparationType.MAINS, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.mainsRevisionCount)
    }

    @Test
    fun updateBothProgress_updatesCorrectly() = runTest {
        // Given
        val progress = 0.8f

        // When
        topicDao.updateBothProgress(testTopic.id, progress)

        // Then
        val updatedTopic = topicDao.getTopicById(testTopic.id)
        assertEquals(progress, updatedTopic?.prelimsProgress)
        assertEquals(progress, updatedTopic?.mainsProgress)
        assertEquals(PreparationType.BOTH, updatedTopic?.lastStudiedFor)
        assertEquals(1, updatedTopic?.prelimsRevisionCount)
        assertEquals(1, updatedTopic?.mainsRevisionCount)
    }

    @Test
    fun getStudiedTopics_returnsOnlyStudiedTopics() = runTest {
        // Given
        val topic2 = testTopic.copy(id = 2)
        val topic3 = testTopic.copy(id = 3)
        runBlocking {
            topicDao.insertTopic(topic2)
            topicDao.insertTopic(topic3)
        }

        // When
        topicDao.updatePrelimsProgress(topic2.id, 0.5f)
        topicDao.updateMainsProgress(topic3.id, 0.7f)

        // Then
        val studiedTopics = topicDao.getStudiedTopics(testSubject.subjectId).first()
        assertEquals(2, studiedTopics.size)
        assertTrue(studiedTopics.any { it.id == topic2.id })
        assertTrue(studiedTopics.any { it.id == topic3.id })
    }

    @Test
    fun getStudiedTopicsByPreparationType_returnsCorrectTopics() = runTest {
        // Given
        val topic2 = testTopic.copy(id = 2)
        runBlocking { topicDao.insertTopic(topic2) }
        topicDao.updatePrelimsProgress(testTopic.id, 0.5f)
        topicDao.updateMainsProgress(topic2.id, 0.7f)

        // When
        val prelimsTopics = topicDao.getStudiedTopicsByPreparationType(
            testSubject.subjectId,
            PreparationType.PRELIMS
        ).first()
        val mainsTopics = topicDao.getStudiedTopicsByPreparationType(
            testSubject.subjectId,
            PreparationType.MAINS
        ).first()

        // Then
        assertEquals(1, prelimsTopics.size)
        assertEquals(testTopic.id, prelimsTopics[0].id)
        assertEquals(1, mainsTopics.size)
        assertEquals(topic2.id, mainsTopics[0].id)
    }
}