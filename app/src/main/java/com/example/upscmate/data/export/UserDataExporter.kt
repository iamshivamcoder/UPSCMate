package com.example.upscmate.data.export

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.upscmate.data.database.dao.profile.UserMappingDao
import com.example.upscmate.data.database.dao.profile.UserPreferencesDao
import com.example.upscmate.data.database.dao.profile.UserProfileDao
import com.example.upscmate.data.database.dao.study.StudySessionDao
import com.example.upscmate.data.database.dao.syllabus.TopicDao
import com.example.upscmate.data.database.entity.syllabus.TopicStatus
import com.example.upscmate.data.preferences.LoginHistoryStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class ExportResult(
    val file: File,
    val contentUri: Uri,
    val sizeBytes: Long,
    val summary: String
)

/**
 * Generates a real JSON snapshot of the signed-in user's local data for sharing/saving.
 */
@Singleton
class UserDataExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userProfileDao: UserProfileDao,
    private val userPreferencesDao: UserPreferencesDao,
    private val userMappingDao: UserMappingDao,
    private val studySessionDao: StudySessionDao,
    private val topicDao: TopicDao,
    private val loginHistoryStore: LoginHistoryStore
) {
    suspend fun exportUserDataJson(userId: String): ExportResult = withContext(Dispatchers.IO) {
        val profile = userProfileDao.getProfileSuspend(userId)
        val prefs = userPreferencesDao.getPreferencesSuspend(userId)
        val localUserId = userMappingDao.getLocalUserId(userId)
        val sessions = if (localUserId != null) {
            studySessionDao.getSessionsBetweenDates(0L, System.currentTimeMillis() + 86_400_000L, localUserId)
                .firstOrNull().orEmpty()
        } else {
            emptyList()
        }

        val prelims = topicDao.getPrelimsTopics().firstOrNull().orEmpty()
        val mains = topicDao.getMainsTopics().firstOrNull().orEmpty()
        val optionals = topicDao.getOptionalTopics().firstOrNull().orEmpty()
        val allTopics = (prelims + mains + optionals).distinctBy { it.id }
        val completedTopics = allTopics.filter { it.status == TopicStatus.COMPLETED }
        val inProgressTopics = allTopics.filter { it.status == TopicStatus.IN_PROGRESS || it.status == TopicStatus.STUDIED }
        val flaggedTopics = allTopics.filter { it.isFlagged }
        val loginHistory = loginHistoryStore.getLoginHistory(userId)

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date()))
            put("profile", JSONObject().apply {
                put("userId", userId)
                put("displayName", profile?.displayName ?: JSONObject.NULL)
                put("email", profile?.email ?: JSONObject.NULL)
                put("examType", profile?.examType ?: JSONObject.NULL)
                put("targetYear", profile?.targetYear ?: JSONObject.NULL)
                put("attemptNumber", profile?.attemptNumber ?: JSONObject.NULL)
                put("optionalSubject", profile?.optionalSubject ?: JSONObject.NULL)
                put("preparationStage", profile?.preparationStage ?: JSONObject.NULL)
                put("dailyGoalMinutes", profile?.dailyGoalMinutes ?: 120)
                put("weeklyGoalHours", profile?.weeklyGoalHours ?: 14)
                put("streakDays", profile?.streakDays ?: 0)
                put("totalStudyHours", profile?.totalStudyHours ?: 0)
                put("questionsAttempted", profile?.questionsAttempted ?: 0)
                put("testsCompleted", profile?.testsCompleted ?: 0)
            })
            put("preferences", JSONObject().apply {
                put("theme", prefs?.theme ?: "system")
                put("language", prefs?.language ?: "en")
                put("notificationsEnabled", prefs?.notificationsEnabled ?: true)
                put("studyGoalHoursPerDay", prefs?.studyGoalHoursPerDay ?: 2.0)
                put("fontSize", prefs?.fontSize ?: "medium")
            })
            put("syllabusProgress", JSONObject().apply {
                put("totalTopics", allTopics.size)
                put("completedCount", completedTopics.size)
                put("inProgressCount", inProgressTopics.size)
                put("bookmarkedCount", flaggedTopics.size)
                put("completedTopics", JSONArray().apply {
                    completedTopics.forEach { topic ->
                        put(JSONObject().apply {
                            put("id", topic.id)
                            put("subjectId", topic.subjectId)
                            put("name", topic.name)
                        })
                    }
                })
                put("bookmarkedTopics", JSONArray().apply {
                    flaggedTopics.forEach { topic ->
                        put(JSONObject().apply {
                            put("id", topic.id)
                            put("subjectId", topic.subjectId)
                            put("name", topic.name)
                        })
                    }
                })
            })
            put("studySessions", JSONArray().apply {
                sessions.forEach { s ->
                    put(JSONObject().apply {
                        put("sessionId", s.sessionId)
                        put("sessionType", s.sessionType)
                        put("startTime", s.startTime)
                        put("endTime", s.endTime ?: JSONObject.NULL)
                        put("duration", s.duration)
                    })
                }
            })
            put("loginHistory", JSONArray().apply {
                loginHistory.forEach { entry ->
                    put(JSONObject().apply {
                        put("timestamp", entry.timestamp)
                        put("deviceModel", entry.deviceModel)
                        put("osVersion", entry.osVersion)
                        put("method", entry.method)
                    })
                }
            })
        }

        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(exportsDir, "upscmate_export_$stamp.json")
        file.writeText(root.toString(2))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val summary = "${completedTopics.size}/${allTopics.size} topics completed, ${sessions.size} study sessions, ${loginHistory.size} login events"
        ExportResult(
            file = file,
            contentUri = uri,
            sizeBytes = file.length(),
            summary = summary
        )
    }
}
