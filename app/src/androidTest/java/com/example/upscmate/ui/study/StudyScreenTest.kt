package com.example.upscmate.ui.study

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.MainActivity
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.ui.screens.study.StudyScreen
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
class StudyScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var flashcardRepository: FlashcardRepository

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testStudyScreenDisplaysCorrectly() = runBlocking {
        val flashcard = Flashcard(id = 1, question = "Test Question", answer = "Test Answer", subjectId = 1, topicId = 1, difficulty = FlashcardDifficulty.EASY)
        flashcardRepository.create(flashcard)

        composeTestRule.setContent {
            StudyScreen()
        }
        composeTestRule.onNodeWithText("Test Question").assertExists()
    }
}
