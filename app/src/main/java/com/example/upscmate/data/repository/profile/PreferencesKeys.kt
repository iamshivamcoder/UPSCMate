package com.example.upscmate.data.repository.profile

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val EXAM_TARGET = stringPreferencesKey("exam_target")
    val DAILY_GOAL_MINUTES = intPreferencesKey("daily_study_goal_minutes")
    val WEEKLY_GOAL_HOURS = intPreferencesKey("weekly_study_goal_hours")
}
