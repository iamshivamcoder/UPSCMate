# UPSCMate Feature Implementation Guide

## Table of Contents
1. [Core Modules](#core-modules)
2. [Feature Status Overview](#feature-status-overview)
3. [Module Implementation Details](#module-implementation-details)
4. [Firebase Integration](#firebase-integration)
5. [Component Guidelines](#component-guidelines)
6. [Troubleshooting & Known Issues](#troubleshooting--known-issues)

## Core Modules

UPSCMate is organized into four core modules, each with its own features and responsibilities.

### 1. Study Module
The central hub for learning activities, providing various study tools:

#### Features
- **Pomodoro Timer**
  - Customizable intervals
  - Session tracking
  - Break reminders
  - Progress analytics

- **Notes System**
  - Rich text editing
  - Tag management
  - Search functionality
  - Auto-save

- **Flashcards**
  - Spaced repetition
  - Progress tracking
  - Custom decks
  - Review scheduling

- **Mind Maps**
  - Visual learning
  - Topic connections
  - Export/Import
  - Collaborative editing

### 2. Practice Module
Comprehensive testing and assessment system:

#### Features
- **Question Bank**
  - Topic-wise questions
  - Difficulty levels
  - Answer explanations
  - Performance tracking

- **Mock Tests**
  - Full-length tests
  - Sectional tests
  - Time management
  - Score analysis

- **Daily Challenge**
  - Daily questions
  - Progress tracking
  - Streak management
  - Leaderboards

### 3. Syllabus Module
Structured curriculum management:

#### Features
- **Subject Management**
  - Topic organization
  - Progress tracking
  - Resource linking
  - Revision planning

- **Resource Library**
  - Document storage
  - Link management
  - Tags and categories
  - Search functionality

### 4. Profile Module
User settings and analytics:

#### Features
- **Progress Analytics**
  - Study patterns
  - Performance metrics
  - Goal tracking
  - Recommendations

- **Settings**
  - Preferences
  - Notifications
  - Theme selection
  - Data management

## Feature Status Overview

### Current Implementation Status 📊

#### Study Features
- ✅ Pomodoro Timer (v1.0)
- ✅ Note Taking (v1.0)
- 🚧 Flashcards (v0.8)
- 🚧 Mind Maps (v0.5)
- 📅 Resource Library (Planned)

#### Practice Features
- ✅ Question Bank (v1.0)
- ✅ Mock Tests (v1.0)
- 🚧 Daily Challenge (v0.7)
- 📅 Performance Analytics (Planned)

#### Syllabus Features
- ✅ Subject Management (v1.0)
- ✅ Topic Tracking (v1.0)
- 🚧 Progress Analytics (v0.6)
- 📅 Revision Planner (Planned)

#### Profile Features
- ✅ User Settings (v1.0)
- ✅ Basic Analytics (v1.0)
- 🚧 Advanced Stats (v0.4)
- 📅 Achievement System (Planned)

### Module Implementation Progress

1. **Study Module (80% Complete)**
   - Core functionality implemented
   - Timer feature complete
   - Note-taking feature complete
   - Flashcard system in beta
   - Mind maps in development

2. **Practice Module (85% Complete)**
   - Question bank complete
   - Mock test system complete
   - Daily challenge in testing
   - Analytics in development

3. **Syllabus Module (90% Complete)**
   - Subject management complete
   - Topic tracking complete
   - Progress tracking in beta
   - Revision system planned

4. **Profile Module (75% Complete)**
   - Basic settings complete
   - User preferences complete
   - Advanced analytics in development
   - Achievements planned

## Module Implementation Details

### 1. Study Features

#### Flashcard System
```kotlin
data class Flashcard(
    val id: Long,
    val topicId: Long,
    val front: String,
    val back: String,
    val tags: List<String>,
    val difficulty: Difficulty,
    val nextReview: LocalDateTime,
    val reviewCount: Int
)

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}
```

**Requirements:**
- Spaced repetition algorithm
- Progress tracking
- Custom deck creation
- Offline support
- Analytics integration

#### Mind Map System
```kotlin
data class MindMap(
    val id: Long,
    val topicId: Long,
    val title: String,
    val nodes: List<Node>,
    val connections: List<Connection>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
```

**Requirements:**
- Node management
- Connection handling
- Export/Import support
- Revision tracking
- Multi-device sync

### 2. Practice Features

#### Question Bank
```kotlin
data class Question(
    val id: Long,
    val text: String,
    val options: List<String>,
    val correctAnswer: Int,
    val explanation: String,
    val difficulty: Difficulty,
    val tags: List<String>
)
```

**Requirements:**
- Topic categorization
- Difficulty levels
- Answer validation
- Performance tracking
- Solution explanations

#### Mock Tests
```kotlin
data class MockTest(
    val id: Long,
    val title: String,
    val questions: List<Question>,
    val duration: Duration,
    val difficulty: Difficulty,
    val instructions: String
)
```

**Requirements:**
- Timer management
- Answer validation
- Score calculation
- Analysis report
- Performance history

### 3. Syllabus Features

#### Topic Management
```kotlin
data class Topic(
    val id: Long,
    val subjectId: Long,
    val name: String,
    val description: String,
    val importance: Importance,
    val status: Status,
    val resources: List<Resource>
)

enum class Importance {
    HIGH,
    MEDIUM,
    LOW
}

enum class Status {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    REVISION_DUE
}
```

**Requirements:**
- Progress tracking
- Resource management
- Revision scheduling
- Analytics integration
- Multiple exam types support

#### Progress Tracking
```kotlin
data class Progress(
    val topicId: Long,
    val prelimsProgress: Float,
    val mainsProgress: Float,
    val lastStudied: LocalDateTime,
    val confidence: Float,
    val revisionsDue: Int
)
```

**Requirements:**
- Separate tracking for Prelims/Mains
- Confidence assessment
- Study time tracking
- Revision management
- Analytics generation

## Firebase Integration

UPSCMate integrates Firebase services to provide cloud capabilities while maintaining the app's strong offline-first approach.

### Integration Components

1. **Authentication**
   - Google Sign-in and Phone OTP login options
   - Secure authentication with minimal user friction
   - Seamless transition between authentication states

2. **Cloud Data Synchronization**
   - Study sessions and progress data backed up to Firestore
   - Two-way sync between local Room database and Firestore
   - User data partitioning for security and privacy

3. **Push Notifications**
   - Study reminders based on user schedules
   - New content and feature announcements
   - Topic-based subscription for personalized notifications

### Basic Implementation

```kotlin
// Basic auth functionality
class FirebaseAuthRepository @Inject constructor() {
    private val auth = FirebaseAuth.getInstance()
    
    fun loginWithGoogle(credential: AuthCredential): Flow<Result<FirebaseUser>> = flow<Result<FirebaseUser>> {
        emit(Result.Loading)
        try {
            val authResult = auth.signInWithCredential(credential).await()
            emit(Result.Success(authResult.user))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }
    
    fun loginWithPhone(verificationId: String, otp: String): Flow<Result<FirebaseUser>> = flow<Result<FirebaseUser>> {
        emit(Result.Loading)
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, otp)
            val authResult = auth.signInWithCredential(credential).await()
            emit(Result.Success(authResult.user))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }
}
```

### Data Synchronization

```kotlin
class FirestoreRepository @Inject constructor() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    suspend fun saveStudySession(sessionId: String, session: StudySessionEntity) {
        val userId = auth.currentUser?.uid ?: return
        val sessionMap = mapOf(
            "sessionId" to sessionId,
            "startTime" to session.startTimeMillis,
            "duration" to session.durationMillis,
            "type" to session.sessionType,
            "completed" to session.completed,
            "timestamp" to System.currentTimeMillis()
        )
        
        db.collection("users")
            .document(userId)
            .collection("study_sessions")
            .document(sessionId)
            .set(sessionMap)
    }
    
    fun getStudySessions(): Flow<List<StudySessionEntity>> = callbackFlow<List<StudySessionEntity>> {
        val userId = auth.currentUser?.uid ?: return@callbackFlow close()
        
        val listener = db.collection("users")
            .document(userId)
            .collection("study_sessions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val sessions = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        StudySessionEntity(
                            sessionId = doc.getString("sessionId") ?: return@mapNotNull null,
                            startTimeMillis = doc.getLong("startTime") ?: return@mapNotNull null,
                            durationMillis = doc.getLong("duration") ?: return@mapNotNull null,
                            sessionType = doc.getString("type") ?: return@mapNotNull null,
                            completed = doc.getBoolean("completed") ?: false
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                
                trySend(sessions)
            }
            
        awaitClose { listener.remove() }
    }
}
```

### Notification Handling

```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Extract notification data
        val title = remoteMessage.notification?.title ?: "UPSCMate"
        val body = remoteMessage.notification?.body ?: ""
        val data = remoteMessage.data
        
        // Create and display notification
        createNotificationChannel()
        showNotification(title, body, data)
    }
    
    override fun onNewToken(token: String) {
        // Store new FCM token
        saveTokenToDatabase(token)
    }
}
```

## Component Guidelines

### UI Components Organization

UI components are organized by feature and purpose. Follow these guidelines when creating or modifying components:

### 1. Screen Organization

```kotlin
sealed class Screen(val route: String) {
    object Study : Screen("study")
    object Practice : Screen("practice")
    object Syllabus : Screen("syllabus")
    object Profile : Screen("profile")
    
    // Feature-specific screens
    object Timer : Screen("study/timer")
    object Notes : Screen("study/notes")
    object Flashcards : Screen("study/flashcards")
    object MindMaps : Screen("study/mindmaps")
}
```

### 2. Screen Implementation

```kotlin
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel(),
    navigator: Navigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    when (val state = uiState) {
        is UiState.Loading -> LoadingIndicator()
        is UiState.Success -> SuccessContent(state.data)
        is UiState.Error -> ErrorContent(state.message)
    }
}
```

### 3. Common Components

For shared components, follow these guidelines:

1. **Place shared components in the appropriate directory:**
   - Generic components: `ui/components/common/`
   - Feature-specific reusable components: `ui/components/feature/`

2. **Document components thoroughly:**
   - Purpose
   - Available parameters
   - Expected behavior
   - Example usage

3. **Create preview functions:**
   ```kotlin
   @Preview(showBackground = true)
   @Composable
   private fun ComponentPreview() {
       UPSCMateTheme {
           MyComponent(
               title = "Example Title",
               description = "Example description text"
           )
       }
   }
   ```

## Troubleshooting & Known Issues

### Current Issues

1. **Topic Progress Tracking**
   - Issue: Progress updates not persisting
   - Status: Under investigation
   - Workaround: Manual refresh after updates

2. **Mock Test Timer**
   - Issue: Timer stops in background
   - Status: Fix in progress
   - Workaround: Keep app in foreground

3. **Flashcard Sync**
   - Issue: Occasional sync conflicts
   - Status: Implementing resolution
   - Workaround: Manual sync button added

### Action Items

1. **Bug Fixes**
   - [ ] Fix progress persistence
   - [ ] Implement background timer
   - [ ] Resolve sync conflicts
   - [ ] Address memory leaks

2. **Performance Improvements**
   - [ ] Optimize database queries
   - [ ] Implement caching
   - [ ] Reduce network calls
   - [ ] Improve UI responsiveness

3. **Feature Enhancements**
   - [ ] Add offline support
   - [ ] Implement data backup
   - [ ] Add multi-device sync
   - [ ] Enhance analytics

### Common Troubleshooting Tips

1. **Database Issues**
   - Clear app data and reinstall if schema conflicts occur
   - Use Room Inspector to verify table structure
   - Check migration scripts for errors

2. **UI Issues**
   - Use Layout Inspector to debug UI problems
   - Check for recomposition issues with `remember` and `derivedStateOf`
   - Verify theme and style consistency

3. **Network Issues**
   - Implement proper offline handling
   - Use retry mechanisms for network operations
   - Add proper error states and user feedback