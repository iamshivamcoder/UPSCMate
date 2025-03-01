# Testing Implementation Guide

## Table of Contents
1. [Test Structure](#test-structure)
2. [Unit Tests](#unit-tests)
3. [Integration Tests](#integration-tests)
4. [UI Tests](#ui-tests)
5. [Test Utilities](#test-utilities)

## Test Structure

Your test classes should mirror your main source code structure:

```
src/
├── test/                           # Unit Tests
│   └── java/com/example/upscmate/
│       ├── data/
│       │   ├── repository/
│       │   │   ├── study/
│       │   │   │   ├── StudySessionRepositoryTest.kt
│       │   │   │   ├── NotesRepositoryTest.kt
│       │   │   │   └── FlashcardRepositoryTest.kt
│       │   │   ├── practice/
│       │   │   └── syllabus/
│       │   └── database/
│       │       ├── dao/
│       │       │   ├── StudySessionDaoTest.kt
│       │       │   ├── NotesDaoTest.kt
│       │       │   └── FlashcardDaoTest.kt
│       │       └── converter/
│       │           ├── DateConverterTest.kt
│       │           └── EnumConvertersTest.kt
│       ├── domain/
│       │   └── usecase/
│       │       ├── study/
│       │       │   ├── StartStudySessionUseCaseTest.kt
│       │       │   └── CreateNoteUseCaseTest.kt
│       │       └── practice/
│       └── ui/
│           └── viewmodel/
│               ├── study/
│               │   ├── StudyViewModelTest.kt
│               │   └── NotesViewModelTest.kt
│               └── practice/
│
└── androidTest/                    # Instrumented Tests
    └── java/com/example/upscmate/
        ├── data/
        │   └── database/
        │       └── dao/
        │           ├── StudySessionDaoTest.kt
        │           └── NotesDaoTest.kt
        └── ui/
            └── screen/
                ├── study/
                │   ├── StudyScreenTest.kt
                │   └── NotesScreenTest.kt
                └── practice/
```

## Unit Tests

### Base Test Class
Use this template for unit tests:

```kotlin
abstract class BaseTest {
    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()
    
    protected val testDispatcher = StandardTestDispatcher()
    protected val testScope = TestScope(testDispatcher)
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
```

### Test Rules
```kotlin
class MainCoroutineRule(
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }
    
    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

### Repository Tests
```kotlin
@RunWith(MockitoJUnitRunner::class)
class StudySessionRepositoryTest : BaseTest() {
    
    @Mock
    private lateinit var dao: StudySessionDao
    
    @Mock
    private lateinit var mapper: StudySessionMapper
    
    private lateinit var repository: StudySessionRepository
    
    @Before
    fun setUp() {
        super.setup()
        repository = StudySessionRepositoryImpl(dao, mapper, testDispatcher)
    }
    
    @Test
    fun `when getting session by id, returns mapped domain model`() = runTest {
        // Given
        val id = 1L
        val entity = createTestEntity(id)
        val domain = createTestDomain(id)
        
        whenever(dao.getById(id)).thenReturn(entity)
        whenever(mapper.mapToDomain(entity)).thenReturn(domain)
        
        // When
        val result = repository.get(id)
        
        // Then
        assertEquals(domain, result)
        verify(dao).getById(id)
        verify(mapper).mapToDomain(entity)
    }
    
    private fun createTestEntity(id: Long) = StudySessionEntity(
        id = id,
        startTime = System.currentTimeMillis(),
        duration = 1800000, // 30 minutes
        type = "FOCUS",
        topicId = 1L,
        status = "IN_PROGRESS"
    )
    
    private fun createTestDomain(id: Long) = StudySession(
        id = id,
        startTime = LocalDateTime.now(),
        duration = Duration.ofMinutes(30),
        type = SessionType.FOCUS,
        topicId = 1L,
        status = SessionStatus.IN_PROGRESS
    )
}
```

### Use Case Tests
```kotlin
@RunWith(MockitoJUnitRunner::class)
class StartStudySessionUseCaseTest : BaseTest() {
    
    @Mock
    private lateinit var repository: StudySessionRepository
    
    private lateinit var useCase: StartStudySessionUseCase
    
    @Before
    fun setUp() {
        super.setup()
        useCase = StartStudySessionUseCase(repository)
    }
    
    @Test
    fun `when executing use case, creates and returns new session`() = runTest {
        // Given
        val params = StartStudySessionParams(
            duration = Duration.ofMinutes(30),
            type = SessionType.FOCUS,
            topicId = 1L
        )
        val session = StudySession(
            id = 1L,
            startTime = LocalDateTime.now(),
            duration = params.duration,
            type = params.type,
            topicId = params.topicId,
            status = SessionStatus.IN_PROGRESS
        )
        
        whenever(repository.insert(any())).thenReturn(1L)
        whenever(repository.get(1L)).thenReturn(session)
        
        // When
        val result = useCase.execute(params)
        
        // Then
        assertEquals(session, result)
        verify(repository).insert(any())
        verify(repository).get(1L)
    }
}
```

### ViewModel Tests
```kotlin
@RunWith(MockitoJUnitRunner::class)
class StudyViewModelTest : BaseTest() {
    
    @Mock
    private lateinit var startStudySessionUseCase: StartStudySessionUseCase
    
    @Mock
    private lateinit var getStudySessionsUseCase: GetStudySessionsUseCase
    
    private lateinit var viewModel: StudyViewModel
    
    @Before
    fun setUp() {
        super.setup()
        viewModel = StudyViewModel(
            startStudySessionUseCase,
            getStudySessionsUseCase
        )
    }
    
    @Test
    fun `when starting session, updates UI state accordingly`() = runTest {
        // Given
        val params = StartStudySessionParams(
            duration = Duration.ofMinutes(30),
            type = SessionType.FOCUS,
            topicId = 1L
        )
        val session = StudySession(
            id = 1L,
            startTime = LocalDateTime.now(),
            duration = params.duration,
            type = params.type,
            topicId = params.topicId,
            status = SessionStatus.IN_PROGRESS
        )
        
        whenever(startStudySessionUseCase(params)).thenReturn(
            flow {
                emit(Result.Loading)
                emit(Result.Success(session))
            }
        )
        
        // When
        viewModel.startSession(params.duration, params.type, params.topicId)
        
        // Then
        assertEquals(StudyUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()
        assertEquals(StudyUiState.SessionStarted(session), viewModel.uiState.value)
    }
}
```

## Integration Tests

### Room Database Tests
```kotlin
@RunWith(AndroidJUnit4::class)
class StudySessionDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: StudySessionDao
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        dao = database.studySessionDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertAndRetrieveSession() = runBlocking {
        // Given
        val session = StudySessionEntity(
            startTime = System.currentTimeMillis(),
            duration = 1800000,
            type = "FOCUS",
            topicId = 1L,
            status = "IN_PROGRESS"
        )
        
        // When
        val id = dao.insert(session)
        val retrieved = dao.getById(id)
        
        // Then
        assertNotNull(retrieved)
        assertEquals(session.copy(id = id), retrieved)
    }
    
    @Test
    fun getSessionsByDate() = runBlocking {
        // Given
        val now = System.currentTimeMillis()
        val session1 = StudySessionEntity(
            startTime = now,
            duration = 1800000,
            type = "FOCUS",
            topicId = 1L,
            status = "IN_PROGRESS"
        )
        val session2 = StudySessionEntity(
            startTime = now - 86400000, // Yesterday
            duration = 1800000,
            type = "FOCUS",
            topicId = 1L,
            status = "COMPLETED"
        )
        
        dao.insert(session1)
        dao.insert(session2)
        
        // When
        val todaySessions = dao.getByDate(
            now - (now % 86400000),
            now - (now % 86400000) + 86400000
        ).first()
        
        // Then
        assertEquals(1, todaySessions.size)
        assertEquals(session1.startTime, todaySessions[0].startTime)
    }
}
```

## UI Tests

### Screen Tests
```kotlin
@RunWith(AndroidJUnit4::class)
class StudyScreenTest {
    
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()
    
    @Before
    fun setUp() {
        hiltRule.inject()
    }
    
    @Test
    fun displayLoadingState() {
        // Given
        val viewModel = FakeStudyViewModel()
        viewModel.setLoadingState()
        
        // When
        composeTestRule.setContent {
            StudyScreen(viewModel = viewModel)
        }
        
        // Then
        composeTestRule
            .onNodeWithTag("loading_indicator")
            .assertIsDisplayed()
    }
    
    @Test
    fun displayStudySession() {
        // Given
        val viewModel = FakeStudyViewModel()
        val session = StudySession(
            id = 1L,
            startTime = LocalDateTime.now(),
            duration = Duration.ofMinutes(30),
            type = SessionType.FOCUS,
            topicId = 1L,
            status = SessionStatus.IN_PROGRESS
        )
        viewModel.setSession(session)
        
        // When
        composeTestRule.setContent {
            StudyScreen(viewModel = viewModel)
        }
        
        // Then
        composeTestRule
            .onNodeWithText("30:00")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithTag("pause_button")
            .assertIsEnabled()
            .performClick()
        
        verify(viewModel).pauseSession()
    }
}
```

## Test Utilities

### Fake Repositories
```kotlin
class FakeStudySessionRepository : StudySessionRepository {
    private val sessions = mutableMapOf<Long, StudySession>()
    private var nextId = 1L
    
    override suspend fun get(id: Long): StudySession? =
        sessions[id]
    
    override suspend fun getAll(): Flow<List<StudySession>> =
        flow { emit(sessions.values.toList()) }
    
    override suspend fun insert(item: StudySession): Long {
        val id = nextId++
        sessions[id] = item.copy(id = id)
        return id
    }
    
    override suspend fun update(item: StudySession) {
        sessions[item.id] = item
    }
    
    override suspend fun delete(id: Long) {
        sessions.remove(id)
    }
    
    override fun getByDate(date: LocalDate): Flow<List<StudySession>> =
        flow {
            emit(sessions.values.filter {
                it.startTime.toLocalDate() == date
            })
        }
    
    override fun getByTopic(topicId: Long): Flow<List<StudySession>> =
        flow {
            emit(sessions.values.filter {
                it.topicId == topicId
            })
        }
}
```

### Test Data Builders
```kotlin
object TestData {
    fun createStudySession(
        id: Long = 1L,
        startTime: LocalDateTime = LocalDateTime.now(),
        duration: Duration = Duration.ofMinutes(30),
        type: SessionType = SessionType.FOCUS,
        topicId: Long = 1L,
        status: SessionStatus = SessionStatus.IN_PROGRESS
    ) = StudySession(
        id = id,
        startTime = startTime,
        duration = duration,
        type = type,
        topicId = topicId,
        status = status
    )
    
    fun createNote(
        id: Long = 1L,
        title: String = "Test Note",
        content: String = "Test Content",
        topicId: Long = 1L,
        tags: List<String> = listOf("test")
    ) = Note(
        id = id,
        title = title,
        content = content,
        topicId = topicId,
        tags = tags
    )
}
```

### Test Dispatchers
```kotlin
class TestDispatcherProvider : CoroutineDispatcherProvider {
    private val testDispatcher = StandardTestDispatcher()
    
    override val main: CoroutineDispatcher = testDispatcher
    override val io: CoroutineDispatcher = testDispatcher
    override val default: CoroutineDispatcher = testDispatcher
}
```

### Common Test Rules
```kotlin
@HiltAndroidTest
class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        return super.newApplication(
            cl,
            HiltTestApplication::class.java.name,
            context
        )
    }
}
```