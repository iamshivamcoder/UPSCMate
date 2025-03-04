# UPSCMate Testing & UI Implementation Guide

## Table of Contents
1. [UI Architecture](#ui-architecture)
2. [Component System](#component-system)
3. [Navigation & User Flows](#navigation--user-flows)
4. [Testing Strategy](#testing-strategy)
5. [UI State Management](#ui-state-management)
6. [Firebase Integration](#firebase-integration)
7. [Testing Implementation](#testing-implementation)
8. [Performance Considerations](#performance-considerations)

## UI Architecture

### Component Organization

The UI layer follows a structured hierarchy:

```
ui/
├── screens/          # Main screens
│   ├── study/        # Study module screens
│   ├── practice/     # Practice module screens
│   ├── syllabus/     # Syllabus module screens
│   └── profile/      # Profile module screens
├── components/       # Reusable components
│   ├── common/       # Generic components
│   ├── study/        # Study-specific components
│   ├── practice/     # Practice-specific components
│   └── syllabus/     # Syllabus-specific components
├── viewmodel/        # ViewModels for each feature
├── navigation/       # Navigation configuration
└── theme/            # Theme and styling
```

### Screen Architecture Pattern

All screens should follow this pattern for consistency:

```kotlin
@Composable
fun FeatureScreen(
    modifier: Modifier = Modifier,
    viewModel: FeatureViewModel = hiltViewModel(),
    navigator: Navigator
) {
    // State Collection
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // UI Layout
    Scaffold(
        topBar = { FeatureTopBar() },
        bottomBar = { FeatureBottomBar() }
    ) { padding ->
        FeatureContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = modifier.padding(padding)
        )
    }
}

@Composable
private fun FeatureContent(
    uiState: UiState,
    onEvent: (UiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is UiState.Loading -> LoadingState()
            is UiState.Success -> SuccessState(uiState.data)
            is UiState.Error -> ErrorState(uiState.message)
        }
    }
}
```

### ViewModel Pattern

ViewModels follow this structure to manage UI state:

```kotlin
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val useCases: FeatureUseCases,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Initial)
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun onEvent(event: UiEvent) {
        when (event) {
            is UiEvent.Refresh -> loadData()
            is UiEvent.Action -> performAction(event.data)
            is UiEvent.Navigate -> handleNavigation(event.route)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            
            useCases.getData()
                .catch { error -> 
                    _uiState.value = UiState.Error(error.message)
                }
                .collect { data ->
                    _uiState.value = UiState.Success(data)
                }
        }
    }
}
```

## Component System

### Core Components

#### 1. Loading State

```kotlin
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    message: String? = null
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
```

#### 2. Error State

```kotlin
@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
```

#### 3. Buttons

```kotlin
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !loading,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(text = text)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled
    ) {
        Text(text = text)
    }
}
```

#### 4. Cards

```kotlin
@Composable
fun ItemCard(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

### Feature-Specific Components

#### 1. Study Timer

```kotlin
@Composable
fun StudyTimer(
    remainingTime: Duration,
    totalDuration: Duration,
    onPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatDuration(remainingTime),
            style = MaterialTheme.typography.displayLarge
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        LinearProgressIndicator(
            progress = { remainingTime.seconds.toFloat() / totalDuration.seconds },
            modifier = Modifier.fillMaxWidth(0.8f)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(onClick = onPause) {
                Text("Pause")
            }
            
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("End Session")
            }
        }
    }
}
```

#### 2. Flashcard Component

```kotlin
@Composable
fun Flashcard(
    front: String,
    back: String,
    onFlip: () -> Unit,
    isFlipped: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.5f)
            .clickable(onClick = onFlip),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        AnimatedContent(
            targetState = isFlipped,
            transitionSpec = {
                slideInHorizontally { width -> width } with
                    slideOutHorizontally { width -> -width }
            }
        ) { flipped ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (flipped) back else front,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
```

## Navigation & User Flows

### Navigation Setup

```kotlin
sealed class Screen(val route: String) {
    // Main navigation
    object Study : Screen("study")
    object Practice : Screen("practice")
    object Syllabus : Screen("syllabus")
    object Profile : Screen("profile")
    
    // Study module
    object Timer : Screen("study/timer")
    object Notes : Screen("study/notes")
    object Flashcards : Screen("study/flashcards")
    object MindMaps : Screen("study/mindmaps")
    
    // Practice module
    object Questions : Screen("practice/questions")
    object MockTest : Screen("practice/mock_test")
    object DailyChallenge : Screen("practice/daily_challenge")
    
    // Syllabus module
    object SyllabusOverview : Screen("syllabus/overview")
    object SubjectDetail : Screen("syllabus/subject/{subjectId}") {
        fun createRoute(subjectId: Long) = "syllabus/subject/$subjectId"
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route
    ) {
        // Main navigation routes
        composable(Screen.Study.route) {
            StudyScreen(navigator = AppNavigator(navController))
        }
        
        composable(Screen.Practice.route) {
            PracticeScreen(navigator = AppNavigator(navController))
        }
        
        composable(Screen.Syllabus.route) {
            SyllabusScreen(navigator = AppNavigator(navController))
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(navigator = AppNavigator(navController))
        }
        
        // Study module routes
        composable(Screen.Timer.route) {
            TimerScreen(navigator = AppNavigator(navController))
        }
        
        composable(Screen.Flashcards.route) {
            FlashcardsScreen(navigator = AppNavigator(navController))
        }
        
        // Practice module routes
        composable(
            route = Screen.MockTest.route,
            arguments = listOf(navArgument("testId") { type = NavType.LongType })
        ) { entry ->
            val testId = entry.arguments?.getLong("testId") ?: return@composable
            MockTestScreen(testId = testId, navigator = AppNavigator(navController))
        }
        
        // Add other routes as needed
    }
}
```

### User Flows

#### 1. Study Session Flow

```mermaid
graph TD
    A[Home Screen] --> B[Select Study Method]
    B --> C{Choose Method}
    C -->|Timer| D1[Configure Timer]
    C -->|Flashcards| D2[Select Topic]
    C -->|Notes| D3[Open Editor]
    C -->|Mind Map| D4[Create/Edit Map]
    D1 --> E1[Start Session]
    D2 --> E2[Start Review]
    D3 --> E3[Create/Edit Note]
    D4 --> E4[Map Creation]
    E1 --> F[Track Progress]
    E2 --> F
    E3 --> F
    E4 --> F
    F --> G[Save Session]
    G --> H[Update Analytics]
```

#### 2. Mock Test Flow

```mermaid
graph TD
    A[Practice Screen] --> B[Select Test Type]
    B --> C[Configure Test]
    C --> D[Start Test]
    D --> E[Answer Questions]
    E --> F[Submit Test]
    F --> G[View Results]
    G --> H[Update Progress]
```

#### 3. Syllabus Tracking Flow

```mermaid
graph TD
    A[Syllabus View] --> B[Select Subject]
    B --> C[View Topics]
    C --> D[Track Progress]
    D --> E[Update Status]
    E --> F[Schedule Revision]
```

## Testing Strategy

### Testing Levels

1. **Unit Tests**: Test individual components in isolation
   - Repository tests
   - Use case tests
   - ViewModel tests

2. **Integration Tests**: Test component interactions
   - Database tests
   - API integration tests
   - Repository-ViewModel integration

3. **UI Tests**: Test user interfaces and interactions
   - Screen tests
   - Component tests
   - Navigation tests

### Test Structure

Follow this directory structure for tests:

```
src/
├── test/                           # Unit Tests
│   └── java/com/example/upscmate/
│       ├── data/                   # Data layer tests
│       │   ├── repository/
│       │   └── database/
│       ├── domain/                 # Domain layer tests
│       │   └── usecase/
│       └── ui/                     # UI layer tests
│           └── viewmodel/
│
└── androidTest/                    # Instrumented Tests
    └── java/com/example/upscmate/
        ├── data/
        │   └── database/
        └── ui/
            └── screen/
```

### Testing Guidelines

#### 1. Minimal Changes Principle

- Make small, targeted changes
- Test after each change
- Focus on fixing one issue at a time
- Avoid batch changes

#### 2. Focus Areas

- Data linking and binding
- Database operations
- UI state management
- Error handling

#### 3. Test Organization

- Keep tests close to implementation
- Mirror package structure
- Use clear naming conventions
- Group by feature and layer

## UI State Management

### UI State Pattern

```kotlin
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}
```

### Implementing State in ViewModel

```kotlin
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val useCase: FeatureUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<FeatureData>>(UiState.Loading)
    val uiState: StateFlow<UiState<FeatureData>> = _uiState.asStateFlow()
    
    fun onEvent(event: FeatureEvent) {
        when (event) {
            is FeatureEvent.Load -> loadData()
            is FeatureEvent.Refresh -> refreshData()
            // Handle other events
        }
    }
    
    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            
            try {
                val result = useCase.execute(Unit)
                _uiState.value = UiState.Success(result)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
```

### Handling State in UI

```kotlin
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    when (val state = uiState) {
        is UiState.Loading -> LoadingIndicator()
        is UiState.Error -> ErrorMessage(
            message = state.message,
            onRetry = { viewModel.onEvent(FeatureEvent.Refresh) }
        )
        is UiState.Success -> FeatureContent(
            data = state.data,
            onEvent = viewModel::onEvent
        )
    }
}
```

## Firebase Integration

### Authentication

```kotlin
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

## Testing Implementation

### Base Test Class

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

### Repository Test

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

### ViewModel Test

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

### UI Test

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

## Performance Considerations

### UI Performance

1. **Minimize Recomposition**
   - Use `remember` and `derivedStateOf` appropriately
   - Avoid unnecessary state changes
   - Extract stable components

2. **Lazy Loading**
   - Use `LazyColumn` and `LazyRow` for lists
   - Implement pagination for large data sets
   - Load data incrementally

3. **Optimize Resources**
   - Use appropriate image resolutions
   - Implement vector drawables where possible
   - Minimize resource loading

### Testing Performance

1. **Fast Local Tests**
   - Use local unit tests where possible
   - Mock dependencies to avoid I/O
   - Use TestDispatcher for coroutines

2. **Efficient Instrumented Tests**
   - Focus on critical user flows
   - Use fake repositories
   - Minimize device interaction

3. **CI/CD Integration**
   - Run tests on each commit
   - Use test reports
   - Monitor test performance

### Best Practices

1. **UI Development**
   - Follow Material Design guidelines
   - Maintain consistent patterns
   - Support dark mode
   - Implement accessibility features

2. **Navigation**
   - Maintain proper back stack
   - Handle deep links
   - Preserve state during navigation
   - Use appropriate transitions

3. **Error Handling**
   - Display user-friendly error messages
   - Implement retry mechanisms
   - Log errors for debugging
   - Gracefully degrade functionality

4. **Testing**
   - Write tests for critical paths
   - Cover edge cases
   - Validate state transitions
   - Test error scenarios