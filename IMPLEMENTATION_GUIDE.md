# UPSCMate Implementation Guide

## Overview

This guide provides detailed instructions for implementing new features in UPSCMate while maintaining the existing architecture and avoiding duplication. It serves as a reference for developers to understand how to add new functionality consistently with the current codebase.

## Table of Contents
1. [Feature Implementation Process](#feature-implementation-process)
2. [Database Operations](#database-operations)
3. [UI Components](#ui-components)
4. [Dependency Management](#dependency-management)
5. [Testing Guidelines](#testing-guidelines)

## Feature Implementation Process

### 1. Database Layer Implementation

When adding a new feature that requires data persistence:

1. **Create Entity**
```kotlin
// Location: data/database/entity/[feature]/[FeatureName]Entity.kt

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

2. **Create DAO**
```kotlin
// Location: data/database/dao/[feature]/[FeatureName]Dao.kt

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

    @Query("DELETE FROM feature_name")
    suspend fun deleteAllFeatures()

    // Complex queries with relationships
    @Transaction
    @Query("SELECT * FROM feature_name WHERE related_id = :relatedId")
    fun getFeatureWithRelations(relatedId: Long): Flow<List<FeatureWithRelationsEntity>>
}
```

3. **Update AppDatabase**
```kotlin
// Location: data/database/AppDatabase.kt

@Database(
    entities = [
        // ... existing entities
        FeatureNameEntity::class
    ],
    version = DATABASE_VERSION,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    // ... existing DAOs
    abstract fun featureNameDao(): FeatureNameDao
}
```

4. **Add Migration if Needed**
```kotlin
// Location: data/database/DatabaseMigrations.kt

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

### 2. Domain Layer Implementation

1. **Create Domain Model**
```kotlin
// Location: domain/model/[feature]/FeatureName.kt

data class FeatureName(
    val id: Long = 0,
    val title: String,
    val description: String,
    val createdAt: Long,
    val updatedAt: Long,
    val relatedId: Long
)
```

2. **Create Mapper**
```kotlin
// Location: domain/mapper/[feature]/FeatureNameMapper.kt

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

3. **Create Repository Interface**
```kotlin
// Location: data/repository/[feature]/FeatureNameRepository.kt

interface FeatureNameRepository {
    fun getAllFeatures(): Flow<List<FeatureName>>
    fun getFeatureById(id: Long): Flow<FeatureName?>
    suspend fun insertFeature(feature: FeatureName): Long
    suspend fun updateFeature(feature: FeatureName)
    suspend fun deleteFeature(feature: FeatureName)
    suspend fun deleteAllFeatures()
    fun getFeatureWithRelations(relatedId: Long): Flow<List<FeatureWithRelations>>
}
```

4. **Create Repository Implementation**
```kotlin
// Location: data/repository/[feature]/FeatureNameRepositoryImpl.kt

@Singleton
class FeatureNameRepositoryImpl @Inject constructor(
    private val featureNameDao: FeatureNameDao
) : FeatureNameRepository {
    override fun getAllFeatures(): Flow<List<FeatureName>> =
        featureNameDao.getAllFeatures()
            .map { entities -> entities.map { it.toDomain() } }

    override fun getFeatureById(id: Long): Flow<FeatureName?> =
        featureNameDao.getFeatureById(id)
            .map { entity -> entity?.toDomain() }

    override suspend fun insertFeature(feature: FeatureName): Long =
        featureNameDao.insertFeature(feature.toEntity())

    override suspend fun updateFeature(feature: FeatureName) =
        featureNameDao.updateFeature(feature.toEntity())

    override suspend fun deleteFeature(feature: FeatureName) =
        featureNameDao.deleteFeature(feature.toEntity())

    override suspend fun deleteAllFeatures() =
        featureNameDao.deleteAllFeatures()

    override fun getFeatureWithRelations(relatedId: Long): Flow<List<FeatureWithRelations>> =
        featureNameDao.getFeatureWithRelations(relatedId)
            .map { entities -> entities.map { it.toDomain() } }
}
```

5. **Create Use Cases**
```kotlin
// Location: domain/usecase/[feature]/GetFeatureNameUseCase.kt

class GetFeatureNameUseCase @Inject constructor(
    private val repository: FeatureNameRepository
) {
    operator fun invoke(id: Long): Flow<FeatureName?> =
        repository.getFeatureById(id)
}

// Location: domain/usecase/[feature]/SaveFeatureNameUseCase.kt

class SaveFeatureNameUseCase @Inject constructor(
    private val repository: FeatureNameRepository
) {
    suspend operator fun invoke(feature: FeatureName): Result<Long> = runCatching {
        repository.insertFeature(feature)
    }
}

// Additional use cases as needed
```

### 3. UI Layer Implementation

1. **Create ViewModel**
```kotlin
// Location: ui/viewmodel/[feature]/FeatureNameViewModel.kt

@HiltViewModel
class FeatureNameViewModel @Inject constructor(
    private val getFeatureUseCase: GetFeatureNameUseCase,
    private val saveFeatureUseCase: SaveFeatureNameUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<FeatureNameUiState>(FeatureNameUiState.Initial)
    val uiState = _uiState.asStateFlow()

    fun loadFeature(id: Long) {
        viewModelScope.launch {
            getFeatureUseCase(id)
                .onStart { _uiState.value = FeatureNameUiState.Loading }
                .catch { error -> _uiState.value = FeatureNameUiState.Error(error.message) }
                .collect { feature ->
                    _uiState.value = feature?.let {
                        FeatureNameUiState.Success(it)
                    } ?: FeatureNameUiState.NotFound
                }
        }
    }

    fun saveFeature(feature: FeatureName) {
        viewModelScope.launch {
            _uiState.value = FeatureNameUiState.Loading
            saveFeatureUseCase(feature)
                .onSuccess { id -> loadFeature(id) }
                .onFailure { error ->
                    _uiState.value = FeatureNameUiState.Error(error.message)
                }
        }
    }
}

sealed class FeatureNameUiState {
    data object Initial : FeatureNameUiState()
    data object Loading : FeatureNameUiState()
    data class Success(val feature: FeatureName) : FeatureNameUiState()
    data object NotFound : FeatureNameUiState()
    data class Error(val message: String?) : FeatureNameUiState()
}
```

2. **Create UI Components**
```kotlin
// Location: ui/components/[feature]/FeatureNameItem.kt

@Composable
fun FeatureNameItem(
    feature: FeatureName,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
```

3. **Create Screen**
```kotlin
// Location: ui/screens/[feature]/FeatureNameScreen.kt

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
            is FeatureNameUiState.Success -> FeatureNameContent(
                feature = state.feature,
                modifier = Modifier.padding(padding)
            )
            is FeatureNameUiState.Error -> ErrorMessage(
                message = state.message ?: "Unknown error occurred",
                modifier = Modifier.padding(padding)
            )
            else -> Unit
        }
    }
}

@Composable
private fun FeatureNameContent(
    feature: FeatureName,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = feature.title,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = feature.description,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
```

### 4. Update Navigation

1. **Add Navigation Route**
```kotlin
// Location: ui/navigation/NavRoute.kt

sealed class NavRoute(val route: String) {
    // ... existing routes
    object FeatureName : NavRoute("feature_name/{id}") {
        fun createRoute(id: Long) = "feature_name/$id"
    }
}
```

2. **Add Navigation Graph Entry**
```kotlin
// Location: ui/navigation/NavGraph.kt

NavHost(navController, startDestination = NavRoute.Home.route) {
    // ... existing navigation
    composable(
        route = NavRoute.FeatureName.route,
        arguments = listOf(
            navArgument("id") { type = NavType.LongType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getLong("id") ?: return@composable
        FeatureNameScreen(
            onNavigateBack = { navController.navigateUp() }
        )
    }
}
```

## Dependency Management

### 1. Module Dependencies

Update `app/build.gradle.kts`:

```kotlin
dependencies {
    // Core dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Testing
    testImplementation(libs.junit4)
    testImplementation(libs.androidx.test.ext)
    testImplementation(libs.androidx.test.espresso.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
```

### 2. Version Catalog

Update `gradle/libs.versions.toml`:

```toml
[versions]
agp = "8.2.2"
kotlin = "1.9.22"
core-ktx = "1.12.0"
junit = "4.13.2"
androidx-test-ext-junit = "1.1.5"
espresso-core = "3.5.1"
lifecycle-runtime-ktx = "2.7.0"
activity-compose = "1.8.2"
compose-bom = "2024.01.00"
navigation-compose = "2.7.6"
hilt-navigation-compose = "1.1.0"
room = "2.6.1"
hilt = "2.50"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "core-ktx" }
junit4 = { group = "junit", name = "junit", version.ref = "junit" }
androidx-test-ext = { group = "androidx.test.ext", name = "junit", version.ref = "androidx-test-ext-junit" }
androidx-test-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso-core" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycle-runtime-ktx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activity-compose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation-compose" }
androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hilt-navigation-compose" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }

[plugins]
androidApplication = { id = "com.android.application", version.ref = "agp" }
kotlinAndroid = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
hiltAndroid = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

## Testing Guidelines

### 1. Unit Tests

```kotlin
// Location: test/kotlin/com/example/upscmate/data/repository/FeatureNameRepositoryTest.kt

@HiltAndroidTest
class FeatureNameRepositoryTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var repository: FeatureNameRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun insertFeature_shouldReturnInsertedFeature() = runTest {
        // Given
        val feature = FeatureName(
            title = "Test Feature",
            description = "Test Description",
            relatedId = 1
        )

        // When
        val id = repository.insertFeature(feature)
        val result = repository.getFeatureById(id).first()

        // Then
        assertThat(result).isNotNull()
        assertThat(result?.title).isEqualTo(feature.title)
        assertThat(result?.description).isEqualTo(feature.description)
    }
}
```

### 2. UI Tests

```kotlin
// Location: androidTest/kotlin/com/example/upscmate/ui/screens/FeatureNameScreenTest.kt

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class FeatureNameScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun featureNameScreen_displaysFeatureDetails() {
        // Given
        val feature = FeatureName(
            title = "Test Feature",
            description = "Test Description",
            relatedId = 1
        )

        // When
        composeRule.setContent {
            FeatureNameScreen(
                feature = feature,
                onNavigateBack = {}
            )
        }

        // Then
        composeRule.onNodeWithText(feature.title).assertIsDisplayed()
        composeRule.onNodeWithText(feature.description).assertIsDisplayed()
    }
}
```

## Implementation Notes

1. ALWAYS follow the existing package structure
2. DO NOT create duplicate functionality
3. MAINTAIN consistent naming conventions
4. USE the established architecture patterns
5. DOCUMENT new components and features
6. ADD appropriate test coverage
7. FOLLOW Material Design 3 guidelines
8. IMPLEMENT proper error handling
9. ENSURE offline functionality
10. OPTIMIZE for performance

## Feature Implementation Checklist

When implementing a new feature, follow this checklist:

1. [ ] Database layer
   - [ ] Entity
   - [ ] DAO
   - [ ] Database migration
   - [ ] Repository interface
   - [ ] Repository implementation

2. [ ] Domain layer
   - [ ] Domain model
   - [ ] Mapper
   - [ ] Use cases

3. [ ] UI layer
   - [ ] ViewModel
   - [ ] UI components
   - [ ] Screen implementation
   - [ ] Navigation integration

4. [ ] Testing
   - [ ] Repository tests
   - [ ] Use case tests
   - [ ] ViewModel tests
   - [ ] UI tests

5. [ ] Documentation
   - [ ] Code documentation
   - [ ] README updates
   - [ ] API documentation

## Performance Considerations

1. Use appropriate database indices
2. Implement efficient queries
3. Handle large datasets with paging
4. Cache frequently accessed data
5. Optimize image loading
6. Minimize recomposition
7. Use proper coroutine dispatchers
8. Implement proper error handling
9. Add proper logging
10. Monitor memory usage