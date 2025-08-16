package com.example.upscmate.util

import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import timber.log.Timber

object FirebaseConfigDiagnostics {

    fun checkFirebaseInitialization() {
        try {
            val _isInitialized = FirebaseApp.getApps(FirebaseApp.getInstance().applicationContext).isNotEmpty()
            Timber.d("Firebase isInitialized: $_isInitialized")
            if (FirebaseApp.getInstance() != null) {
                Timber.d("FirebaseApp name: ${FirebaseApp.getInstance().name}")
                Timber.d("FirebaseApp options: ${FirebaseApp.getInstance().options.applicationId}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase initialization")
        }
    }

    fun checkFirebaseAuth() {
        try {
            val _auth = FirebaseAuth.getInstance()
            Timber.d("FirebaseAuth instance: ${_auth != null}")
            Timber.d("Current user: ${FirebaseAuth.getInstance().currentUser?.uid}")
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Auth")
        }
    }

    fun checkFirebaseFirestore() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            Timber.d("FirebaseFirestore instance: ${firestore != null}")
            // Attempt to get a dummy document to confirm connectivity (read-only, no data written)
            firestore.document("diagnostics/test").get()
                .addOnSuccessListener { Timber.d("Firestore connectivity test success") }
                .addOnFailureListener { e -> Timber.e(e, "Firestore connectivity test failed") }
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Firestore")
        }
    }

    fun checkFirebaseStorage() {
        try {
            val storage = FirebaseStorage.getInstance()
            Timber.d("FirebaseStorage instance: ${storage != null}")
        } catch (e: Exception) {
            Timber.e(e, "Error checking Firebase Storage")
        }
    }

    fun checkGoogleServicesJson() {
        try {
            val context = FirebaseApp.getInstance().applicationContext
            val resourceId = context.resources.getIdentifier("google_services", "raw", context.packageName)
            if (resourceId != 0) {
                val _googleServiceJson = context.resources.openRawResource(resourceId).bufferedReader().use { it.readText() }
                Timber.d("google-services.json found and readable.")
                // You can parse the JSON here if you want to validate specific fields
            } else {
                Timber.w("google-services.json not found in raw resources.")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking google-services.json: ${e.message}")
        }
    }
}
