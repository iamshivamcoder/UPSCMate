package com.example.upscmate.util

import android.content.Context
import com.example.upscmate.BuildConfig
import timber.log.Timber

/**
 * Diagnostic utility to verify Firebase AppCheck configuration and troubleshoot issues
 */
object FirebaseAppCheckDiagnostic {

    /**
     * Run a comprehensive diagnostic check on Firebase AppCheck configuration
     * @return A diagnostic report with status and recommendations
     */
    fun runDiagnostic(context: Context): DiagnosticReport {
        val report = DiagnosticReport()
        
        try {
            // Check if Firebase App is initialized
            val firebaseAppClass = Class.forName("com.google.firebase.FirebaseApp")
            val getInstanceMethod = firebaseAppClass.getMethod("getInstance")
            val firebaseApp = try {
                getInstanceMethod.invoke(null)
                report.addSuccess("Firebase App is properly initialized")
                true
            } catch (e: Exception) {
                report.addError("Firebase App is not initialized: ${e.message}")
                false
            }
            
            // Only continue if Firebase App is initialized
            if (firebaseApp) {
                // Check AppCheck class availability
                val appCheckClass = try {
                    Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
                    report.addSuccess("Firebase AppCheck class is available")
                    true
                } catch (e: Exception) {
                    report.addError("Firebase AppCheck class is not available: ${e.message}")
                    false
                }
                
                // Check if AppCheck instance can be retrieved
                if (appCheckClass) {
                    try {
                        val appCheckInstance = Class.forName("com.google.firebase.appcheck.FirebaseAppCheck")
                            .getMethod("getInstance")
                            .invoke(null)
                        
                        report.addSuccess("Firebase AppCheck instance successfully obtained")
                        
                        // Check if provider is installed
                        try {
                            appCheckInstance.javaClass
                                .getDeclaredMethod("getAppCheckProviderFactory")
                            
                            report.addSuccess("AppCheck provider check method exists")
                            
                            val provider = appCheckInstance.javaClass
                                .getDeclaredMethod("getAppCheckProviderFactory")
                                .invoke(appCheckInstance)
                                
                            if (provider != null) {
                                val providerName = provider.javaClass.simpleName
                                report.addSuccess("AppCheck provider is installed: $providerName")
                            } else {
                                report.addError("No AppCheck provider is installed")
                            }
                        } catch (e: Exception) {
                            // Direct field check failed, try indirect verification
                            report.addWarning("Could not directly check provider: ${e.message}")
                            report.addInfo("Will attempt to verify AppCheck functionality indirectly")
                            
                            // Try getting a token as an indirect test
                            try {
                                val getTokenMethod = appCheckInstance.javaClass
                                    .getDeclaredMethod("getToken", Boolean::class.java)
                                
                                // Don't actually call this in diagnostic - it's async and requires callbacks
                                report.addInfo("Token retrieval method exists, but full verification requires actual API calls")
                            } catch (e: Exception) {
                                report.addError("Could not find token retrieval methods: ${e.message}")
                            }
                        }
                    } catch (e: Exception) {
                        report.addError("Failed to get AppCheck instance: ${e.message}")
                    }
                }
                
                // Check for required dependencies
                checkDependency(report, "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory")
                checkDependency(report, "com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory")
            }
            
            // Add build configuration info
            report.addInfo("Build type: ${if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"}")
            report.addInfo("App version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            
            report.setSuccessful(report.errors.isEmpty())
            
        } catch (e: Exception) {
            report.addError("General diagnostic failure: ${e.message}")
            report.setSuccessful(false)
        }
        
        return report
    }
    
    private fun checkDependency(report: DiagnosticReport, className: String) {
        try {
            Class.forName(className)
            report.addSuccess("Dependency found: $className")
        } catch (e: ClassNotFoundException) {
            report.addError("Missing dependency: $className")
        } catch (e: Exception) {
            report.addWarning("Could not check dependency $className: ${e.message}")
        }
    }
    
    /**
     * A report containing diagnostic information about Firebase AppCheck configuration
     */
    class DiagnosticReport {
        val successes = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val info = mutableListOf<String>()
        private var successful = false
        
        fun addSuccess(message: String) {
            successes.add(message)
            Timber.d("AppCheck Diagnostic [SUCCESS]: $message")
        }
        
        fun addWarning(message: String) {
            warnings.add(message)
            Timber.w("AppCheck Diagnostic [WARNING]: $message")
        }
        
        fun addError(message: String) {
            errors.add(message)
            Timber.e("AppCheck Diagnostic [ERROR]: $message")
        }
        
        fun addInfo(message: String) {
            info.add(message)
            Timber.i("AppCheck Diagnostic [INFO]: $message")
        }
        
        fun setSuccessful(value: Boolean) {
            successful = value
        }
        
        fun isSuccessful() = successful
        
        fun getSummary(): String {
            val status = if (successful) "PASSED" else "FAILED"
            return "AppCheck Diagnostic $status: " +
                   "${successes.size} successes, " +
                   "${warnings.size} warnings, " +
                   "${errors.size} errors"
        }
        
        override fun toString(): String {
            val sb = StringBuilder()
            sb.appendLine("===== Firebase AppCheck Diagnostic Report =====")
            sb.appendLine("Status: ${if (successful) "PASSED" else "FAILED"}")
            
            if (successes.isNotEmpty()) {
                sb.appendLine("\nSUCCESSES:")
                successes.forEach { sb.appendLine("✓ $it") }
            }
            
            if (warnings.isNotEmpty()) {
                sb.appendLine("\nWARNINGS:")
                warnings.forEach { sb.appendLine("⚠ $it") }
            }
            
            if (errors.isNotEmpty()) {
                sb.appendLine("\nERRORS:")
                errors.forEach { sb.appendLine("✗ $it") }
            }
            
            if (info.isNotEmpty()) {
                sb.appendLine("\nINFO:")
                info.forEach { sb.appendLine("ℹ $it") }
            }
            
            sb.appendLine("\n=========================================")
            return sb.toString()
        }
    }
}