package com.example.upscmate.ui.syllabus

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.MainActivity
import com.example.upscmate.data.database.entity.syllabus.TopicEntity
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SyllabusScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var topicRepository: TopicRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testSyllabusScreenDisplaysCorrectly() = runBlocking {
        val topic = TopicEntity(id = 1, name = "Test Topic", subjectId = 1)
        topicRepository.insertTopic(topic)

        composeTestRule.setContent {
            SyllabusScreen()
        }
        composeTestRule.onNodeWithText("Test Topic").assertExists()
    }
}
