# UI Implementation Guide

## Table of Contents
1. [Screen Architecture](#screen-architecture)
2. [Component Guidelines](#component-guidelines)
3. [Theme System](#theme-system)
4. [Navigation Patterns](#navigation-patterns)
5. [State Management](#state-management)

## Screen Architecture

### Basic Screen Template
All screens should follow this basic template:

```kotlin
@Composable
fun ScreenName(
    modifier: Modifier = Modifier,
    viewModel: ScreenViewModel = hiltViewModel(),
    navigator: Navigator
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    ScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
private fun ScreenContent(
    uiState: ScreenUiState,
    onEvent: (ScreenEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is ScreenUiState.Loading -> LoadingIndicator()
            is ScreenUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = { onEvent(ScreenEvent.Retry) }
            )
            is ScreenUiState.Content -> MainContent(
                data = uiState.data,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun MainContent(
    data: ScreenData,
    onEvent: (ScreenEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Screen specific content
    }
}
```

### Screen Event Pattern
```kotlin
sealed interface ScreenEvent {
    object Retry : ScreenEvent
    object Refresh : ScreenEvent
    data class ItemClicked(val id: Long) : ScreenEvent
    data class InputChanged(val value: String) : ScreenEvent
    // Add other events
}
```

### Screen State Pattern
```kotlin
sealed interface ScreenUiState {
    object Loading : ScreenUiState
    data class Error(val message: String) : ScreenUiState
    data class Content(val data: ScreenData) : ScreenUiState
}

data class ScreenData(
    val items: List<ItemUI> = emptyList(),
    val selectedItem: ItemUI? = null,
    // Add other UI state properties
)
```

## Component Guidelines

### Base Components

#### 1. Buttons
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
```

#### 2. Text Fields
```kotlin
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(4.dp))
        }
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            isError = error != null,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine
        )
        
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
```

#### 3. Cards
```kotlin
@Composable
fun AppCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        content()
    }
}
```

### Module-Specific Components

#### Study Module Components

##### 1. Timer Component
```kotlin
@Composable
fun StudyTimer(
    duration: Duration,
    onTick: (Duration) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    var remainingTime by remember { mutableStateOf(duration) }
    
    LaunchedEffect(duration) {
        while (remainingTime > Duration.ZERO) {
            delay(1000)
            remainingTime -= Duration.ofSeconds(1)
            onTick(remainingTime)
        }
        onFinish()
    }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = remainingTime.toFormattedString(),
            style = MaterialTheme.typography.displayLarge
        )
        
        LinearProgressIndicator(
            progress = remainingTime.seconds.toFloat() / duration.seconds,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}
```

##### 2. Flashcard Component
```kotlin
@Composable
fun Flashcard(
    front: String,
    back: String,
    modifier: Modifier = Modifier
) {
    var isFlipped by remember { mutableStateOf(false) }
    
    Box(
        modifier = modifier
            .aspectRatio(1.5f)
            .clickable { isFlipped = !isFlipped }
    ) {
        AnimatedVisibility(
            visible = !isFlipped,
            enter = fadeIn() + slideInHorizontally(),
            exit = fadeOut() + slideOutHorizontally()
        ) {
            FlashcardSide(text = front)
        }
        
        AnimatedVisibility(
            visible = isFlipped,
            enter = fadeIn() + slideInHorizontally(),
            exit = fadeOut() + slideOutHorizontally()
        ) {
            FlashcardSide(text = back)
        }
    }
}
```

## Theme System

### 1. Color System
```kotlin
object ThemeConfig {
    val AppColors = object {
        val study = Color(0xFF2196F3)
        val practice = Color(0xFF4CAF50)
        val syllabus = Color(0xFFFFC107)
        val profile = Color(0xFF9C27B0)
    }
    
    val StatusColors = object {
        val success = Color(0xFF4CAF50)
        val error = Color(0xFFF44336)
        val warning = Color(0xFFFF9800)
        val info = Color(0xFF2196F3)
    }
}
```

### 2. Typography System
```kotlin
val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Roboto,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    // Define other text styles
)
```

### 3. Shape System
```kotlin
val AppShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp)
)
```

## Navigation Patterns

### 1. Navigation Setup
```kotlin
sealed class Screen(val route: String) {
    object Study : Screen("study")
    object Practice : Screen("practice")
    object Syllabus : Screen("syllabus")
    object Profile : Screen("profile")
    
    // Nested routes
    object Notes : Screen("study/notes")
    object Flashcards : Screen("study/flashcards")
    object Test : Screen("practice/test/{testId}") {
        fun createRoute(testId: Long) = "practice/test/$testId"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Study.route
    ) {
        // Study module
        composable(Screen.Study.route) {
            StudyScreen(navigator = AppNavigator(navController))
        }
        composable(Screen.Notes.route) {
            NotesScreen(navigator = AppNavigator(navController))
        }
        
        // Practice module
        composable(Screen.Practice.route) {
            PracticeScreen(navigator = AppNavigator(navController))
        }
        composable(
            route = Screen.Test.route,
            arguments = listOf(
                navArgument("testId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val testId = backStackEntry.arguments?.getLong("testId") ?: return@composable
            TestScreen(
                testId = testId,
                navigator = AppNavigator(navController)
            )
        }
        
        // Add other routes
    }
}
```

### 2. Navigator Pattern
```kotlin
class AppNavigator(private val navController: NavController) {
    fun navigateToNotes() {
        navController.navigate(Screen.Notes.route)
    }
    
    fun navigateToTest(testId: Long) {
        navController.navigate(Screen.Test.createRoute(testId))
    }
    
    fun navigateUp() {
        navController.navigateUp()
    }
    
    fun popUpTo(route: String, inclusive: Boolean = false) {
        navController.popBackStack(route, inclusive)
    }
}
```

## State Management

### 1. UI State Pattern
```kotlin
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
}
```

### 2. ViewModel State Management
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
            useCase.execute(Unit)
                .onStart { _uiState.value = UiState.Loading }
                .catch { e -> _uiState.value = UiState.Error(e.message.orEmpty()) }
                .collect { data ->
                    _uiState.value = UiState.Success(data)
                }
        }
    }
}
```

### 3. State Collection in UI
```kotlin
@Composable
fun FeatureScreen(
    viewModel: FeatureViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    when (uiState) {
        is UiState.Loading -> LoadingIndicator()
        is UiState.Error -> ErrorMessage(
            message = uiState.message,
            onRetry = { viewModel.onEvent(FeatureEvent.Refresh) }
        )
        is UiState.Success -> FeatureContent(
            data = uiState.data,
            onEvent = viewModel::onEvent
        )
    }
}
```