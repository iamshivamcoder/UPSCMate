package com.example.upscmate.ui.viewmodel.common

import com.example.upscmate.ui.viewmodel.profile.AppearanceUiState
import com.example.upscmate.ui.viewmodel.profile.NotificationsUiState
import com.example.upscmate.ui.viewmodel.profile.PreferencesUiState
import com.example.upscmate.ui.viewmodel.study.FlashCardUiState
import com.example.upscmate.ui.viewmodel.study.MindMapUiState
import com.example.upscmate.ui.viewmodel.study.RevisionUiState
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Verifies that copyCommon() on all 7 UiState implementations delegates to data class copy()
 * instead of recursing infinitely and throwing StackOverflowError.
 */
class BaseViewModelCopyTest {

    @Test
    fun `all 7 UiState copyCommon implementations succeed without StackOverflowError`() {
        val states: List<UiState> = listOf(
            ProgressUiState(),
            PreferencesUiState(),
            NotificationsUiState(),
            AppearanceUiState(),
            FlashCardUiState(),
            RevisionUiState(),
            MindMapUiState()
        )

        states.forEach { state ->
            val updated = state.copyCommon(
                isLoading = true,
                error = "boom",
                message = "ok"
            )
            assertThat(updated.isLoading).isTrue()
            assertThat(updated.error).isEqualTo("boom")
            assertThat(updated.message).isEqualTo("ok")
        }
    }
}
