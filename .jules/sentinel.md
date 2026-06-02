## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2024-05-27 - Insecure Auto-Backup of Sensitive SharedPreferences
**Vulnerability:** Android's auto-backup feature was configured to backup everything (`android:allowBackup="true"` without rules), meaning sensitive SharedPreferences (like `secure_auth_prefs` containing auth tokens) would be uploaded to cloud backups and migrated via device transfer.
**Learning:** By default on newer Android APIs, app data is extracted and transferred. When an app handles secure tokens using encrypted shared preferences or similar, these must be explicitly ignored in `backup_rules.xml` and `data_extraction_rules.xml`.
**Prevention:** Always define `backup_rules.xml` (for API 31+) and `data_extraction_rules.xml` to explicitly `<exclude>` sensitive preference domains or specific preference files from `<cloud-backup>` and `<device-transfer>`.
