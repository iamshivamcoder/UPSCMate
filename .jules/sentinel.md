## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2026-07-05 - Insecure Backup of Sensitive SharedPreferences
**Vulnerability:** The application was backing up and allowing data extraction of the `secure_auth_prefs.xml` SharedPreferences file, which contains sensitive authentication tokens. This means sensitive data could be backed up to Google Drive or transferred to a new device in plaintext if not properly handled.
**Learning:** SharedPreferences containing sensitive information (like authentication tokens or encrypted keys) must be explicitly excluded from Android's Auto Backup and Data Extraction systems.
**Prevention:** Add `android:fullBackupContent` and `android:dataExtractionRules` attributes in `AndroidManifest.xml`, pointing to XML files where the sensitive SharedPreferences file is excluded using `<exclude domain="sharedpref" path="file.xml"/>`.
