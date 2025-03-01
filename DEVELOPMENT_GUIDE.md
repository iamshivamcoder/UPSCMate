# UPSCMate: Comprehensive Development Guide & Architecture

## Table of Contents
1. [Project Overview](#project-overview)
2. [Directory Structure](#directory-structure)
3. [Data Models & Flow](#data-models--flow)
4. [UI Architecture](#ui-architecture)
5. [Implementation Guide](#implementation-guide)
6. [Testing Strategy](#testing-strategy)
7. [Build & Deploy](#build--deploy)

## Project Overview

UPSCMate is a comprehensive UPSC preparation app built with modern Android development practices. This guide provides detailed implementation instructions and patterns to follow.

### Key Features
- Study session tracking with Pomodoro timer
- Notes management with rich text editing
- Flashcard system with spaced repetition
- Practice tests and questions
- Syllabus tracking and progress monitoring
- Analytics and performance tracking

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room
- **DI**: Hilt
- **Async**: Coroutines + Flow
- **Navigation**: Compose Navigation
- **Build System**: Gradle (Kotlin DSL)

## Directory Structure
Follow this exact directory structure for all new files:

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/upscmate/
│   │   │   ├── data/                    # Data Layer
│   │   │   │   ├── database/            # Local Database
│   │   │   │   │   ├── dao/            # Database Access Objects
│   │   │   │   │   │   ├── study/
│   │   │   │   │   │   │   ├── StudySessionDao.kt
│   │   │   │   │   │   │   ├── NotesDao.kt
│   │   │   │   │   │   │   ├── FlashcardDao.kt
│   │   │   │   │   │   │   └── MindMapDao.kt
│   │   │   │   │   │   ├── practice/
│   │   │   │   │   │   │   ├── QuestionDao.kt
│   │   │   │   │   │   │   ├── TestDao.kt
│   │   │   │   │   │   │   └── UserAnswerDao.kt
│   │   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   │   ├── SubjectDao.kt
│   │   │   │   │   │   │   ├── TopicDao.kt
│   │   │   │   │   │   │   └── ResourceDao.kt
│   │   │   │   │   │   └── profile/
│   │   │   │   │   │       ├── UserProfileDao.kt
│   │   │   │   │   │       └── UserPreferencesDao.kt
│   │   │   │   │   │
│   │   │   │   │   ├── entity/         # Database Entities
│   │   │   │   │   │   ├── study/
│   │   │   │   │   │   │   ├── StudySessionEntity.kt
│   │   │   │   │   │   │   ├── NoteEntity.kt
│   │   │   │   │   │   │   ├── FlashcardEntity.kt
│   │   │   │   │   │   │   └── MindMapEntity.kt
│   │   │   │   │   │   ├── practice/
│   │   │   │   │   │   │   ├── QuestionEntity.kt
│   │   │   │   │   │   │   ├── TestEntity.kt
│   │   │   │   │   │   │   └── UserAnswerEntity.kt
│   │   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   │   ├── SubjectEntity.kt
│   │   │   │   │   │   │   ├── TopicEntity.kt
│   │   │   │   │   │   │   └── ResourceEntity.kt
│   │   │   │   │   │   └── profile/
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
│   │   │   │   │   │   ├── FlashcardRepository.kt
│   │   │   │   │   │   └── MindMapRepository.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── QuestionRepository.kt
│   │   │   │   │   │   ├── TestRepository.kt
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
│   │   │   │   │   │   ├── Flashcard.kt
│   │   │   │   │   │   └── MindMap.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── Question.kt
│   │   │   │   │   │   ├── Test.kt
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
│   │   │   ├── ui/                     # Presentation Layer
│   │   │   │   ├── screens/            # Main Screens
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── StudyScreen.kt
│   │   │   │   │   │   ├── NotesScreen.kt
│   │   │   │   │   │   ├── FlashcardScreen.kt
│   │   │   │   │   │   └── MindMapScreen.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── PracticeScreen.kt
│   │   │   │   │   │   ├── QuestionScreen.kt
│   │   │   │   │   │   └── ResultScreen.kt
│   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   ├── SyllabusScreen.kt
│   │   │   │   │   │   ├── SubjectScreen.kt
│   │   │   │   │   │   └── TopicScreen.kt
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── ProfileScreen.kt
│   │   │   │   │       └── SettingsScreen.kt
│   │   │   │   │
│   │   │   │   ├── components/         # Reusable Components
│   │   │   │   │   ├── common/
│   │   │   │   │   │   ├── Buttons.kt
│   │   │   │   │   │   ├── Cards.kt
│   │   │   │   │   │   ├── TextFields.kt
│   │   │   │   │   │   └── LoadingStates.kt
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── Timer.kt
│   │   │   │   │   │   ├── NoteCard.kt
│   │   │   │   │   │   └── FlashcardView.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── QuestionCard.kt
│   │   │   │   │   │   └── AnswerOptions.kt
│   │   │   │   │   └── syllabus/
│   │   │   │   │       ├── SubjectCard.kt
│   │   │   │   │       └── TopicList.kt
│   │   │   │   │
│   │   │   │   ├── viewmodel/          # ViewModels
│   │   │   │   │   ├── study/
│   │   │   │   │   │   ├── StudyViewModel.kt
│   │   │   │   │   │   ├── NotesViewModel.kt
│   │   │   │   │   │   └── FlashcardViewModel.kt
│   │   │   │   │   ├── practice/
│   │   │   │   │   │   ├── PracticeViewModel.kt
│   │   │   │   │   │   └── QuestionViewModel.kt
│   │   │   │   │   ├── syllabus/
│   │   │   │   │   │   ├── SyllabusViewModel.kt
│   │   │   │   │   │   └── TopicViewModel.kt
│   │   │   │   │   └── profile/
│   │   │   │   │       ├── ProfileViewModel.kt
│   │   │   │   │       └── SettingsViewModel.kt
│   │   │   │   │
│   │   │   │   ├── navigation/         # Navigation
│   │   │   │   │   ├── NavGraph.kt
│   │   │   │   │   ├── Screen.kt
│   │   │   │   │   └── Navigator.kt
│   │   │   │   │
│   │   │   │   └── theme/              # Theme
│   │   │   │       ├── Color.kt
│   │   │   │       ├── Type.kt
│   │   │   │       ├── Shape.kt
│   │   │   │       └── Theme.kt
│   │   │   │
│   │   │   ├── di/                     # Dependency Injection
│   │   │   │   ├── AppModule.kt
│   │   │   │   ├── DatabaseModule.kt
│   │   │   │   ├── RepositoryModule.kt
│   │   │   │   └── ViewModelModule.kt
│   │   │   │
│   │   │   └── util/                   # Utilities
│   │   │       ├── Extensions.kt
│   │   │       ├── Constants.kt
│   │   │       └── Logger.kt
│   │   │
│   │   └── res/                        # Resources
│   │       ├── drawable/               # Icons and Images
│   │       ├── values/                # Colors, Strings, etc.
│   │       └── xml/                   # Configuration files
│   │
│   └── test/                          # Unit Tests
│       └── java/com/example/upscmate/
│           ├── data/
│           ├── domain/
│           └── ui/

```

### Rules for Adding New Files

1. **Naming Conventions**:
   - Files: PascalCase for classes (e.g., `StudyViewModel.kt`)
   - Resources: lowercase_with_underscores (e.g., `subject_card_layout.xml`)
   - Constants: UPPERCASE_WITH_UNDERSCORES
   - Functions: camelCase
   - Properties: camelCase

2. **Package Organization**:
   - Every feature should have its dedicated package under the appropriate layer
   - Common utilities go in the `util` package
   - Shared components go in `ui/components/common`

[Continuing in next part...]