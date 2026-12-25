package com.example.upscmate.data.repository.study

import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.entity.study.SessionType
import com.example.upscmate.data.database.entity.study.StudySessionEntity
import com.example.upscmate.data.manager.UserManager
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class StudyRepositoryStreakTest {

    private val repo = StudyRepository(
        studySessionDao = mockk<StudySessionDao>(relaxed = true),
        userManager = mockk<UserManager>(relaxed = true)
    )

    private fun msDaysAgo(daysAgo: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return cal.timeInMillis
    }

    private fun session(startMs: Long) = StudySessionEntity(
        sessionId = startMs,
        userId = 1L,
        startTime = startMs,
        duration = 1_800_000,
        sessionType = SessionType.FOCUS
    )

    @Test
    fun `returns zero when last session is older than yesterday even if older streak existed`() {
        val sessions = listOf(
            session(msDaysAgo(10)),
            session(msDaysAgo(9)),
            session(msDaysAgo(8)),
            session(msDaysAgo(7))
        )
        assertEquals(0, repo.calculateStreak(sessions))
    }

    @Test
    fun `returns current active streak not historical max streak`() {
        val sessions = listOf(
            session(msDaysAgo(20)),
            session(msDaysAgo(19)),
            session(msDaysAgo(18)),
            session(msDaysAgo(17)),
            session(msDaysAgo(16)),
            session(msDaysAgo(2)),
            session(msDaysAgo(1)),
            session(msDaysAgo(0))
        )
        assertEquals(3, repo.calculateStreak(sessions))
    }

    @Test
    fun `streak stays active when last session was yesterday`() {
        val sessions = listOf(
            session(msDaysAgo(2)),
            session(msDaysAgo(1))
        )
        assertEquals(2, repo.calculateStreak(sessions))
    }
}
