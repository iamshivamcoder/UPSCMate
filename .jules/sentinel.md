## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2025-02-21 - IDOR Vulnerability via Overlapping Firestore Rules
**Vulnerability:** Found an Insecure Direct Object Reference (IDOR) vulnerability in `firestore.rules`. There was an `allow read: if request.auth != null;` rule on the `/users/{userId}` path that overlapped with a stricter owner-only rule (`allow read, write: if request.auth != null && request.auth.uid == userId;`). Because Firestore rules evaluate permissions using a logical OR, the broader rule silently overrode the granular permission, allowing any authenticated user to read any other user's profile data.
**Learning:** Overlapping paths in Firestore rules can easily lead to unintended permission escalations due to the logical OR evaluation model. Broad rules will override specific ones.
**Prevention:** Avoid overlapping broad read rules with specific user ID checks for the same path. Ensure rules are as granular as necessary and thoroughly tested against unintended access scenarios.
