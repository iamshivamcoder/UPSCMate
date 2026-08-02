## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2024-08-02 - Insecure Backup of Authentication Tokens
**Vulnerability:** The application was configured with `android:allowBackup="true"` without restricting what gets backed up. The `AuthTokenManager` was storing sensitive tokens in `secure_auth_prefs.xml`, which would be included in device backups and could be extracted on rooted devices or via adb backup.
**Learning:** Even when using `EncryptedSharedPreferences`, the resulting file should never be included in cloud backups or device-to-device transfers to prevent extraction and potential decryption on a compromised target device or backup archive.
**Prevention:** Always explicitly define `android:fullBackupContent` and `android:dataExtractionRules` in `AndroidManifest.xml` to exclude sensitive `SharedPreferences` files containing secrets or authentication tokens.
