package com.example.upscmate.analytics

import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject

class CrashlyticsErrorLogger @Inject constructor(
    private val crashlytics: FirebaseCrashlytics
) : ErrorLogger {

    override fun logError(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    override fun setUserId(userId: String) {
        crashlytics.setUserId(userId)
    }
}