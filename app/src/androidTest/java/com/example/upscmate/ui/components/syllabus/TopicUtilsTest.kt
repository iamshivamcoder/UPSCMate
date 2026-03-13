package com.example.upscmate.ui.components.syllabus

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.upscmate.domain.model.syllabus.Topic
import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.material3.Text
import androidx.compose.ui.test.onNodeWithText

@RunWith(AndroidJUnit4::class)
class TopicUtilsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun getTopicProgress_nullViewModel_returnsDefaultValue() {
        var result = -1f
        composeTestRule.setContent {
            result = TopicUtils.getTopicProgress(null, "Any Topic", 50f)
        }

        assertEquals(50f, result)
    }
}
