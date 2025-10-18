package com.example.upscmate.data.database.dao.study

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.data.database.AppDatabase
import com.example.upscmate.data.database.dao.syllabus.SubjectDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.database.entity.study.StudySessionTopicCrossRef
import com.example.upscmate.data.database.entity.syllabus.SubjectEntity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.model.syllabus.SubjectType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class StudySessionDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var studySessionDao: StudySessionDao
    private lateinit var subjectDao: SubjectDao
    private lateinit var topicDao: TopicDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        studySessionDao = db.studySessionDao()
        subjectDao = db.subjectDao()
        topicDao = db.topicDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun insertAndGetSession() = runBlocking {
        // Create a test subject first
        val subject = SubjectEntity(
            name = "Test Subject",
            description = "Test Description",
            type = SubjectType.PRELIMINARY,
            iconUrl = null,
            orderIndex = 1
        )
        val subjectId = subjectDao.insertSubject(subject)

        // Create a test topic
        val topic = TopicEntity(
            id = 0, 
            name = "Test Topic",
            description = "Test Description",
            subjectId = subjectId,
            importance = 3,
            status = TopicStatus.NOT_STARTED
        )
        val topicId = topicDao.insertTopic(topic)

        // Create and insert a study session
        val session = StudySessionEntity(
            startTime = System.currentTimeMillis(),
            duration = 30 * 60 * 1000, // 30 minutes
            sessionType = SessionType.FOCUS,
            userId = 1L
        )
        val sessionId = studySessionDao.insertSession(session)

        // Create session-topic reference
        val sessionTopicRef = StudySessionTopicCrossRef(
            sessionId = sessionId,
            topicId = topicId
        )
        studySessionDao.insertSessionTopicRef(sessionTopicRef)

        // Verify session was inserted
        val recentSessions = studySessionDao.getRecentSessions(1, userId = 1L).first()
        assert(recentSessions.isNotEmpty())
        assert(recentSessions[0].sessionType == SessionType.FOCUS)
        assert(recentSessions[0].duration == 30 * 60 * 1000)

        // Verify session-topic relationship
        val sessionWithTopics = studySessionDao.getSessionWithTopics(sessionId).first()
        assert(sessionWithTopics.topics.isNotEmpty())
        assert(sessionWithTopics.topics[0].id == topicId)
    }

    @Test
    @Throws(Exception::class)
    fun testGetSessionsByDateRange() = runBlocking {
        val currentTime = System.currentTimeMillis()
        val oneDayMillis = 24 * 60 * 60 * 1000L

        // Insert sessions for different days
        val sessions = listOf(
            StudySessionEntity(
                startTime = currentTime - oneDayMillis * 2, // 2 days ago
                duration = 30 * 60 * 1000,
                sessionType = SessionType.FOCUS,
                userId = 1L
            ),
            StudySessionEntity(
                startTime = currentTime - oneDayMillis, // 1 day ago
                duration = 45 * 60 * 1000,
                sessionType = SessionType.FOCUS,
                userId = 1L
            ),
            StudySessionEntity(
                startTime = currentTime, // today
                duration = 60 * 60 * 1000,
                sessionType = SessionType.FOCUS,
                userId = 1L
            )
        )

        sessions.forEach { studySessionDao.insertSession(it) }

        // Test getting sessions for the last 2 days
        val recentSessions = studySessionDao.getSessionsBetweenDates(
            currentTime - oneDayMillis * 2,
            currentTime,
            userId = 1L
        ).first()

        assert(recentSessions.size == 3)
        assert(recentSessions.sumOf { it.duration } == (30 + 45 + 60) * 60 * 1000)
    }
}