package com.example.upscmate.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.data.database.dao.study.*
import com.example.upscmate.data.database.entity.study.*
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: AppDatabase
    private lateinit var noteDao: NoteDao
    private lateinit var resourceDao: ResourceDao
    private lateinit var mindMapDao: MindMapDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        noteDao = db.noteDao()
        resourceDao = db.resourceDao()
        mindMapDao = db.mindMapDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    fun testNoteCreationAndRetrieval() = runTest {
        // First create a topic
        val topic = TopicEntity(
            topicId = 1,
            subjectId = 1,
            name = "Test Topic",
            description = "Test Description",
            importance = 1,
            status = TopicStatus.NOT_STARTED,
            lastStudied = null,
            revisionCount = 0
        )
        db.topicDao().insertTopic(topic)

        // Create and insert a note
        val note = NoteEntity(
            title = "Test Note",
            content = "Test Content",
            topicId = topic.topicId
        )
        val noteId = noteDao.insertNote(note)

        // Retrieve the note
        val retrievedNote = noteDao.getNoteById(noteId).first()
        assertNotNull(retrievedNote)
        assertEquals("Test Note", retrievedNote?.title)
        assertEquals("Test Content", retrievedNote?.content)
    }

    @Test
    fun testResourceCreationAndRetrieval() = runTest {
        // First create a topic
        val topic = TopicEntity(
            topicId = 1,
            subjectId = 1,
            name = "Test Topic",
            description = "Test Description",
            importance = 1,
            status = TopicStatus.NOT_STARTED,
            lastStudied = null,
            revisionCount = 0
        )
        db.topicDao().insertTopic(topic)

        // Create and insert a resource
        val resource = ResourceEntity(
            title = "Test Resource",
            type = ResourceType.PDF,
            topicId = topic.topicId
        )
        val resourceId = resourceDao.insertResource(resource)

        // Retrieve the resource
        val retrievedResource = resourceDao.getResourceById(resourceId).first()
        assertNotNull(retrievedResource)
        assertEquals("Test Resource", retrievedResource?.title)
        assertEquals(ResourceType.PDF, retrievedResource?.type)
    }

    @Test
    fun testMindMapCreationAndRetrieval() = runTest {
        // First create a topic
        val topic = TopicEntity(
            topicId = 1,
            subjectId = 1,
            name = "Test Topic",
            description = "Test Description",
            importance = 1,
            status = TopicStatus.NOT_STARTED,
            lastStudied = null,
            revisionCount = 0
        )
        db.topicDao().insertTopic(topic)

        // Create and insert a mind map
        val mindMap = MindMapEntity(
            title = "Test Mind Map",
            description = "Test Description",
            topicId = topic.topicId,
            nodes = listOf(
                MindMapNode(
                    id = "1",
                    parentId = null,
                    text = "Root Node"
                ),
                MindMapNode(
                    id = "2",
                    parentId = "1",
                    text = "Child Node"
                )
            )
        )
        val mindMapId = mindMapDao.insertMindMap(mindMap)

        // Retrieve the mind map
        val retrievedMindMap = mindMapDao.getMindMapById(mindMapId).first()
        assertNotNull(retrievedMindMap)
        assertEquals("Test Mind Map", retrievedMindMap?.title)
        assertEquals(2, retrievedMindMap?.nodes?.size)
    }

    @Test
    fun testCascadeDelete() = runTest {
        // First create a topic
        val topic = TopicEntity(
            topicId = 1,
            subjectId = 1,
            name = "Test Topic",
            description = "Test Description",
            importance = 1,
            status = TopicStatus.NOT_STARTED,
            lastStudied = null,
            revisionCount = 0
        )
        db.topicDao().insertTopic(topic)

        // Create and insert entities
        val note = NoteEntity(
            title = "Test Note",
            content = "Test Content",
            topicId = topic.topicId
        )
        noteDao.insertNote(note)

        val resource = ResourceEntity(
            title = "Test Resource",
            type = ResourceType.PDF,
            topicId = topic.topicId
        )
        resourceDao.insertResource(resource)

        // Delete the topic
        db.topicDao().deleteTopic(topic)

        // Verify cascade delete
        assertTrue(noteDao.getAllNotes().first().isEmpty())
        assertTrue(resourceDao.getAllResources().first().isEmpty())
    }

    @Test
    fun testTypeConverters() = runTest {
        // First create a topic
        val topic = TopicEntity(
            topicId = 1,
            subjectId = 1,
            name = "Test Topic",
            description = "Test Description",
            importance = 1,
            status = TopicStatus.NOT_STARTED,
            lastStudied = null,
            revisionCount = 0
        )
        db.topicDao().insertTopic(topic)

        // Test List<String> conversion
        val note = NoteEntity(
            title = "Test Note",
            content = "Test Content",
            topicId = topic.topicId,
            tags = listOf("tag1", "tag2", "tag3")
        )
        val noteId = noteDao.insertNote(note)
        val retrievedNote = noteDao.getNoteById(noteId).first()
        assertEquals(3, retrievedNote?.tags?.size)
        assertEquals("tag1", retrievedNote?.tags?.get(0))

        // Test enum conversion
        val resource = ResourceEntity(
            title = "Test Resource",
            type = ResourceType.PDF,
            topicId = topic.topicId,
            downloadStatus = DownloadStatus.NOT_DOWNLOADED
        )
        val resourceId = resourceDao.insertResource(resource)
        val retrievedResource = resourceDao.getResourceById(resourceId).first()
        assertEquals(ResourceType.PDF, retrievedResource?.type)
        assertEquals(DownloadStatus.NOT_DOWNLOADED, retrievedResource?.downloadStatus)
    }
}