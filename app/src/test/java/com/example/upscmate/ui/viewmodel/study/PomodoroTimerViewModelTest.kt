package com.example.upscmate.ui.viewmodel.study

import androidx.lifecycle.SavedStateHandle
import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PomodoroTimerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `pause and resume toggles state cleanly without exceeding total duration`() {
        val vm = PomodoroTimerViewModel(SavedStateHandle())
        vm.startTimer(durationMinutes = 1)
        assertTrue(vm.timerState.value.isRunning)
        assertFalse(vm.timerState.value.isPaused)

        vm.togglePause()
        assertTrue(vm.timerState.value.isPaused)

        vm.togglePause()
        assertFalse(vm.timerState.value.isPaused)
        assertTrue(vm.timerState.value.remainingSeconds in 0..60)

        vm.stopTimer()
        assertFalse(vm.timerState.value.isRunning)
    }
}
