## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.
## 2024-05-24 - Exclude sensitive SharedPreferences from backups
**Vulnerability:** The application stored authentication tokens in a SharedPreferences file named `secure_auth_prefs.xml` that was not explicitly excluded from Android auto-backup and device transfers.
**Learning:** By default, Android backs up all application data, including SharedPreferences. This could expose sensitive authentication tokens if the backup is intercepted or extracted.
**Prevention:** Always explicitly exclude sensitive SharedPreferences files from backups using `android:fullBackupContent` and `android:dataExtractionRules` in the `AndroidManifest.xml` and providing appropriate exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml`.
