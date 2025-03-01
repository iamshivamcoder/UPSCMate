# UPSCMate Future File Mapping Guide

This guide provides STRICT rules for file creation, naming, and placement. ALWAYS follow these rules without exception.

## Table of Contents
1. [Directory Structure Rules](#directory-structure-rules)
2. [File Naming Rules](#file-naming-rules)
3. [Feature Module Mapping](#feature-module-mapping)
4. [Implementation Order Rules](#implementation-order-rules)
5. [Function Location Rules](#function-location-rules)
6. [Future Feature Guidelines](#future-feature-guidelines)
7. [Code Organization Rules](#code-organization-rules)

## Directory Structure Rules

### Base Directory Structure
NEVER deviate from this structure:
```
com.example.upscmate/
├── data/                    # Data Layer
│   ├── database/           # Local Database
│   │   ├── dao/
│   │   ├── entity/
│   │   ├── converter/
│   │   └── AppDatabase.kt
│   ├── repository/         # Repositories
│   ├── preferences/        # SharedPreferences
│   └── remote/             # Remote Data Sources
├── domain/                 # Domain Layer
│   ├── model/             # Domain Models
│   ├── usecase/           # Use Cases
│   └── mapper/            # Model Mappers
├── ui/                     # Presentation Layer
│   ├── screens/           # Main Screens
│   ├── components/        # Reusable Components
│   ├── viewmodel/         # ViewModels
│   ├── navigation/        # Navigation
│   └── theme/             # Theme
└── di/                    # Dependency Injection
```

### Feature Module Structure
EVERY new feature MUST follow this structure:
```
feature_name/
├── data/
│   ├── database/
│   │   ├── entity/
│   │   │   └── FeatureNameEntity.kt
│   │   └── dao/
│   │       └── FeatureNameDao.kt
│   └── repository/
│       ├── FeatureNameRepository.kt
│       └── FeatureNameRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   └── FeatureName.kt
│   ├── usecase/
│   │   ├── CreateFeatureNameUseCase.kt
│   │   ├── GetFeatureNameUseCase.kt
│   │   ├── UpdateFeatureNameUseCase.kt
│   │   └── DeleteFeatureNameUseCase.kt
│   └── mapper/
│       └── FeatureNameMapper.kt
└── ui/
    ├── screens/
    │   └── FeatureNameScreen.kt
    ├── components/
    │   ├── FeatureNameItem.kt
    │   └── FeatureNameList.kt
    └── viewmodel/
        └── FeatureNameViewModel.kt
```

## File Naming Rules

### 1. Entity Files
- Location: `data/database/entity/feature_name/`
- Pattern: `{FeatureName}Entity.kt`
- Examples:
  ```
  StudySessionEntity.kt
  NoteEntity.kt
  FlashcardEntity.kt
  QuestionEntity.kt
  TopicEntity.kt
  ```

### 2. DAO Files
- Location: `data/database/dao/feature_name/`
- Pattern: `{FeatureName}Dao.kt`
- Examples:
  ```
  StudySessionDao.kt
  NoteDao.kt
  FlashcardDao.kt
  QuestionDao.kt
  TopicDao.kt
  ```

### 3. Repository Files
- Location: `data/repository/feature_name/`
- Patterns:
  - Interface: `{FeatureName}Repository.kt`
  - Implementation: `{FeatureName}RepositoryImpl.kt`
- Examples:
  ```
  StudySessionRepository.kt
  StudySessionRepositoryImpl.kt
  NoteRepository.kt
  NoteRepositoryImpl.kt
  ```

### 4. Use Case Files
- Location: `domain/usecase/feature_name/`
- Pattern: `{Action}{FeatureName}UseCase.kt`
- Required Files:
  ```
  Create{FeatureName}UseCase.kt
  Get{FeatureName}UseCase.kt
  Update{FeatureName}UseCase.kt
  Delete{FeatureName}UseCase.kt
  ```
- Examples:
  ```
  CreateNoteUseCase.kt
  GetNoteUseCase.kt
  UpdateNoteUseCase.kt
  DeleteNoteUseCase.kt
  ```

### 5. UI Files
- Screens:
  - Location: `ui/screens/feature_name/`
  - Pattern: `{FeatureName}Screen.kt`
- Components:
  - Location: `ui/components/feature_name/`
  - Pattern: `{FeatureName}{ComponentType}.kt`
- ViewModels:
  - Location: `ui/viewmodel/feature_name/`
  - Pattern: `{FeatureName}ViewModel.kt`

## Feature Module Mapping

### Study Module
```
study/
├── session/              # Study session tracking
│   ├── data/
│   │   ├── SessionEntity.kt
│   │   ├── SessionDao.kt
│   │   └── SessionRepository.kt
│   ├── domain/
│   │   ├── Session.kt
│   │   └── SessionMapper.kt
│   └── ui/
│       ├── SessionScreen.kt
│       └── SessionViewModel.kt
├── notes/               # Note-taking feature
├── flashcards/          # Flashcard feature
└── mindmap/            # Mind mapping feature
```

### Practice Module
```
practice/
├── questions/          # Question bank
├── tests/             # Test management
└── analytics/         # Performance analytics
```

### Syllabus Module
```
syllabus/
├── subjects/          # Subject management
├── topics/           # Topic management
└── resources/        # Study resources
```

## Implementation Order Rules

ALWAYS implement features in this order:

1. **Data Layer**:
   ```
   1. Create Entity
   2. Create DAO
   3. Add Entity to AppDatabase
   4. Create Repository Interface
   5. Create Repository Implementation
   6. Add to DatabaseModule
   7. Add to RepositoryModule
   ```

2. **Domain Layer**:
   ```
   1. Create Domain Model
   2. Create Mapper
   3. Create Base Use Cases
   4. Create Feature-Specific Use Cases
   ```

3. **UI Layer**:
   ```
   1. Create ViewModel
   2. Create UI Components
   3. Create Screen
   4. Add to Navigation
   ```

## Function Location Rules

### 1. Database Operations
- ALL database queries MUST be in DAOs
- NO direct database access in repositories
- NO SQL queries outside DAOs

### 2. Business Logic
- ALL business logic MUST be in use cases
- NO business logic in repositories
- NO business logic in ViewModels

### 3. UI Logic
- ALL UI state management MUST be in ViewModels
- ALL UI composition MUST be in screen/component files
- NO business logic in UI layer

### 4. Data Mapping
- ALL entity-to-domain mapping MUST be in mappers
- ALL domain-to-UI mapping MUST be in ViewModels
- NO mapping logic elsewhere

## Future Feature Guidelines

When adding new features, STRICTLY follow these rules:

1. **Study Module Features**:
   - Create under `study/` directory
   - Follow naming pattern: `Study{Feature}*`
   - Example: Adding pomodoro timer:
     ```
     study/timer/
     ├── data/
     │   ├── TimerEntity.kt
     │   ├── TimerDao.kt
     │   └── TimerRepository.kt
     ├── domain/
     │   ├── Timer.kt
     │   └── TimerMapper.kt
     └── ui/
         ├── TimerScreen.kt
         └── TimerViewModel.kt
     ```

2. **Practice Module Features**:
   - Create under `practice/` directory
   - Follow naming pattern: `Practice{Feature}*`

3. **Syllabus Module Features**:
   - Create under `syllabus/` directory
   - Follow naming pattern: `Syllabus{Feature}*`

4. **Common Components**:
   - Create under `common/` directory
   - Follow naming pattern: `Common{Feature}*`

## Code Organization Rules

### 1. File Structure
EVERY file MUST follow this structure:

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

### 2. Strict Rules
1. NO exceptions to structure
2. NO mixing of concerns
3. NO shortcutting
4. NO custom patterns
5. NO direct database access
6. NO business logic in UI
7. NO UI logic in domain
8. NO skipping layers

### 3. Required Files
EVERY feature MUST have:
1. Entity file
2. DAO file
3. Repository interface and implementation
4. Domain model
5. Mapper
6. Basic CRUD use cases
7. ViewModel
8. Screen file
9. Required UI components

## Testing Structure

ALWAYS follow this test structure:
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
    └── viewmodel/
        └── FeatureViewModelTest.kt
```

## Final Notes
- ALWAYS follow these rules without exception
- NEVER create files outside their designated locations
- NEVER skip any required files
- ALWAYS maintain the exact structure
- WHEN IN DOUBT, refer to this guide