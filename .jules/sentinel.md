## 2025-02-20 - Hardcoded API Key in AIModule
**Vulnerability:** A hardcoded Gemini API key (`AIzaSyD8hbesrH7wP3FdkZtO4RSOCyam3tHFR3g`) was found in `app/src/main/java/com/example/upscmate/di/AIModule.kt`. This is a critical vulnerability as it exposes the project's AI API key to the public repository, allowing malicious users to exceed quota or incur unauthorized costs.
**Learning:** Hardcoded secrets in code run a high risk of being pushed to version control, exposing them publicly.
**Prevention:** Store secrets securely. Here, `local.properties` is used to store `GEMINI_API_KEY` locally, which is then exposed to the app using `buildConfigField` in `app/build.gradle.kts` and accessed via `BuildConfig.GEMINI_API_KEY` in `AIModule.kt`. Make sure `local.properties` is in `.gitignore` to prevent it from being committed.

## 2024-05-24 - [Fix IDOR in Firestore Rules]
**Vulnerability:** IDOR vulnerability in `firestore.rules` where `allow read: if request.auth != null;` on `match /users/{userId}` allowed any authenticated user to read all other user profiles, overriding the more specific `request.auth.uid == userId` check above it.
**Learning:** Broad rules overlapping with specific rules in Firestore can silently override granular permissions, creating IDOR (Insecure Direct Object Reference) vulnerabilities since Firestore rules evaluate using an OR condition (if any rule allows, it's allowed).
**Prevention:** Ensure rules for sensitive collections like `/users/{userId}` strictly enforce ownership (e.g., `request.auth.uid == userId`) and avoid broad catch-all read rules for such paths. Use targeted rules for public data if needed (e.g., specific fields or subcollections).
