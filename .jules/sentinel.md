## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-21 - Unencrypted Authentication Tokens Excluded from Backups
**Vulnerability:** Sensitive authentication tokens stored in `secure_auth_prefs.xml` were being included in Android auto-backups and device-to-device transfers by default. This could allow an attacker with physical access to a user's old device or their Google account backup to extract session tokens and impersonate the user.
**Learning:** Android's auto-backup feature includes all SharedPreferences by default. Sensitive SharedPreferences files must be explicitly excluded.
**Prevention:** Add `<exclude>` rules for sensitive preference files in both `backup_rules.xml` (for Android 11 and below) and `data_extraction_rules.xml` (for Android 12+), and ensure these are referenced in `AndroidManifest.xml` via `android:fullBackupContent` and `android:dataExtractionRules`.
