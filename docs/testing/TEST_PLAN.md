# Test Plan for Core Feature Refactoring

This document outlines key unit and integration tests to verify fixes related to syllabus persistence, topic persistence, progress tracking, user profile synchronization, and user preference synchronization.

## I. Syllabus and Topic Persistence (`SyllabusJsonManager`, `TopicRepositoryImpl`)

Focus:
*   Preservation of user-entered data against system operations.
*   Refactored `TopicRepositoryImpl.insertTopic` correctly handling existing topics (upsert behavior) and preserving all fields, including `parentId`.

### Test Case 1.1: `SyllabusJsonManager.updateSyllabusFromJson` - Subject Data Preservation

*   **Type:** Integration Test
*   **Setup:**
    1.  Pre-populate the database with a `SubjectEntity` (e.g., ID `1L`, Name "User Modified History", Description "Custom user description", `type = SubjectType.PRELIMINARY`).
    2.  Ensure `SyllabusJsonLoader` is mocked to return a `SyllabusData` object that also contains a subject with ID `1L` but with different details (e.g., Name "JSON History", Description "JSON description", `type = SubjectType.PRELIMINARY`).
    3.  Mock the relevant subject repository (e.g., `preliminarySubjectRepository.subjectExists(1L)` to return `true`).
    4.  Mock `preliminarySubjectRepository.updateSubject(any())` to track calls.
*   **Actions:**
    1.  Call `syllabusJsonManager.updateSyllabusFromJson("history_syllabus.json")`.
*   **Assertions:**
    1.  Verify that `preliminarySubjectRepository.updateSubject(any())` was *not* called for subject ID `1L`.
    2.  Fetch the `SubjectEntity` (or `PreliminarySubjectEntity`) with ID `1L` from the database (using the actual DAO) and assert its name is "User Modified History" and description is "Custom user description".
    3.  Verify appropriate logging: "Subject 'User Modified History' (ID: 1) already exists. Preserving user modifications." (or similar, based on actual log message).

### Test Case 1.2: `SyllabusJsonManager.updateSyllabusFromJson` - Topic Data Preservation

*   **Type:** Integration Test
*   **Setup:**
    1.  Pre-populate the database with a `TopicEntity` (e.g., ID `101L`, Name "User Topic 1", `subjectId = 1L`, `prelimsProgress = 0.5f`, `status = TopicStatus.IN_PROGRESS`, `parentId = null`).
    2.  Ensure `SyllabusJsonLoader` is mocked to return `SyllabusData` containing a topic with ID `101L` but with different details (e.g., Name "JSON Topic 1", `parentId = 5L`).
    3.  Mock `topicRepository.getTopicById(101L)` to initially return the `existingTopicEntity`.
    4.  Mock `topicRepository.updateTopic(any())` to track calls.
*   **Actions:**
    1.  Call `syllabusJsonManager.updateSyllabusFromJson("history_syllabus.json")`.
*   **Assertions:**
    1.  Verify that `topicRepository.updateTopic(any())` was *not* called with data originating from the JSON for topic ID `101L`. The refactor should skip updating existing topics from JSON.
    2.  Fetch the `TopicEntity` with ID `101L` from the database and assert its name is "User Topic 1", `prelimsProgress = 0.5f`, and `parentId = null`.
    3.  Verify appropriate logging: "Topic 'User Topic 1' (ID: 101) already exists. Preserving user modifications."

### Test Case 1.3: `TopicRepositoryImpl.insertTopic` - Upsert Behavior for Existing Topic (Key Fields & Parent ID Preservation/Update)

*   **Type:** Unit Test (for `TopicRepositoryImpl`, mocking DAOs)
*   **Setup:**
    1.  `existingTopicId = 201L`.
    2.  `originalParentId = 10L`, `newParentId = 15L`.
    3.  `existingTopicEntity = TopicEntity(id = existingTopicId, name = "Original Name", description = "Original Desc", parentId = originalParentId, level = 1, importance = 3, prelimsProgress = 0.2f, subjectId = 1L, createdAt = 1000L, updatedAt = 1000L)`.
    4.  Mock `topicDao.getTopicById(existingTopicId)` to return `existingTopicEntity`.
    5.  Mock `subjectDao.getSubjectById(1L)` to return a valid `SubjectEntity`.
    6.  `topicToInsert = TopicEntity(id = existingTopicId, name = "Updated Name", description = "Updated Desc", parentId = newParentId, level = 2, importance = 5, subjectId = 1L)`.
*   **Actions:**
    1.  Call `topicRepository.insertTopic(topicToInsert)`.
*   **Assertions:**
    1.  Verify `topicDao.getTopicById(existingTopicId)` was called.
    2.  Verify `topicDao.updateTopic(capture(mergedTopicSlot))` was called.
    3.  Assert that `mergedTopicSlot.captured` has:
        *   `id = existingTopicId`
        *   `name = "Updated Name"`
        *   `description = "Updated Desc"`
        *   `parentId = newParentId` (verifies `parentId` is updatable)
        *   `level = 2`
        *   `importance = 5`
        *   `prelimsProgress = 0.2f` (verifies progress is preserved)
        *   `subjectId = 1L`
        *   `createdAt = 1000L` (verifies original creation timestamp is preserved)
        *   `updatedAt` is greater than `1000L`.
    4.  Verify `topicDao.insertTopic` was *not* called.
    5.  Verify warning log: "Attempted to call insertTopic for existing topic ID: 201...".

### Test Case 1.4: `TopicRepositoryImpl.ensureSubjectsInMainTable` - Specific Missing Subject (e.g., Optional Subject)

*   **Type:** Unit Test
*   **Setup:**
    1.  `missingSubjectId = 21L` (Psychology Paper I - Optional from `predefinedSubjects` map in the method).
    2.  Mock `subjectDao.getSubjectById(21L)` to return `null`.
    3.  Mock `optionalSubjectDao.getOptionalSubjectById(21L).firstOrNull()` to return `null`.
    4.  Mock `subjectDao.insertSubject(any())` to succeed.
    5.  Mock `optionalSubjectDao.insertOptionalSubject(any())` to succeed.
*   **Actions:**
    1.  Call `topicRepository.ensureSubjectsInMainTable(missingSubjectId)`.
*   **Assertions:**
    1.  Verify `subjectDao.insertSubject(subjectEntity)` was called where `subjectEntity.subjectId == 21L` and `subjectEntity.type == SubjectType.OPTIONAL`.
    2.  Verify `optionalSubjectDao.insertOptionalSubject(optionalSubjectEntity)` was called where `optionalSubjectEntity.optionalSubjectId == 21L`.
    3.  Verify logging: "Inserted missing subject ID 21 ('Psychology Paper I') into main 'subjects' table."
    4.  Verify logging: "Inserted missing subject ID 21 ('Psychology Paper I') into 'optional_subjects' table."
    5.  Verify other DAOs (preliminaryDao, mainsDao for different IDs) were not called for insertion.

## II. Progress Tracking (`TopicRepositoryImpl`)

Focus:
*   Consistent progress updates from topics to parent subject entities (main `subjects` table and specialized subject tables, e.g., `preliminary_subjects`).

### Test Case 2.1: `TopicRepositoryImpl.updateBothProgress` - Topic Completion Triggers Subject Progress Update

*   **Type:** Unit Test
*   **Setup:**
    1.  `topicId = 101L`, `subjectId = 1L`.
    2.  `topicEntity = TopicEntity(id = topicId, subjectId = subjectId, prelimsProgress = 0.9f, mainsProgress = 0.9f, status = TopicStatus.IN_PROGRESS)`.
    3.  `updatedTopicEntity = topicEntity.copy(prelimsProgress = 1.0f, mainsProgress = 1.0f)`.
    4.  Mock `topicDao.getTopicById(topicId)` to return `topicEntity` before progress update, and `updatedTopicEntity` after.
    5.  Mock `topicDao.updateBothProgress(topicId, 1.0f, any())` to return `true`.
    6.  Mock `subjectDao.getSubjectById(subjectId)` to return a valid `SubjectEntity(subjectId = subjectId, type = SubjectType.PRELIMINARY)`.
    7.  Mock `preliminarySubjectDao.getPreliminarySubjectById(subjectId).firstOrNull()` to return a `PreliminarySubjectEntity`.
    8.  Mock `topicDao.getCompletedTopicsCount(subjectId)` to return `5` (new count).
*   **Actions:**
    1.  Call `topicRepository.updateBothProgress(topicId = topicId, progress = 1.0f, timestamp = System.currentTimeMillis())`.
*   **Assertions:**
    1.  Verify `topicDao.updateTopicStatus(topicId, TopicStatus.COMPLETED)` was called.
    2.  Verify `updateSubjectProgress(subjectId)` internal method was called.
    3.  Verify `subjectDao.updateCompletedTopicsCount(subjectId)` was called.
    4.  Verify `preliminarySubjectDao.updateCompletedTopicsCount(subjectId, 5)` was called.
    5.  Verify logging: "Updating parent subject progress for topic... when both progress reached 100%".
    6.  Verify logging: "Updated main subject table for 1 with completion count 5".
    7.  Verify logging: "Updated preliminary subject 1 completion count to 5".

### Test Case 2.2: `TopicRepositoryImpl.markTopicAsCompleted` - Redundancy Removal Verification

*   **Type:** Unit Test
*   **Setup:**
    1.  `topicId = 102L`, `subjectId = 2L`.
    2.  Mock `topicDao.getTopicById(topicId)` to return a `TopicEntity` (needed for `updateBothProgress` internal logic).
    3.  Mock `subjectDao.getSubjectById(subjectId)` to return a `SubjectEntity(subjectId = subjectId, type = SubjectType.MAINS)`.
    4.  Mock `mainsSubjectDao.getMainsSubjectById(subjectId).firstOrNull()` to return a `MainsSubjectEntity`.
    5.  Mock `topicDao.updateBothProgress(topicId, 1.0f, any())` to return `true` (this will internally call `updateSubjectProgress`).
    6.  Spy on `topicRepository` to verify internal calls if needed, or verify DAO calls directly.
*   **Actions:**
    1.  Call `topicRepository.markTopicAsCompleted(topicId)`.
*   **Assertions:**
    1.  Verify `updateBothProgress(topicId, 1.0f, any())` was called.
    2.  Verify `updateSubjectProgress(subjectId)` was called *once* (implicitly via `updateBothProgress`).
    3.  Verify `mainsSubjectDao.updateCompletedSectionsCount(subjectId, any())` was called *once*.
    4.  Ensure no direct call to `updateSubjectProgress(topic.subjectId)` exists within `markTopicAsCompleted` itself after the `updateBothProgress` call.

## III. User Profile Synchronization (`FirebaseAuthRepository`)

Focus:
*   Correct synchronization of detailed user profiles from Firestore to Room upon user login/startup.

### Test Case 3.1: Sign-in - Successful Firestore Profile Sync

*   **Type:** Integration Test (mocking Firebase Auth, FirestoreRepository, DAOs)
*   **Setup:**
    1.  `userId = "testUser1"`.
    2.  Mock `firebaseAuth.signInWithEmailAndPassword(any(), any()).await()` to return a successful `AuthResult` with a `FirebaseUser(uid = userId, displayName = "Firebase Name", email = "test@example.com")`.
    3.  `firestoreUser = FirestoreUser(uid = userId, displayName = "Firestore Detailed Name", email = "test@example.com", studyStreak = 10, totalStudyTime = 120L, createdAt = com.google.firebase.Timestamp(1000,0), lastActive = com.google.firebase.Timestamp(1000,0))`.
    4.  Mock `firestoreRepository.getUserFlow(userId).firstOrNull()` to return `Resource.Success(firestoreUser)`.
    5.  Mock `userProfileDao.insertOrUpdate(any())`.
    6.  Mock `userPreferencesRepository.syncPreferencesFromFirestore(userId)` (as it's called after profile sync).
*   **Actions:**
    1.  Call `firebaseAuthRepository.signInWithEmailPassword("test@example.com", "password")`.
*   **Assertions:**
    1.  Verify `firestoreRepository.getUserFlow(userId).firstOrNull()` was called.
    2.  Verify `userProfileDao.insertOrUpdate(userProfileEntity)` was called, where `userProfileEntity` has:
        *   `userId = "testUser1"`
        *   `name = "Firestore Detailed Name"`
        *   `email = "test@example.com"`
        *   `streakDays = 10`
        *   `totalStudyHours = 120`
    3.  Verify the `Result.success(userProfile)` contains a `UserProfile` reflecting these Firestore details.
    4.  Verify `_currentUserFlow.value` is updated with this detailed profile.
    5.  Verify `userPreferencesRepository.syncPreferencesFromFirestore(userId)` was called.

### Test Case 3.2: AuthStateListener - Existing User - Successful Firestore Profile & Preferences Sync

*   **Type:** Unit Test (focus on listener logic, simulate auth state change)
*   **Setup:**
    1.  `userId = "authStateUser1"`.
    2.  Mock `firebaseAuth.currentUser` to return `FirebaseUser(uid = userId, displayName = "Auth Name")`.
    3.  `firestoreUser = FirestoreUser(uid = userId, displayName = "Firestore AuthState Name", studyStreak = 5)`.
    4.  Mock `firestoreRepository.getUserFlow(userId).firstOrNull()` to return `Resource.Success(firestoreUser)`.
    5.  Mock `userProfileDao.insertOrUpdate(any())`.
    6.  Mock `userPreferencesRepository.syncPreferencesFromFirestore(userId)`.
*   **Actions:**
    1.  Trigger the `AuthStateListener` (e.g., by calling the listener lambda directly or via a test mechanism if available).
*   **Assertions:**
    1.  Verify `firestoreRepository.getUserFlow(userId).firstOrNull()` was called.
    2.  Verify `userProfileDao.insertOrUpdate()` was called with an entity reflecting `firestoreUser` data.
    3.  Verify `userPreferencesRepository.syncPreferencesFromFirestore(userId)` was called.
    4.  Verify `_currentUserFlow.value` is updated with the detailed profile.

## IV. User Preference Synchronization (`UserPreferencesRepository`)

Focus:
*   Synchronization of `KEY_OPTIONAL_SUBJECT` and `KEY_THEME` between Room and Firestore.

### Test Case 4.1: `UserPreferencesRepository.setPreference` - Sync `KEY_THEME` to Firestore

*   **Type:** Unit Test
*   **Setup:**
    1.  `userId = "prefSyncUser1"`, `category = UserPreferencesRepository.CATEGORY_UI`, `key = UserPreferencesRepository.KEY_THEME`, `value = "dark"`.
    2.  Mock `userPreferencesDao.setPreference(userId, category, key, value)`.
    3.  Mock `firestoreRepository.updateUserPreference(userId, "ui.theme", "dark")` to return `Resource.Success(Unit)`.
    4.  Mock `userManager.currentUserId` (if `setPreference` relies on it and `userId` param is null) or ensure `userId` is passed.
*   **Actions:**
    1.  Call `userPreferencesRepository.setPreference(userId = userId, category = category, key = key, value = value)`.
*   **Assertions:**
    1.  Verify `userPreferencesDao.setPreference(userId, category, key, value)` was called.
    2.  Verify (potentially with `kotlinx-coroutines-test` for launched coroutine) that `firestoreRepository.updateUserPreference(userId, "ui.theme", "dark")` was called.

### Test Case 4.2: `UserPreferencesRepository.syncPreferencesFromFirestore` - Sync to Local Room

*   **Type:** Unit Test
*   **Setup:**
    1.  `userId = "prefSyncUser2"`.
    2.  `firestorePrefsMap = mapOf("ui.theme" to "dark", "study.optional_subject" to "Sociology", "app.language" to "Hindi")`.
    3.  Mock `firestoreRepository.getUserPreferencesFlow(userId).firstOrNull()` to return `Resource.Success(firestorePrefsMap)`.
    4.  Mock `userPreferencesDao.getPreference(userId, "ui", "theme")` to return `null` (or "system").
    5.  Mock `userPreferencesDao.getPreference(userId, "study", "optional_subject")` to return `null` (or "Maths").
    6.  Mock `userPreferencesDao.setPreference(any(), any(), any(), any())`.
*   **Actions:**
    1.  Call `userPreferencesRepository.syncPreferencesFromFirestore(userId)`.
*   **Assertions:**
    1.  Verify `firestoreRepository.getUserPreferencesFlow(userId).firstOrNull()` was called.
    2.  Verify `userPreferencesDao.setPreference(userId, "ui", "theme", "dark")` was called.
    3.  Verify `userPreferencesDao.setPreference(userId, "study", "optional_subject", "Sociology")` was called.
    4.  Verify `userPreferencesDao.setPreference` was *not* called for the key "app.language".

## V. Study Progress/Goals with String UID (`ProgressRepository`, Entities, DAO)

Focus:
*   Correct association/retrieval of tracker data (e.g., study streaks) using the String Firebase UID.
*   Graceful handling of logged-out states.
*   Verification that entities now use String for `userId`.

### Test Case 5.1: `ProgressRepository.getCurrentStreak` - Logged-in User with String UID

*   **Type:** Unit Test
*   **Setup:**
    1.  `firebaseUserId = "userFirebaseId123"`.
    2.  Mock `userManager.currentUserId` to return `firebaseUserId`.
    3.  Mock `studyProgressDao.getStreakCount(eq(firebaseUserId), any(), any())` to return `flowOf(7)`.
*   **Actions:**
    1.  Call `progressRepository.getCurrentStreak()`.
*   **Assertions:**
    1.  Verify `userManager.currentUserId` was accessed.
    2.  Verify `studyProgressDao.getStreakCount` was called with `firebaseUserId`.
    3.  Assert the returned streak is `7`.

### Test Case 5.2: `ProgressRepository.getCurrentStreak` - Logged-out User

*   **Type:** Unit Test
*   **Setup:**
    1.  Mock `userManager.currentUserId` to return `null`.
*   **Actions:**
    1.  Call `progressRepository.getCurrentStreak()`.
*   **Assertions:**
    1.  Verify `userManager.currentUserId` was accessed.
    2.  Verify `studyProgressDao.getStreakCount` was *not* called.
    3.  Assert the returned streak is `0`.
    4.  Verify logging: "Cannot get current streak, user not signed in."

### Test Case 5.3: Entity `userId` Type Verification (Conceptual - Checked during code review/static analysis)

*   **Type:** Code Review / Static Analysis (or compile-time check)
*   **Assertions:**
    1.  Verify `StudyGoalEntity.userId` is of type `String`.
    2.  Verify `DailyProgressEntity.userId` is of type `String`.
    3.  Verify `StudyProgressDao` method parameters for `userId` are `String`.

## General Considerations for All Tests:

*   **Mocking:** Use Mockito-Kotlin or MockK for mocking dependencies.
*   **Dispatchers:** For coroutine testing, inject `TestDispatcher` from `kotlinx-coroutines-test`.
*   **Database:** For DAO/integration tests, Room's in-memory database is suitable.
*   **Logging:** Verify critical log messages for flow tracing and error conditions.
*   **Error Handling:** Test failure paths (e.g., Firestore unavailable, DAO exceptions, network errors) to ensure resilience and correct error propagation/handling.
*   **Migration:** While not a test case itself, acknowledge that entity changes (like `userId` type) require a database migration strategy for existing users. Data orphaning from old `Long` IDs is an expected outcome.Okay, I've updated the `TEST_PLAN.md` file with the more detailed test cases.
