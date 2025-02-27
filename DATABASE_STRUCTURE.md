# UPSC Mate Database Structure

## Directory Structure Overview
```
data/
├── database/              # Core database components
│   ├── dao/
│   │   ├── study/        # Study timer, notes
│   │   ├── practice/     # Practice questions, tests
│   │   ├── syllabus/     # Subjects, topics, materials
│   │   └── profile/      # User data, preferences
│   │
│   ├── entity/
│   │   ├── study/        # Study module tables
│   │   ├── practice/     # Practice module tables
│   │   ├── syllabus/     # Syllabus module tables
│   │   └── profile/      # Profile module tables
│   │
│   ├── relations/        # Cross-module relationships
│   └── AppDatabase.kt    # Database configuration
│
├── repository/           # Data access layer
│   ├── study/           # Study repositories
│   ├── practice/        # Practice repositories
│   ├── syllabus/        # Syllabus repositories
│   └── profile/         # Profile repositories
│
└── model/               # UI/Domain models
    ├── study/          # Study UI models
    ├── practice/       # Practice UI models
    ├── syllabus/       # Syllabus UI models
    └── profile/        # Profile UI models
```

## Module Details

### 1. Study Module
Pomodoro timer and study tracking.

#### Entities
- `StudySessionEntity.kt`
  ```
  Fields:
  - sessionId (Primary Key)
  - startTime
  - duration
  - sessionType (FOCUS/BREAK)
  - topicId (Foreign Key)
  - completed
  - createdAt
  ```

#### DAOs
- `StudySessionDao.kt`
  ```kotlin
  @Dao
  interface StudySessionDao {
      fun getSessionsByDate(date: Long): Flow<List<StudySessionEntity>>
      suspend fun insertSession(session: StudySessionEntity)
      suspend fun updateSession(session: StudySessionEntity)
  }
  ```

### 2. Practice Module
Question bank and practice tests.

#### Entities
- `QuestionEntity.kt`
  ```
  Fields:
  - questionId (Primary Key)
  - topicId (Foreign Key)
  - questionText
  - options (JSON)
  - correctAnswer
  - explanation
  - difficulty
  - marks
  ```

#### DAOs
- `QuestionDao.kt`
  ```kotlin
  @Dao
  interface QuestionDao {
      fun getQuestionsByTopic(topicId: Long): Flow<List<QuestionEntity>>
      suspend fun insertQuestion(question: QuestionEntity)
      suspend fun updateQuestion(question: QuestionEntity)
  }
  ```

### 3. Syllabus Module
Core syllabus management.

#### Entities
- `SubjectEntity.kt`
  ```
  Fields:
  - subjectId (Primary Key)
  - name
  - description
  - iconUrl
  - totalTopics
  - completedTopics
  - orderIndex
  ```

- `TopicEntity.kt`
  ```
  Fields:
  - topicId (Primary Key)
  - subjectId (Foreign Key)
  - name
  - description
  - importance
  - status
  - lastStudied
  ```

#### DAOs
- `SubjectDao.kt`
  ```kotlin
  @Dao
  interface SubjectDao {
      fun getAllSubjects(): Flow<List<SubjectEntity>>
      fun getSubjectById(id: Long): Flow<SubjectEntity>
      suspend fun insertSubject(subject: SubjectEntity)
  }
  ```

### 4. Profile Module
User profile and settings.

#### Entities
- `UserProfileEntity.kt`
  ```
  Fields:
  - userId (Primary Key)
  - name
  - email
  - photoUrl
  - joinDate
  - lastActive
  ```

- `UserPreferencesEntity.kt`
  ```
  Fields:
  - prefId (Primary Key)
  - userId (Foreign Key)
  - key
  - value
  - updatedAt
  ```

#### DAOs
- `ProfileDao.kt`
  ```kotlin
  @Dao
  interface ProfileDao {
      fun getUserProfile(): Flow<UserProfileEntity>
      fun getUserPreferences(): Flow<List<UserPreferencesEntity>>
      suspend fun updateProfile(profile: UserProfileEntity)
  }
  ```

## Module Relationships

### Key Relations
1. Syllabus → Practice
   - Topics have questions
   - Subjects organize content

2. Study → Syllabus
   - Study sessions linked to topics
   - Progress tracked per subject

3. Profile → All Modules
   - User preferences affect all modules
   - Progress tracking across modules

## Implementation Notes

1. **Cross-Module Access**
   - All modules can access syllabus data
   - Profile settings affect all modules
   - Study tracks progress across syllabus

2. **Data Consistency**
   - Use transactions for related operations
   - Enforce foreign key constraints
   - Regular data validation

3. **Performance**
   - Index frequently queried fields
   - Cache common lookups
   - Use paging for large lists