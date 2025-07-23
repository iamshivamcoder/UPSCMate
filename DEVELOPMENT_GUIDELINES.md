# UPSCMate Development Guidelines

## Table of Contents
1. [Development Process](#development-process)
2. [Code Organization Rules](#code-organization-rules)
3. [File Structure Standards](#file-structure-standards)
4. [Implementation Guidelines](#implementation-guidelines)
5. [Testing Strategy](#testing-strategy)
6. [Common Tasks & Solutions](#common-tasks--solutions)
7. [Known Issues & Status](#known-issues--status)

## Development Process

### Order of Implementation
ALWAYS implement features in this exact order:

1. **Data Layer**
   ```
   1. Create Entity
   2. Create DAO
   3. Add Entity to AppDatabase
   4. Create Repository Interface
   5. Create Repository Implementation
   6. Add to DatabaseModule
   7. Add to RepositoryModule
   ```

2. **Domain Layer**
   ```
   1. Create Domain Model
   2. Create Mapper
   3. Create Base Use Cases
   4. Create Feature-Specific Use Cases
   ```

3. **UI Layer**
   ```
   1. Create ViewModel
   2. Create UI Components
   3. Create Screen
   4. Add to Navigation
   ```

### Implementation Phases

#### Phase 1: Database Setup (Days 1-2)
- Entity creation
- DAO implementation
- Migration scripts
- Database configuration

#### Phase 2: Repository Layer (Days 2-3)
- Repository interfaces
- Repository implementations
- Data mapping

#### Phase 3: Domain Layer (Days 3-4)
- Domain models
- Use cases
- Business logic

#### Phase 4: ViewModel Layer (Days 4-5)
- State management
- Event handling
- Data transformation

#### Phase 5: UI Implementation (Days 5-7)
- Screen layouts
- Components
- Navigation
- State handling

#### Phase 6: Testing (Days 7-8)
- Unit tests
- Integration tests
- UI tests
- Performance tests

#### Phase 7: Documentation & Polish (Day 9)
- Code documentation
- API documentation
- User guides
- Final testing

## Code Organization Rules

### 1. File Structure Rules
- Follow the established package structure
- Keep feature-related files together
- Use proper naming conventions
- Create separate files for different concerns

### 2. Naming Conventions
- **Files**: PascalCase for classes (e.g., `StudyViewModel.kt`)
- **Resources**: lowercase_with_underscores (e.g., `subject_card_layout.xml`)
- **Constants**: UPPERCASE_WITH_UNDERSCORES
- **Functions**: camelCase
- **Properties**: camelCase

### 3. Package Organization
- Every feature gets its dedicated package under the appropriate layer
- Common utilities go in the `util` package
- Shared components go in `ui/components/common`

### 4. File Template

```kotlin
/**
 * UPSCMate App
 * Module: [module_name]
 * Feature: [feature_name]
 * 
 * Purpose: [brief description]
 * 
 * Location Rule: This file must remain in [exact_path]
 * Naming Rule: Must follow pattern [pattern]
 */

package com.example.upscmate.[module].[feature]

// Imports (grouped by package)
import androidx.*
import kotlinx.*
import javax.*

// Class/Interface declaration
class/interface ClassName {
    // Properties
    // Methods
}
```

### 5. Strict Rules
1. NO exceptions to structure
2. NO mixing of concerns
3. NO shortcutting
4. NO custom patterns
5. NO direct database access
6. NO business logic in UI
7. NO UI logic in domain
8. NO skipping layers

## File Structure Standards

### Required Files for Each Feature

1. **Data Layer**
   - Entity (`data/database/entity/feature/FeatureEntity.kt`)
   - DAO (`data/database/dao/feature/FeatureDao.kt`)
   - Repository Interface (`data/repository/feature/FeatureRepository.kt`)
   - Repository Implementation (`data/repository/feature/FeatureRepositoryImpl.kt`)

2. **Domain Layer**
   - Model (`domain/model/feature/Feature.kt`)
   - Mapper (`domain/mapper/feature/FeatureMapper.kt`)
   - Use Cases (`domain/usecase/feature/`)

3. **UI Layer**
   - Screen (`ui/screens/feature/FeatureScreen.kt`)
   - ViewModel (`ui/viewmodel/feature/FeatureViewModel.kt`)
   - Components (`ui/components/feature/`)

### Test Structure

```
test/
├── data/
│   ├── repository/
│   │   └── FeatureRepositoryTest.kt
│   └── database/
│       └── dao/
│           └── FeatureDaoTest.kt
├── domain/
│   └── usecase/
│       └── FeatureUseCaseTest.kt
└── ui/
│   └── viewmodel/
│       └── FeatureViewModelTest.kt
└── resources/
    └── mock_data/
        └── feature_test_data.json
```

## Implementation Guidelines

### 1. Entity Implementation

```kotlin
// Entity Example
@Entity(
    tableName = "feature_name",
    foreignKeys = [
        ForeignKey(
            entity = RelatedEntity::class,
            parentColumns = ["id"],
            childColumns = ["related_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["related_id"])
    ]
)
data class FeatureNameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "related_id")
    val relatedId: Long
)
```

### 2. DAO Implementation

```kotlin
// DAO Example
@Dao
interface FeatureNameDao {
    @Query("SELECT * FROM feature_name")
    fun getAllFeatures(): Flow<List<FeatureNameEntity>>

    @Query("SELECT * FROM feature_name WHERE id = :id")
    fun getFeatureById(id: Long): Flow<FeatureNameEntity?>

    @Insert
    suspend fun insertFeature(feature: FeatureNameEntity): Long

    @Update
    suspend fun updateFeature(feature: FeatureNameEntity)

    @Delete
    suspend fun deleteFeature(feature: FeatureNameEntity)
}
```

### 3. Database Migration

```kotlin
// Migration Example
val MIGRATION_X_Y = object : Migration(X, Y) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS feature_name (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                related_id INTEGER NOT NULL,
                FOREIGN KEY (related_id) REFERENCES related_table(id) ON DELETE CASCADE
            )
        """)
        
        database.execSQL("""
            CREATE INDEX IF NOT EXISTS index_feature_name_related_id 
            ON feature_name (related_id)
        """)
    }
}
```

### 4. Domain Model & Mapper

```kotlin
// Domain Model
data class FeatureName(
    val id: Long = 0,
    val title: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    val relatedId: Long
)

// Mapper
object FeatureNameMapper {
    fun FeatureNameEntity.toDomain(): FeatureName =
        FeatureName(
            id = id,
            title = title,
            description = description,
            createdAt = createdAt,
            updatedAt = updatedAt,
            relatedId = relatedId
        )

    fun FeatureName.toEntity(): FeatureNameEntity =
        FeatureNameEntity(
            id = id,
            title = title,
            description = description,
            createdAt = createdAt,
            updatedAt = updatedAt,
            relatedId = relatedId
        )
}
```

### 5. Use Case Implementation

```kotlin
// Use Case
class FeatureNameUseCase @Inject constructor(
    private val repository: FeatureNameRepository
) {
    suspend operator fun invoke(params: Params): Result<FeatureName> = runCatching {
        repository.getFeatureById(params.id)
    }

    data class Params(val id: Long)
}
```

### 6. ViewModel Implementation

```kotlin
// ViewModel
@HiltViewModel
class FeatureNameViewModel @Inject constructor(
    private val getFeatureUseCase: GetFeatureNameUseCase,
    private val saveFeatureUseCase: SaveFeatureNameUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<FeatureNameUiState>(FeatureNameUiState.Initial)
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun onEvent(event: FeatureNameEvent) {
        when (event) {
            is FeatureNameEvent.Load -> loadFeature(event.id)
            is FeatureNameEvent.Save -> saveFeature(event.feature)
        }
    }
}
```

### 7. Screen Implementation

```kotlin
// Screen
@Composable
fun FeatureNameScreen(
    viewModel: FeatureNameViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feature Name") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is FeatureNameUiState.Loading -> LoadingIndicator()
            is FeatureNameUiState.Success -> FeatureContent(
                feature = state.feature,
                modifier = Modifier.padding(padding)
            )
            is FeatureNameUiState.Error -> ErrorMessage(state.message)
            else -> Unit
        }
    }
}
```

## Testing Strategy

### 1. Unit Tests

```kotlin
@Test
fun `feature operation should succeed with valid input`() = runTest {
    // Given
    val input = ValidInput()
    
    // When
    val result = useCase(input)
    
    // Then
    assertThat(result.isSuccess).isTrue()
}
```

### 2. Integration Tests

```kotlin
@Test
fun `feature flow should complete successfully`() = runTest {
    // Given
    val repository = FakeRepository()
    val useCase = FeatureUseCase(repository)
    val viewModel = FeatureViewModel(useCase)
    
    // When
    viewModel.onEvent(FeatureEvent.Action)
    
    // Then
    val state = viewModel.uiState.value
    assertThat(state).isInstanceOf(FeatureState.Success::class.java)
}
```

### 3. UI Tests

```kotlin
@Test
fun `screen should display expected content`() {
    // Given
    val feature = Feature(id = 1, name = "Test")
    
    // When
    composeTestRule.setContent {
        FeatureScreen(feature = feature)
    }
    
    // Then
    composeTestRule.onNodeWithText(feature.name).assertIsDisplayed()
}
```

## Common Tasks & Solutions

### Adding a New Entity
1. Create entity file in appropriate package
2. Add entity to AppDatabase entities list
3. Create DAO
4. Add DAO to AppDatabase
5. Add provider in DatabaseModule
6. Create repository and implementation
7. Add repository provider in RepositoryModule

### Creating Navigation Route
```kotlin
// In Screen.kt
sealed class Screen(val route: String) {
    object Feature : Screen("feature")
    object FeatureDetail : Screen("feature/{id}") {
        fun createRoute(id: Long) = "feature/$id"
    }
}

// In NavGraph.kt
NavHost(/*...*/) {
    composable(Screen.Feature.route) {
        FeatureScreen(navigator = AppNavigator(navController))
    }
    composable(
        route = Screen.FeatureDetail.route,
        arguments = listOf(
            navArgument("id") { type = NavType.LongType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getLong("id") ?: return@composable
        FeatureDetailScreen(
            id = id,
            navigator = AppNavigator(navController)
        )
    }
}
```

### Adding Database Migration
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Add new table
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `new_table` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `field` TEXT NOT NULL,
                `created_at` INTEGER NOT NULL
            )
        """)
        
        // Or modify existing table
        database.execSQL("""
            ALTER TABLE existing_table
            ADD COLUMN new_field TEXT NOT NULL DEFAULT ''
        """)
    }
}

// Add to database builder
Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
    .addMigrations(MIGRATION_1_2)
    .build()
```

## Known Issues & Status

### Current Issues

1. **Duplicate Entity Classes**
   - Two `MockTestEntity` classes exist:
     - `practice/MockTestEntity.kt` (standard)
     - `practice/mocktest/MockTestEntity.kt` (new implementation)
   - Both registered in AppDatabase
   - Migration in progress

2. **Directory Inconsistencies**
   - Practice entities in both `practice/` and `practice/mocktest/`
   - Marked with 🔄 in structure
   - Maintain for now to avoid breaking changes

### Action Items

1. **Bug Fixes**
   - [x] Verified MockTestEntity.kt is syntax-error free
   - [x] Checked FlashcardDao.kt and FlashcardEntity.kt
   - [ ] Review other 🔄-marked files

2. **Documentation Updates**
   - [x] Updated file mapping for hybrid approach
   - [ ] Update data layer documentation
   - [ ] Create migration guides

3. **Future Refactoring**
   - Consolidate duplicate entities
   - Standardize implementation
   - Plan gradual migration

### Common Error Solutions

1. **Room Build Errors**
   - Schema file missing:
     ```gradle
     android {
         defaultConfig {
             javaCompileOptions {
                 annotationProcessorOptions {
                     arguments += [
                         "room.schemaLocation": "$projectDir/schemas"
                     ]
                 }
             }
         }
     }
     ```

2. **Hilt Injection Errors**
   - Check module provides method:
     ```kotlin
     @Module
     @InstallIn(SingletonComponent::class)
     object RepositoryModule {
         @Provides
         @Singleton
         fun provideFeatureRepository(
             dao: FeatureDao,
             mapper: FeatureMapper
         ): FeatureRepository = FeatureRepositoryImpl(dao, mapper)
     }
     ```

3. **Flow Collection Errors**
   - Use proper scope and dispatcher:
     ```kotlin
     viewModelScope.launch(Dispatchers.IO) {
         repository.getAll()
             .flowOn(Dispatchers.IO)
             .collect { items ->
                 withContext(Dispatchers.Main) {
                     _uiState.value = FeatureUiState.Success(items)
                 }
             }
     }
     ```

## Final Notes
1. Always follow existing patterns
2. Use provided templates
3. Add proper documentation
4. Write tests for new features
5. Keep UI state predictable
6. Use proper error handling
7. Follow clean architecture principles
8. Maintain separation of concerns