package com.example.upscmate

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class UPSCMateApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Add any other app-wide initialization here if needed
    }
}