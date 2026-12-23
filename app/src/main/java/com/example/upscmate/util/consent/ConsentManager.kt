package com.example.upscmate.util.consent

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

data class DataCollectionSettings(
    val usageStats: Boolean = false,
    val studyAnalytics: Boolean = false,
    val perfTracking: Boolean = true,
    val crashReports: Boolean = true,
    val thirdPartyAnalytics: Boolean = false
)

@Singleton
class ConsentManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val _hasUserConsented = MutableStateFlow(prefs.getBoolean(KEY_CONSENT, false))
    val hasUserConsented: StateFlow<Boolean> = _hasUserConsented.asStateFlow()

    private val _hasAnsweredConsent = MutableStateFlow(
        prefs.getBoolean(KEY_HAS_ANSWERED, prefs.contains(KEY_CONSENT))
    )
    val hasAnsweredConsent: StateFlow<Boolean> = _hasAnsweredConsent.asStateFlow()

    private val _dataCollectionSettings = MutableStateFlow(readDataCollectionSettings())
    val dataCollectionSettings: StateFlow<DataCollectionSettings> = _dataCollectionSettings.asStateFlow()

    fun setUserConsent(hasConsented: Boolean) {
        prefs.edit {
            putBoolean(KEY_CONSENT, hasConsented)
            putBoolean(KEY_HAS_ANSWERED, true)
            putBoolean(KEY_USAGE_STATS, hasConsented)
            putBoolean(KEY_STUDY_ANALYTICS, hasConsented)
        }
        _hasUserConsented.value = hasConsented
        _hasAnsweredConsent.value = true
        _dataCollectionSettings.value = readDataCollectionSettings()
        applyCrashlyticsSetting(prefs.getBoolean(KEY_CRASH_REPORTS, true))
    }

    fun updateDataCollectionSetting(key: String, enabled: Boolean) {
        prefs.edit {
            putBoolean(key, enabled)
            if (key == KEY_USAGE_STATS || key == KEY_STUDY_ANALYTICS) {
                putBoolean(KEY_HAS_ANSWERED, true)
            }
        }
        val updated = readDataCollectionSettings()
        _dataCollectionSettings.value = updated
        val analyticsAllowed = updated.usageStats || updated.studyAnalytics
        if (key == KEY_USAGE_STATS || key == KEY_STUDY_ANALYTICS) {
            prefs.edit { putBoolean(KEY_CONSENT, analyticsAllowed) }
            _hasUserConsented.value = analyticsAllowed
            _hasAnsweredConsent.value = true
        }
        if (key == KEY_CRASH_REPORTS) {
            applyCrashlyticsSetting(enabled)
        }
    }

    private fun readDataCollectionSettings(): DataCollectionSettings {
        val defaultAnalytics = prefs.getBoolean(KEY_CONSENT, false)
        return DataCollectionSettings(
            usageStats = prefs.getBoolean(KEY_USAGE_STATS, defaultAnalytics),
            studyAnalytics = prefs.getBoolean(KEY_STUDY_ANALYTICS, defaultAnalytics),
            perfTracking = prefs.getBoolean(KEY_PERF_TRACKING, true),
            crashReports = prefs.getBoolean(KEY_CRASH_REPORTS, true),
            thirdPartyAnalytics = prefs.getBoolean(KEY_THIRD_PARTY, false)
        )
    }

    private fun applyCrashlyticsSetting(enabled: Boolean) {
        try {
            FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(enabled)
        } catch (e: Exception) {
            Timber.d(e, "Crashlytics unavailable while updating setting")
        }
    }

    companion object {
        const val PREFS_NAME = "consent_prefs"
        private const val KEY_CONSENT = "user_has_consented_to_analytics"
        private const val KEY_HAS_ANSWERED = "user_has_answered_analytics_consent"
        const val KEY_USAGE_STATS = "usage_stats"
        const val KEY_STUDY_ANALYTICS = "study_analytics"
        const val KEY_PERF_TRACKING = "perf_tracking"
        const val KEY_CRASH_REPORTS = "crash_reports"
        const val KEY_THIRD_PARTY = "third_party"
    }
}