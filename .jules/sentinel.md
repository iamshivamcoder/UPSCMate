## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-23 - Unsafe Auto-backup of Sensitive SharedPreferences
**Vulnerability:** The application was not explicitly excluding sensitive `SharedPreferences` files, specifically `secure_auth_prefs.xml`, which stores authentication tokens, from Android auto-backup and device extraction. If a user backs up app data to the cloud or transfers devices, these secure tokens could be exported to untrusted environments.
**Learning:** By default (`android:allowBackup="true"`), Android will back up all `SharedPreferences`. Explicitly defining `android:fullBackupContent` and `android:dataExtractionRules` is required to prevent sensitive files from being extracted.
**Prevention:** Create specific exclusion rules in `res/xml/backup_rules.xml` and `res/xml/data_extraction_rules.xml` (e.g., `<exclude domain="sharedpref" path="secure_auth_prefs.xml"/>`), and reference them in the `<application>` tag of `AndroidManifest.xml`.
