# Data Layer Implementation Guide

## Table of Contents
1. [Database Setup](#database-setup)
2. [Entity Implementation](#entity-implementation)
3. [DAO Implementation](#dao-implementation)
4. [Repository Implementation](#repository-implementation)
5. [Use Case Implementation](#use-case-implementation)

## Database Setup

### Room Database Configuration

```kotlin
@Database(
    entities = [
        StudySessionEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
        QuestionEntity::class,
        TestEntity::class,
        SubjectEntity::class,
        TopicEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(
    DateConverter::class,
    EnumConverters::class,
    ListConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    // DAOs
    abstract fun studySessionDao(): StudySessionDao
    abstract fun noteDao(): NoteDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun questionDao(): QuestionDao
    abstract fun testDao(): TestDao
    abstract fun subjectDao(): SubjectDao
    abstract fun topicDao(): TopicDao
    abstract fun userProfileDao(): UserProfileDao
    
    companion object {
        const val DATABASE_NAME = "upscmate_db"
    }
}
```

### Dependency Injection Setup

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
    fun provideStudySessionDao(db: AppDatabase) = db.studySessionDao()
    
    @Provides
    fun provideNoteDao(db: AppDatabase) = db.noteDao()
    
    // Add other DAO providers
}

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideStudySessionRepository(
        dao: StudySessionDao
    ): StudySessionRepository = StudySessionRepositoryImpl(dao)
    
    @Provides
    @Singleton
    fun provideNoteRepository(
        dao: NoteDao
    ): NoteRepository = NoteRepositoryImpl(dao)
    
    // Add other repository providers
}
```

## Entity Implementation

### Base Entity Pattern
All entities should follow this pattern:

```kotlin
@Entity(tableName = "table_name")
data class EntityName(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
```

### Entity Examples

#### Study Session Entity
```kotlin
@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("start_time")
    ]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "start_time")
    val startTime: Long,
    
    @ColumnInfo(name = "duration")
    val duration: Long,
    
    @ColumnInfo(name = "type")
    val type: String,
    
    @ColumnInfo(name = "topic_id")
    val topicId: Long,
    
    @ColumnInfo(name = "status")
    val status: String,
    
    @ColumnInfo(name = "completed")
    val completed: Boolean = false,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
```

#### Note Entity
```kotlin
@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("topic_id"),
        Index("created_at")
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "content")
    val content: String,
    
    @ColumnInfo(name = "topic_id")
    val topicId: Long,
    
    @ColumnInfo(name = "tags")
    val tags: List<String>,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
```

## DAO Implementation

### Base DAO Pattern
All DAOs should implement these basic operations:

```kotlin
@Dao
interface BaseDao<T> {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: T): Long
    
    @Update
    suspend fun update(item: T)
    
    @Delete
    suspend fun delete(item: T)
    
    @Transaction
    suspend fun upsert(item: T) {
        val id = insert(item)
        if (id == -1L) update(item)
    }
}
```

### DAO Examples

#### Study Session DAO
```kotlin
@Dao
interface StudySessionDao : BaseDao<StudySessionEntity> {
    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getById(id: Long): StudySessionEntity?
    
    @Query("SELECT * FROM study_sessions ORDER BY created_at DESC")
    fun getAll(): Flow<List<StudySessionEntity>>
    
    @Query("""
        SELECT * FROM study_sessions 
        WHERE start_time >= :startOfDay AND start_time < :endOfDay
        ORDER BY start_time DESC
    """)
    fun getByDate(startOfDay: Long, endOfDay: Long): Flow<List<StudySessionEntity>>
    
    @Query("""
        SELECT * FROM study_sessions
        WHERE topic_id = :topicId
        ORDER BY created_at DESC
    """)
    fun getByTopic(topicId: Long): Flow<List<StudySessionEntity>>
    
    @Query("DELETE FROM study_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
```

#### Note DAO
```kotlin
@Dao
interface NoteDao : BaseDao<NoteEntity> {
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): NoteEntity?
    
    @Query("SELECT * FROM notes ORDER BY updated_at DESC")
    fun getAll(): Flow<List<NoteEntity>>
    
    @Query("""
        SELECT * FROM notes
        WHERE topic_id = :topicId
        ORDER BY updated_at DESC
    """)
    fun getByTopic(topicId: Long): Flow<List<NoteEntity>>
    
    @Query("""
        SELECT * FROM notes
        WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%'
        ORDER BY updated_at DESC
    """)
    fun search(query: String): Flow<List<NoteEntity>>
    
    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
```

## Repository Implementation

### Base Repository Pattern
```kotlin
interface BaseRepository<T> {
    suspend fun get(id: Long): T?
    suspend fun getAll(): Flow<List<T>>
    suspend fun insert(item: T): Long
    suspend fun update(item: T)
    suspend fun delete(id: Long)
}

abstract class BaseRepositoryImpl<T, E>(
    private val mapper: Mapper<E, T>,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseRepository<T> {
    
    protected abstract suspend fun getEntity(id: Long): E?
    protected abstract fun getAllEntities(): Flow<List<E>>
    protected abstract suspend fun insertEntity(entity: E): Long
    protected abstract suspend fun updateEntity(entity: E)
    protected abstract suspend fun deleteEntity(id: Long)
    
    override suspend fun get(id: Long): T? = withContext(dispatcher) {
        getEntity(id)?.let { mapper.mapToDomain(it) }
    }
    
    override suspend fun getAll(): Flow<List<T>> =
        getAllEntities().map { entities ->
            entities.map { mapper.mapToDomain(it) }
        }
    
    override suspend fun insert(item: T): Long = withContext(dispatcher) {
        insertEntity(mapper.mapToEntity(item))
    }
    
    override suspend fun update(item: T) = withContext(dispatcher) {
        updateEntity(mapper.mapToEntity(item))
    }
    
    override suspend fun delete(id: Long) = withContext(dispatcher) {
        deleteEntity(id)
    }
}
```

### Repository Examples

#### Study Session Repository
```kotlin
interface StudySessionRepository : BaseRepository<StudySession> {
    fun getByDate(date: LocalDate): Flow<List<StudySession>>
    fun getByTopic(topicId: Long): Flow<List<StudySession>>
}

@Singleton
class StudySessionRepositoryImpl @Inject constructor(
    private val studySessionDao: StudySessionDao,
    private val mapper: StudySessionMapper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseRepositoryImpl<StudySession, StudySessionEntity>(mapper, dispatcher), StudySessionRepository {
    
    override suspend fun getEntity(id: Long): StudySessionEntity? =
        studySessionDao.getById(id)
    
    override fun getAllEntities(): Flow<List<StudySessionEntity>> =
        studySessionDao.getAll()
    
    override suspend fun insertEntity(entity: StudySessionEntity): Long =
        studySessionDao.insert(entity)
    
    override suspend fun updateEntity(entity: StudySessionEntity) =
        studySessionDao.update(entity)
    
    override suspend fun deleteEntity(id: Long) =
        studySessionDao.deleteById(id)
    
    override fun getByDate(date: LocalDate): Flow<List<StudySession>> {
        val startOfDay = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        val endOfDay = date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        return studySessionDao.getByDate(startOfDay, endOfDay)
            .map { entities -> entities.map { mapper.mapToDomain(it) } }
    }
    
    override fun getByTopic(topicId: Long): Flow<List<StudySession>> =
        studySessionDao.getByTopic(topicId)
            .map { entities -> entities.map { mapper.mapToDomain(it) } }
}
```

## Use Case Implementation

### Base Use Case Pattern
```kotlin
abstract class UseCase<in P, R> {
    operator fun invoke(parameters: P): Flow<Result<R>> = flow {
        try {
            emit(Result.Loading)
            emit(Result.Success(execute(parameters)))
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    @Throws(RuntimeException::class)
    protected abstract suspend fun execute(parameters: P): R
}

sealed class Result<out R> {
    object Loading : Result<Nothing>()
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
}
```

### Use Case Examples

#### Start Study Session Use Case
```kotlin
class StartStudySessionUseCase @Inject constructor(
    private val repository: StudySessionRepository
) : UseCase<StartStudySessionParams, StudySession>() {
    
    override suspend fun execute(parameters: StartStudySessionParams): StudySession {
        val session = StudySession(
            startTime = LocalDateTime.now(),
            duration = parameters.duration,
            type = parameters.type,
            topicId = parameters.topicId,
            status = SessionStatus.IN_PROGRESS
        )
        val id = repository.insert(session)
        return repository.get(id) ?: throw RuntimeException("Failed to create session")
    }
}

data class StartStudySessionParams(
    val duration: Duration,
    val type: SessionType,
    val topicId: Long
)
```

#### Create Note Use Case
```kotlin
class CreateNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) : UseCase<CreateNoteParams, Note>() {
    
    override suspend fun execute(parameters: CreateNoteParams): Note {
        val note = Note(
            title = parameters.title,
            content = parameters.content,
            topicId = parameters.topicId,
            tags = parameters.tags
        )
        val id = repository.insert(note)
        return repository.get(id) ?: throw RuntimeException("Failed to create note")
    }
}

data class CreateNoteParams(
    val title: String,
    val content: String,
    val topicId: Long,
    val tags: List<String> = emptyList()
)
```