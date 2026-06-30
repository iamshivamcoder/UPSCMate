## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-20 - Exclude Sensitive Preferences from Backups
**Vulnerability:** The EncryptedSharedPreferences file `secure_auth_prefs.xml`, used for storing sensitive authentication tokens, was not explicitly excluded from Android auto-backup and device transfers.
**Learning:** Even if SharedPreferences are encrypted using `EncryptedSharedPreferences`, they could still be backed up to the cloud or transferred to another device, which is an unnecessary security risk for session tokens.
**Prevention:** Explicitly exclude sensitive `SharedPreferences` files from Android backups and data extraction by adding exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml`, and linking them in `AndroidManifest.xml` using `android:fullBackupContent` and `android:dataExtractionRules`.
