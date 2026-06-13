## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-21 - Unintended Exposure of Sensitive SharedPreferences via Auto-Backup
**Vulnerability:** The application was allowing auto-backup without explicitly excluding `secure_auth_prefs.xml`, which contains sensitive authentication tokens. This could lead to token exposure or transfer between devices inappropriately.
**Learning:** Sensitive data stored in `SharedPreferences`, particularly encrypted auth tokens, must be explicitly excluded from Android's auto-backup and device-to-device transfer mechanisms to prevent exposure and replay vulnerabilities.
**Prevention:** Always maintain robust `backup_rules.xml` and `data_extraction_rules.xml` configurations, specifically declaring exclusions for files like `secure_auth_prefs.xml`, and ensure they are referenced in the `AndroidManifest.xml` via `android:fullBackupContent` and `android:dataExtractionRules`.
