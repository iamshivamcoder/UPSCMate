## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-20 - Exclude Sensitive Auth Preferences From Backups
**Vulnerability:** The application was backing up all shared preferences by default, including `secure_auth_prefs.xml` which stores sensitive authentication tokens. This allowed the tokens to be exposed during device backups or device-to-device transfers.
**Learning:** Default Android auto-backup configuration is overly permissive and includes all app data, including sensitive shared preferences containing tokens or secrets.
**Prevention:** Always explicitly define `backup_rules.xml` and `data_extraction_rules.xml` to exclude files that store sensitive information such as authentication tokens, and reference these rules in the `AndroidManifest.xml` via `android:fullBackupContent` and `android:dataExtractionRules`.
