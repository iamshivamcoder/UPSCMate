package com.example.upscmate.ui.viewmodel.profile

import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.model.Result
import com.example.upscmate.data.repository.practice.PracticeRepository
import com.example.upscmate.data.repository.study.FlashcardRepository
import com.example.upscmate.data.repository.study.StudyRepository
import com.example.upscmate.data.repository.syllabus.SubjectRepository
import com.example.upscmate.data.repository.syllabus.TopicRepository
import com.example.upscmate.ui.viewmodel.common.BaseViewModelTest
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Calendar

class AnalyticsMathTest : BaseViewModelTest() {

    private fun createViewModel(): AnalyticsViewModel {
        val studyRepo = mockk<StudyRepository>(relaxed = true)
        every { studyRepo.getSessionsBetweenDates(any(), any()) } returns flowOf(Result.Success(emptyList()))
        every { studyRepo.getStudyPatternStats(any(), any()) } returns flowOf(Result.Loading)
        every { studyRepo.getRecentSessions(any()) } returns flowOf(Result.Success(emptyList()))

        val practiceRepo = mockk<PracticeRepository>(relaxed = true)
        val topicRepo = mockk<TopicRepository>(relaxed = true)
        every { topicRepo.getInProgressTopics(any()) } returns flowOf(emptyList())
        val subjectRepo = mockk<SubjectRepository>(relaxed = true)
        every { subjectRepo.getAllSubjects() } returns flowOf(emptyList())
        val flashcardRepo = mockk<FlashcardRepository>(relaxed = true)
        every { flashcardRepo.getAll() } returns flowOf(emptyList())

        return AnalyticsViewModel(studyRepo, practiceRepo, topicRepo, subjectRepo, flashcardRepo)
    }

    @Test
    fun `durationToHours converts milliseconds without 1000x inflation`() {
        val oneHourMs = 3_600_000
        assertThat(AnalyticsViewModel.durationToHours(oneHourMs)).isWithin(0.001f).of(1.0f)
        // Legacy minute value <= 10_000
        assertThat(AnalyticsViewModel.durationToHours(90)).isWithin(0.001f).of(1.5f)
        assertThat(AnalyticsViewModel.durationToHours(0)).isEqualTo(0f)
    }

    @Test
    fun `weekly chart has 7 unique day labels and does not collide Tue-Thu or Sat-Sun`() {
        val vm = createViewModel()
        val calTue = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 22, 10, 0) }
        val calThu = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24, 10, 0) }
        val sessions = listOf(
            StudySessionEntity(userId = 1L, startTime = calTue.timeInMillis, duration = 3_600_000, sessionType = SessionType.FOCUS),
            StudySessionEntity(userId = 1L, startTime = calThu.timeInMillis, duration = 7_200_000, sessionType = SessionType.FOCUS)
        )

        val stats = vm.buildDailyStatsFromSessions(sessions, TimePeriod.WEEK)

        assertThat(stats.keys).containsExactly("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").inOrder()
        assertThat(stats["Tue"]).isWithin(0.001f).of(1.0f)
        assertThat(stats["Thu"]).isWithin(0.001f).of(2.0f)
    }

    @Test
    fun `yearly chart has 12 unique month labels`() {
        val vm = createViewModel()
        val jan = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 15, 9, 0) }
        val jun = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 15, 9, 0) }
        val sessions = listOf(
            StudySessionEntity(userId = 1L, startTime = jan.timeInMillis, duration = 3_600_000, sessionType = SessionType.FOCUS),
            StudySessionEntity(userId = 1L, startTime = jun.timeInMillis, duration = 1_800_000, sessionType = SessionType.FOCUS)
        )

        val stats = vm.buildDailyStatsFromSessions(sessions, TimePeriod.YEAR)

        assertThat(stats.keys).containsExactly(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        ).inOrder()
        assertThat(stats["Jan"]).isWithin(0.001f).of(1.0f)
        assertThat(stats["Jun"]).isWithin(0.001f).of(0.5f)
    }
}
