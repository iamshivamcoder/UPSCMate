package com.example.upscmate.util.consent

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsentManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("consent_prefs", Context.MODE_PRIVATE)
    }

    private val _hasUserConsented = MutableStateFlow(prefs.getBoolean(KEY_CONSENT, false))
    val hasUserConsented: StateFlow<Boolean> = _hasUserConsented

    fun setUserConsent(hasConsented: Boolean) {
        prefs.edit { putBoolean(KEY_CONSENT, hasConsented) }
        _hasUserConsented.value = hasConsented
    }

    companion object {
        private const val KEY_CONSENT = "user_has_consented_to_analytics"
    }
}