package com.example.upscmate.util

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.rules.TestWatcher
import org.junit.runner.Description

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class FirebaseEmulatorRule : TestWatcher() {

    private val client = OkHttpClient()

    override fun starting(description: Description?) {
        super.starting(description)
        FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080)
        FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099)
    }

    override fun finished(description: Description?) {
        super.finished(description)
        clearFirestoreData()
        clearAuthData()
    }

    private fun clearFirestoreData() {
        val projectId = "upsc-mate-b39bf"
        val url = "http://10.0.2.2:8080/emulator/v1/projects/$projectId/databases/(default)/documents"
        val request = Request.Builder().url(url).delete().build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    println("Failed to clear Firestore data: ${response.body?.string()}")
                }
            }
        } catch (e: IOException) {
            println("Failed to clear Firestore data: ${e.message}")
        }
    }

    private fun clearAuthData() {
        val projectId = "upsc-mate-b39bf"
        val url = "http://10.0.2.2:9099/emulator/v1/projects/$projectId/accounts"
        val request = Request.Builder().url(url).delete().build()
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    println("Failed to clear Auth data: ${response.body?.string()}")
                }
            }
        } catch (e: IOException) {
            println("Failed to clear Auth data: ${e.message}")
        }
    }
}
