# UPSCMate Architecture Guide

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Directory Structure](#directory-structure)
4. [Data Layer](#data-layer)
5. [Domain Layer](#domain-layer)
6. [Presentation Layer](#presentation-layer)
7. [Dependency Injection](#dependency-injection)
8. [Technical Stack](#technical-stack)
9. [Data Flow & Persistence](#data-flow--persistence)

## Project Overview

UPSCMate is a comprehensive UPSC preparation app that integrates multiple study approaches with intelligent progress tracking. The app follows a modular architecture with clean architecture principles and strong feature interconnectivity.

### Key Features
- Study session tracking with Pomodoro timer
- Notes management with rich text editing
- Flashcard system with spaced repetition
- Practice tests and questions
- Syllabus tracking and progress monitoring
- Analytics and performance tracking

### Development Philosophy
- Clean Architecture principles
- MVVM pattern
- Reactive programming
- Offline-first approach
- Data-driven decisions
- User-centric design

## Architecture

UPSCMate follows the Clean Architecture pattern with a layer-based approach:

### Module Structure
```
app/
├── data/                  # Data Layer
│   ├── database/         # Local Storage
│   ├── repository/       # Data Access
│   ├── preferences/      # User Preferences
│   └── remote/           # Remote Data
├── domain/               # Business Logic
│   ├── model/           # Domain Models
│   ├── usecase/         # Use Cases
│   └── mapper/          # Model Mappers
└── ui/                   # Presentation Layer
    ├── screens/         # Main Screens
    ├── components/      # UI Components
    ├── viewmodel/       # ViewModels
    └── theme/           # UI Theme
```

### Key Components
1. **Data Layer**
   - Room Database for local storage
   - Repository pattern for data access
   - DataStore for preferences
   - Firebase for remote data

2. **Domain Layer**
   - Business logic encapsulation
   - Use case pattern
   - Clean Architecture principles
   - Domain model isolation

3. **UI Layer**
   - MVVM architecture
   - Jetpack Compose UI
   - Material 3 design
   - State management

## Directory Structure

### Detailed Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/upscmate/
│   │   │   ├── data/                    # Data Layer
│   │   │   │   ├── database/            # Local Database
│   │   │   │   │   ├── dao/            # Database Access Objects
│   │   │   │   │   │   ├── study/      # ✅ Existing
│   │   │   │   │   │   │   ├── StudySessionDao.kt
│   │   │   │   │   │   │   ├── NotesDao.kt
│   │   │   │   │   │   │   └── FlashcardDao.kt
│   │   │   │   │   │   ├── practice/   # ✅ Existing
│   │   │   │   │   │   │   ├── QuestionDao.kt
│   │   │   │   │   │   │   ├── MockTestDao.kt 🔄
│   │   │   │   │   │   │   └── UserAnswerDao.kt
│   │   │   │   │   │   ├── syllabus/   # ✅ Existing
│   │   │   │   │   │   │   ├── SubjectDao.kt
│   │   │   │   │   │   │   ├── TopicDao.kt
│   │   │   │   │   │   │   └── ResourceDao.kt
│   │   │   │   │   │   └── profile/    # ✅ Existing
│   │   │   │   │   │       ├── UserProfileDao.kt
│   │   │   │   │   │       └── UserPreferencesDao.kt
│   │   │   │   │   │
│   │   │   │   │   ├── entity/         # Database Entities
│   │   │   │   │   │   ├── study/      # ✅ Existing
│   │   │   │   │   │   │   ├── StudySessionEntity.kt
│   │   │   │   │   │   │   ├── NoteEntity.kt
│   │   │   │   │   │   │   └── FlashcardEntity.kt
│   │   │   │   │   │   ├── practice/   # ✅ Existing
│   │   │   │   │   │   │   ├── QuestionEntity.kt
│   │   │   │   │   │   │   ├── MockTestEntity.kt 🔄
│   │   │   │   │   │   │   └── UserAnswerEntity.kt
│   │   │   │   │   │   ├── syllabus/   # ✅ Existing
│   │   │   │   │   │   │   ├── SubjectEntity.kt
│   │   │   │   │   │   │   ├── TopicEntity.kt
│   │   │   │   │   │   │   └── ResourceEntity.kt
│   │   │   │   │   │   └── profile/    # ✅ Existing
│   │   │   │   │   │       ├── UserProfileEntity.kt
│   │   │   │   │   │       └── UserPreferencesEntity.kt
│   │   │   │   │   │
│   │   │   │   │   ├── relations/      # Entity Relations
│   │   │   │   │   │   ├── TopicWithQuestions.kt
│   │   │   │   │   │   ├── SubjectWithTopics.kt
│   │   │   │   │   │   └── UserWithSessions.kt
│   │   │   │   │   │
│   │   │   │   │   ├── converter/      # Type Converters
│   │   │   │   │   │   ├── DateConverter.kt
│   │   │   │   │   │   ├── EnumConverters.kt
│   │   │   │   │   │   └── ListConverters.kt
│   │   │   │   │   │
│   │   │   │   │   └── AppDatabase.kt  # Database Configuration
│   │   │   │   │
│   │   │   │   ├── repository/         # Repositories
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── StudySessionRepository.kt
│   │   │   │   │   │   ├── NotesRepository.kt
│   │   │   │   │   │   └── FlashcardRepository.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── QuestionRepository.kt
│   │   │   │   │   │   ├── MockTestRepository.kt 🔄
│   │   │   │   │   │   └── UserAnswerRepository.kt
│   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   ├── SubjectRepository.kt
│   │   │   │   │   │   ├── TopicRepository.kt
│   │   │   │   │   │   └── ResourceRepository.kt
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── UserProfileRepository.kt
│   │   │   │   │       └── UserPreferencesRepository.kt
│   │   │   │   │
│   │   │   │   ├── preferences/        # SharedPreferences
│   │   │   │   │   ├── UserPreferences.kt
│   │   │   │   │   └── AppSettings.kt
│   │   │   │   │
│   │   │   │   └── remote/             # Remote Data Sources
│   │   │   │       ├── api/
│   │   │   │       │   ├── AuthApi.kt
│   │   │   │       │   ├── StudyApi.kt
│   │   │   │       │   └── SyncApi.kt
│   │   │   │       └── firebase/
│   │   │   │           ├── FirebaseAuth.kt
│   │   │   │           ├── FirebaseStorage.kt
│   │   │   │           └── FirebaseSync.kt
│   │   │   │
│   │   │   ├── domain/                 # Domain Layer
│   │   │   │   ├── model/              # Domain Models
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── StudySession.kt
│   │   │   │   │   │   ├── Note.kt
│   │   │   │   │   │   └── Flashcard.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── Question.kt
│   │   │   │   │   │   ├── MockTest.kt 🔄
│   │   │   │   │   │   └── UserAnswer.kt
│   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   ├── Subject.kt
│   │   │   │   │   │   ├── Topic.kt
│   │   │   │   │   │   └── Resource.kt
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── UserProfile.kt
│   │   │   │   │       └── UserPreferences.kt
│   │   │   │   │
│   │   │   │   ├── usecase/            # Use Cases
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── StartStudySessionUseCase.kt
│   │   │   │   │   │   ├── CreateNoteUseCase.kt
│   │   │   │   │   │   └── ReviewFlashcardsUseCase.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── GetQuestionsUseCase.kt
│   │   │   │   │   │   ├── SubmitAnswerUseCase.kt
│   │   │   │   │   │   └── AnalyzePerformanceUseCase.kt
│   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   ├── GetSubjectsUseCase.kt
│   │   │   │   │   │   ├── UpdateTopicProgressUseCase.kt
│   │   │   │   │   │   └── TrackSyllabusProgressUseCase.kt
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── UpdateProfileUseCase.kt
│   │   │   │   │       └── SavePreferencesUseCase.kt
│   │   │   │   │
│   │   │   │   └── mapper/             # Model Mappers
│   │   │   │       ├── StudyMapper.kt
│   │   │   │       ├── PracticeMapper.kt
│   │   │   │       ├── SyllabusMapper.kt
│   │   │   │       └── ProfileMapper.kt
│   │   │   │
│   │   │   └── ui/                     # UI Layer
│   │   │       ├── screens/            # Main Screens
│   │   │       ├── components/         # Reusable Components
│   │   │       ├── viewmodel/          # ViewModels
│   │   │       ├── navigation/         # Navigation
│   │   │       └── theme/              # Theme
│   │   │
│   │   └── res/                        # Resources
│   │       ├── drawable/               # Images
│   │       ├── values/                 # Strings, Colors, etc.
│   │       └── xml/                    # XML Resources
│   │
│   └── test/                           # Tests
│       ├── java/
│       │   └── com/example/upscmate/
│       │       ├── data/
│       │       │   └── repository/
│       │       │       └── FeatureRepositoryTest.kt
│       │       ├── domain/
│       │       │   └── usecase/
│       │       │       └── FeatureUseCaseTest.kt
│       │       └── ui/
│       │           └── viewmodel/
│       │               └── FeatureViewModelTest.kt
│       └── resources/                  # Test Resources
```

### Directory Rules
- Every feature must have its own directory under each layer
- Shared code goes in `common` package under respective layer
- Follow exact naming patterns:
  - Files: PascalCase (e.g., `StudySession.kt`)
  - Directories: lowercase (e.g., `study/`)
  - Resources: lowercase_with_underscores
  - Tests: mirror main source structure

## Data Layer

The Data layer is responsible for providing data to the application from various sources like local database, network, or preferences.

### Room Database Configuration

```kotlin
@Database(
    entities = [
        StudySessionEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
        QuestionEntity::class,
        TestEntity::class,
        UserAnswerEntity::class,
        SubjectEntity::class,
        TopicEntity::class,
        ResourceEntity::class,
        UserProfileEntity::class,
        UserPreferencesEntity::class
    ],
    version = DATABASE_VERSION,
    exportSchema = true
)
@TypeConverters(
    DateConverter::class,
    EnumConverters::class,
    ListConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studySessionDao(): StudySessionDao
    abstract fun noteDao(): NoteDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun questionDao(): QuestionDao
    abstract fun testDao(): TestDao
    abstract fun userAnswerDao(): UserAnswerDao
    abstract fun subjectDao(): SubjectDao
    abstract fun topicDao(): TopicDao
    abstract fun resourceDao(): ResourceDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        const val DATABASE_NAME = "upscmate_db"
        const val DATABASE_VERSION = 1
    }
}
```

### Repository Implementation
Repositories are the bridge between the data and domain layers. They abstract the data sources and provide a clean API for the domain layer:

```kotlin
interface FeatureRepository {
    fun getAll(): Flow<List<Feature>>
    suspend fun getById(id: Long): Feature?
    suspend fun insert(feature: Feature): Long
    suspend fun update(feature: Feature)
    suspend fun delete(feature: Feature)
}

@Singleton
class FeatureRepositoryImpl @Inject constructor(
    private val dao: FeatureDao,
    private val mapper: FeatureMapper
) : FeatureRepository {
    override fun getAll(): Flow<List<Feature>> =
        dao.getAll().map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
        
    override suspend fun getById(id: Long): Feature? =
        dao.getById(id)?.let { mapper.mapToDomain(it) }
        
    override suspend fun insert(feature: Feature): Long =
        dao.insert(mapper.mapToEntity(feature))
        
    override suspend fun update(feature: Feature) =
        dao.update(mapper.mapToEntity(feature))
        
    override suspend fun delete(feature: Feature) =
        dao.delete(mapper.mapToEntity(feature))
}
```

## Domain Layer

The Domain layer contains the business logic of the application. It's independent of other layers and defines what the application does.

### Entity Models
```kotlin
data class StudySession(
    val id: Long,
    val topicId: Long,
    val type: SessionType,
    val duration: Long,
    val progress: Float,
    val createdAt: Long
)

enum class SessionType {
    NORMAL,
    POMODORO,
    REVIEW
}
```

### Use Cases
```kotlin
class FeatureUseCase @Inject constructor(
    private val repository: FeatureRepository
) {
    suspend operator fun invoke(params: Params): Result<Feature> = runCatching {
        repository.getFeatureById(params.id)
    }

    data class Params(val id: Long)
}
```

## Presentation Layer

The Presentation layer is responsible for showing data to the user and handling user interactions. It follows the MVVM pattern using Jetpack Compose.

### ViewModel Implementation
```kotlin
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val featureUseCase: FeatureUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<FeatureUiState>(FeatureUiState.Initial)
    val uiState: StateFlow<FeatureUiState> = _uiState.asStateFlow()

    fun onEvent(event: FeatureEvent) {
        when (event) {
            is FeatureEvent.Load -> loadData()
            is FeatureEvent.Action -> performAction()
        }
    }
    
    private fun loadData() {
        viewModelScope.launch {
            featureUseCase(Unit)
                .onStart { _uiState.value = FeatureUiState.Loading }
                .catch { e -> _uiState.value = FeatureUiState.Error(e.message.orEmpty()) }
                .collect { data ->
                    _uiState.value = FeatureUiState.Success(data)
                }
        }
    }
}
```

### Compose UI Implementation
```kotlin
@Composable
fun FeatureScreen(
    modifier: Modifier = Modifier,
    viewModel: FeatureViewModel = hiltViewModel(),
    navigator: Navigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    FeatureContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}
```

## Dependency Injection

Hilt is used for dependency injection throughout the application.

### Module Example
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME
    ).build()

    @Provides
    @Singleton
    fun provideStudySessionDao(db: AppDatabase) = db.studySessionDao()

    // ... other DAOs
}
```

## Technical Stack

### Core Technologies
- **Kotlin**: Primary language
- **Jetpack Compose**: UI framework
- **Room**: Local database
- **Hilt**: Dependency injection
- **Coroutines**: Async programming
- **Flow**: Reactive streams
- **Firebase**: Cloud services

### Architecture Components
- **ViewModel**: UI state management
- **Navigation**: Screen navigation
- **DataStore**: Preferences storage
- **WorkManager**: Background tasks
- **MLKit**: Machine learning features

## Data Flow & Persistence

### Local Storage
1. **Room Database**
   - Entity relationships
   - Type converters
   - Migration handling
   - Index optimization

2. **DataStore**
   - User preferences
   - App settings
   - Secure storage
   - Migration from SharedPreferences

### Cloud Integration
1. **Firebase**
   - Authentication
   - Cloud Firestore
   - Storage
   - Analytics

2. **Sync Strategy**
   - Offline-first
   - Conflict resolution
   - Delta updates
   - Background sync

### Performance Considerations

1. **Database**
   - Use appropriate indices for performance
   - Optimize queries with proper joins and relations
   - Implement paging for large data sets
   - Handle migrations properly

2. **UI**
   - Minimize recomposition
   - Use LaunchedEffect properly
   - Implement proper state management
   - Handle configuration changes

3. **Memory**
   - Implement proper lifecycle management
   - Clean up resources
   - Handle large data efficiently
   - Use appropriate coroutine scopes