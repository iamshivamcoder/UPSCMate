package com.example.upscmate.data.preferences

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

data class LoginHistoryEntry(
    val timestamp: Long,
    val deviceModel: String,
    val osVersion: String,
    val method: String,
    val location: String = "This device"
)

/**
 * Persists real sign-in events locally per user instead of hardcoded sample entries.
 */
@Singleton
class LoginHistoryStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _updates = MutableStateFlow(0)
    val updates: StateFlow<Int> = _updates.asStateFlow()

    fun recordLogin(
        userId: String,
        method: String = "Email & Password",
        timestamp: Long = System.currentTimeMillis()
    ) {
        if (userId.isBlank()) return
        try {
            val deviceModel = buildString {
                val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
                val model = Build.MODEL?.trim().orEmpty()
                if (model.startsWith(manufacturer, ignoreCase = true) || manufacturer.isBlank()) {
                    append(model.ifBlank { "Android Device" })
                } else {
                    append(manufacturer.replaceFirstChar { it.uppercase() })
                    append(" ")
                    append(model)
                }
            }
            val osVersion = "Android ${Build.VERSION.RELEASE ?: "Unknown"}"
            val current = getLoginHistory(userId).toMutableList()
            current.add(
                0,
                LoginHistoryEntry(
                    timestamp = timestamp,
                    deviceModel = deviceModel,
                    osVersion = osVersion,
                    method = method
                )
            )
            val trimmed = current.take(MAX_ENTRIES)
            saveList(userId, trimmed)
            _updates.value = _updates.value + 1
        } catch (e: Exception) {
            Timber.e(e, "Failed to record login history event")
        }
    }

    fun getLoginHistory(userId: String): List<LoginHistoryEntry> {
        if (userId.isBlank()) return emptyList()
        val raw = prefs.getString(keyFor(userId), null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        LoginHistoryEntry(
                            timestamp = obj.optLong("timestamp", 0L),
                            deviceModel = obj.optString("deviceModel", "Android Device"),
                            osVersion = obj.optString("osVersion", "Android"),
                            method = obj.optString("method", "Email & Password"),
                            location = obj.optString("location", "This device")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to parse login history")
            emptyList()
        }
    }

    fun clearForUser(userId: String) {
        if (userId.isBlank()) return
        prefs.edit().remove(keyFor(userId)).apply()
        _updates.value = _updates.value + 1
    }

    private fun saveList(userId: String, entries: List<LoginHistoryEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("timestamp", entry.timestamp)
                    put("deviceModel", entry.deviceModel)
                    put("osVersion", entry.osVersion)
                    put("method", entry.method)
                    put("location", entry.location)
                }
            )
        }
        prefs.edit().putString(keyFor(userId), array.toString()).apply()
    }

    private fun keyFor(userId: String) = "history_$userId"

    companion object {
        private const val PREFS_NAME = "login_history_prefs"
        private const val MAX_ENTRIES = 20
    }
}
