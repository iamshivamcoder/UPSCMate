package com.example.upscmate.ui.syllabus

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.util.FirebaseEmulatorRule
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject
import com.google.common.truth.Truth.assertThat

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SyllabusTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val firebaseEmulatorRule = FirebaseEmulatorRule()

    @Inject
    lateinit var topicRepository: TopicRepository

    @Inject
    lateinit var firestore: FirebaseFirestore

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testCreateAndSyncSyllabus() = runBlocking {
        val topic = TopicEntity(id = 1, name = "Test Topic", subjectId = 1)
        topicRepository.insertTopic(topic)

        // Assuming repository call triggers a sync to firestore
        val docRef = firestore.collection("topics").document("1")
        val document = docRef.get().await()
        assertThat(document).isNotNull()
        assertThat(document.getString("name")).isEqualTo("Test Topic")
    }

    @Test
    fun testUpdateAndSyncSyllabus() = runBlocking {
        val topic = TopicEntity(id = 1, name = "Test Topic", subjectId = 1)
        topicRepository.insertTopic(topic)

        val updatedTopic = topic.copy(name = "Updated Topic")
        topicRepository.updateTopic(updatedTopic)

        // Assuming repository call triggers a sync to firestore
        val docRef = firestore.collection("topics").document("1")
        val document = docRef.get().await()
        assertThat(document).isNotNull()
        assertThat(document.getString("name")).isEqualTo("Updated Topic")
    }
}
