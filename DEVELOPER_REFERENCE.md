# UPSCMate Development Reference

## Quick Reference Links
- [Implementation Checklist](#implementation-checklist)
- [File Creation Guide](#file-creation-guide)
- [Common Tasks](#common-tasks)
- [Error Solutions](#error-solutions)

## Implementation Checklist

### When Creating a New Feature:
1. ☐ Create data layer files
   - [ ] Entity in `data/database/entity/feature/FeatureEntity.kt`
   - [ ] DAO in `data/database/dao/feature/FeatureDao.kt`
   - [ ] Repository in `data/repository/feature/FeatureRepository.kt`
   - [ ] Add entity to `AppDatabase.kt`
   - [ ] Add to `DatabaseModule.kt` for DI

2. ☐ Create domain layer files
   - [ ] Model in `domain/model/feature/Feature.kt`
   - [ ] Use cases in `domain/usecase/feature/`
   - [ ] Mapper in `domain/mapper/FeatureMapper.kt`

3. ☐ Create UI layer files
   - [ ] Screen in `ui/screens/feature/FeatureScreen.kt`
   - [ ] ViewModel in `ui/viewmodel/feature/FeatureViewModel.kt`
   - [ ] Components in `ui/components/feature/`
   - [ ] Add to navigation in `ui/navigation/NavGraph.kt`

4. ☐ Create tests
   - [ ] Repository tests
   - [ ] Use case tests
   - [ ] ViewModel tests
   - [ ] UI tests if needed

## File Creation Guide

### 1. Entity File Template
```kotlin
@Entity(
    tableName = "table_name",
    foreignKeys = [  // If needed
        ForeignKey(
            entity = ParentEntity::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [  // Always add indices for foreign keys and frequently queried fields
        Index("parent_id"),
        Index("created_at")
    ]
)
data class FeatureEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "field_name")
    val fieldName: Type,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
```

### 2. DAO File Template
```kotlin
@Dao
interface FeatureDao : BaseDao<FeatureEntity> {
    @Query("SELECT * FROM table_name WHERE id = :id")
    suspend fun getById(id: Long): FeatureEntity?
    
    @Query("SELECT * FROM table_name ORDER BY created_at DESC")
    fun getAll(): Flow<List<FeatureEntity>>
    
    // Add custom queries as needed, always use Flow for observable queries
    @Query("""
        SELECT * FROM table_name
        WHERE field_name = :value
        ORDER BY created_at DESC
    """)
    fun getByField(value: String): Flow<List<FeatureEntity>>
}
```

### 3. Repository File Template
```kotlin
interface FeatureRepository : BaseRepository<Feature> {
    // Add feature-specific methods
    fun getByField(value: String): Flow<List<Feature>>
}

@Singleton
class FeatureRepositoryImpl @Inject constructor(
    private val dao: FeatureDao,
    private val mapper: FeatureMapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseRepositoryImpl<Feature, FeatureEntity>(mapper, dispatcher), FeatureRepository {
    
    override suspend fun getEntity(id: Long): FeatureEntity? =
        dao.getById(id)
    
    override fun getAllEntities(): Flow<List<FeatureEntity>> =
        dao.getAll()
    
    override suspend fun insertEntity(entity: FeatureEntity): Long =
        dao.insert(entity)
    
    override suspend fun updateEntity(entity: FeatureEntity) =
        dao.update(entity)
    
    override suspend fun deleteEntity(id: Long) =
        dao.deleteById(id)
        
    override fun getByField(value: String): Flow<List<Feature>> =
        dao.getByField(value).map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
}
```

### 4. Use Case File Template
```kotlin
class FeatureUseCase @Inject constructor(
    private val repository: FeatureRepository
) : UseCase<FeatureParams, Feature>() {
    
    override suspend fun execute(parameters: FeatureParams): Feature {
        // Implement business logic
        val feature = Feature(
            // Map parameters to domain model
        )
        val id = repository.insert(feature)
        return repository.get(id) ?: throw RuntimeException("Failed to create feature")
    }
}

data class FeatureParams(
    // Define parameters needed for the use case
    val param1: Type1,
    val param2: Type2
)
```

### 5. ViewModel File Template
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
            // Handle other events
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

sealed interface FeatureEvent {
    object Load : FeatureEvent
    data class Action(val param: String) : FeatureEvent
}

sealed interface FeatureUiState {
    object Initial : FeatureUiState
    object Loading : FeatureUiState
    data class Success(val data: Feature) : FeatureUiState
    data class Error(val message: String) : FeatureUiState
}
```

### 6. Screen File Template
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

@Composable
private fun FeatureContent(
    uiState: FeatureUiState,
    onEvent: (FeatureEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            is FeatureUiState.Loading -> LoadingIndicator()
            is FeatureUiState.Error -> ErrorMessage(
                message = uiState.message,
                onRetry = { onEvent(FeatureEvent.Load) }
            )
            is FeatureUiState.Success -> MainContent(
                data = uiState.data,
                onEvent = onEvent
            )
            else -> Unit
        }
    }
}
```

## Common Tasks

### 1. Adding a New Entity
1. Create entity file in appropriate package
2. Add entity to AppDatabase entities list
3. Create DAO
4. Add DAO to AppDatabase
5. Add provider in DatabaseModule
6. Create repository and implementation
7. Add repository provider in RepositoryModule

### 2. Creating Navigation Route
1. Add route to Screen sealed class:
```kotlin
sealed class Screen(val route: String) {
    // Existing routes...
    object Feature : Screen("feature")
    // For routes with parameters:
    object FeatureDetail : Screen("feature/{id}") {
        fun createRoute(id: Long) = "feature/$id"
    }
}
```

2. Add to NavGraph:
```kotlin
NavHost(/*...*/) {
    // Existing routes...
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

### 3. Adding Database Migration
1. Create migration object:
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
```

2. Add migration to database builder:
```kotlin
Room.databaseBuilder(
    context,
    AppDatabase::class.java,
    AppDatabase.DATABASE_NAME
)
.addMigrations(MIGRATION_1_2)
.build()
```

## Error Solutions

### 1. Room Build Errors
- **Error**: Cannot find schema file
  **Solution**: Add to build.gradle:
  ```gradle
  android {
      defaultConfig {
          javaCompileOptions {
              annotationProcessorOptions {
                  arguments += [
                      "room.schemaLocation": "$projectDir/schemas".toString()
                  ]
              }
          }
      }
  }
  ```

- **Error**: Type converter not found
  **Solution**: Add TypeConverter and register in AppDatabase:
  ```kotlin
  @TypeConverter
  fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }
  
  @TypeConverter
  fun dateToTimestamp(date: Date?): Long? = date?.time
  ```

### 2. Hilt Injection Errors
- **Error**: Unresolved reference for injected dependency
  **Solution**: Check module provides method:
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

### 3. Compose Navigation Errors
- **Error**: Route not found
  **Solution**: Check route string matches exactly:
  ```kotlin
  // In Screen.kt
  object Feature : Screen("feature")
  
  // In navigation
  composable("feature") { // Must match exactly
      FeatureScreen()
  }
  ```

### 4. Coroutine Flow Errors
- **Error**: Flow collection on main thread
  **Solution**: Use proper scope and dispatcher:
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
- Always follow the existing patterns in the codebase
- Use the templates provided above for consistency
- Add proper documentation for public APIs
- Write tests for new features
- Keep the UI state predictable and manageable
- Use proper error handling throughout the app