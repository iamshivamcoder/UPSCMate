## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2026-06-03 - Exclude EncryptedSharedPreferences from Auto-Backup
**Vulnerability:** `secure_auth_prefs.xml` containing authentication tokens was not excluded from Android auto-backup and device transfers.
**Learning:** Relying on Android's default auto-backup strategy for EncryptedSharedPreferences can lead to runtime crashes across devices. The MasterKey is stored in the Android Keystore, which is hardware-backed and not transferred to new devices. Restoring `secure_auth_prefs.xml` on a new device without the original Keystore causes decryption failures, resulting in an immediate crash on app startup when reading the file.
**Prevention:** Always explicitly exclude sensitive SharedPreferences files (like `secure_auth_prefs.xml`) using `<exclude domain="sharedpref" path="..."/>` in both `backup_rules.xml` and `data_extraction_rules.xml`.
