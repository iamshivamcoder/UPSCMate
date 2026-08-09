## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-20 - Sensitive SharedPreferences Exposure via Auto-Backup
**Vulnerability:** `secure_auth_prefs.xml` (containing authentication tokens) was not explicitly excluded from Android auto-backup and device-to-device transfers in `backup_rules.xml` and `data_extraction_rules.xml`.
**Learning:** By default, Android backs up all app data, including SharedPreferences. If sensitive data like auth tokens or keys are stored in SharedPreferences, they can be extracted from device backups or transferred across devices, leading to potential session hijacking.
**Prevention:** Explicitly exclude sensitive SharedPreferences files by configuring `<exclude domain="sharedpref" path="sensitive_file.xml"/>` in both `backup_rules.xml` (for `full-backup-content`) and `data_extraction_rules.xml` (for `cloud-backup` and `device-transfer`). Also, ensure these rules are referenced in `AndroidManifest.xml` via `android:fullBackupContent` and `android:dataExtractionRules`.
