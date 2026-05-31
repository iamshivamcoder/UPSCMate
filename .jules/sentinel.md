## 2025-02-14 - Remove Hardcoded Secret (Gemini API Key)
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD...`) was found directly in `app/src/main/java/com/example/upscmate/di/AIModule.kt`.
**Learning:** Hardcoding secrets inside source code is a significant security risk, as version control systems expose these keys, potentially leading to unauthorized usage, quota exhaustion, and financial loss. Even for prototypes, secrets should be kept out of the main codebase.
**Prevention:** Always externalize secrets. A reliable strategy in Android development is storing sensitive information in `local.properties` (which should be added to `.gitignore`), and using Gradle's `buildConfigField` to safely inject these properties into `BuildConfig` at compile-time.
