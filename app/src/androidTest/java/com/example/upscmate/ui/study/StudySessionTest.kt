package com.example.upscmate.ui.study

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.data.database.entity.study.FlashcardDifficulty
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.domain.model.study.Flashcard
import com.example.upscmate.util.FirebaseEmulatorRule
import com.google.common.truth.Truth.assertThat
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

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class StudySessionTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val firebaseEmulatorRule = FirebaseEmulatorRule()

    @Inject
    lateinit var flashcardRepository: FlashcardRepository

    @Inject
    lateinit var firestore: FirebaseFirestore

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testCreateAndSyncFlashcard() = runBlocking {
        val flashcard = Flashcard(id = 1, front = "Test Question", back = "Test Answer", topicId = 1, difficulty = FlashcardDifficulty.EASY, nextReviewDate = System.currentTimeMillis())
        flashcardRepository.create(flashcard)

        kotlinx.coroutines.delay(1000) // Allow time for sync to complete
        val docRef = firestore.collection("flashcards").document("1")
        val document = docRef.get().await()
        assertThat(document).isNotNull()
        assertThat(document.getString("front")).isEqualTo("Test Question")
    }
}
