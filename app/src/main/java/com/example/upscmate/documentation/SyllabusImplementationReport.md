# Detailed Report on Syllabus Data Implementation and Progress Tracking

## 1. Syllabus Data Source

### Where is the syllabus data being loaded from?
The syllabus data is loaded from two primary sources:

1. **JSON Files**: Located in `app/src/main/assets/syllabus/` directory, containing structured syllabus data:
   - `history_syllabus.json`
   - `geography_syllabus.json`
   - `polity_syllabus.json`
   - `economy_syllabus.json`
   - `gs_paper1_syllabus.json`
   - `environment_syllabus.json`
   - `science_tech_syllabus.json`

2. **Room Database**: The app uses a Room database to store and persist the data after loading from JSON.

### Is JSON the only source, or are Entity & DAO still being used?
Both sources are used in a complementary fashion:

- **JSON Files**: Serve as the initial data source and template for the syllabus structure
- **Room Database**: Stores the loaded syllabus data for faster access and persistence
- **Loading Path**: JSON → Parsed into memory objects → Converted to entities → Stored in Room database

The `SyllabusJsonLoader` class (in `util/syllabus/SyllabusJsonLoader.kt`) handles parsing the JSON files, and the `SubjectRepositoryImpl` class handles the conversion and storage in the database.

## 2. Entity & DAO Usage

### List all Entity files related to syllabus

1. **Subject Entities**:
   - `PreliminarySubjectEntity` - For preliminary exam subjects (IDs 1-10)
   - `MainsSubjectEntity` - For mains exam subjects (IDs 11-20)  
   - `OptionalSubjectEntity` - For optional paper subjects (IDs 21-30)
   - `SubjectEntity` - A common model class for use in the ViewModel

2. **Topic Entities**:
   - `TopicEntity` - Represents chapters, topics, and subtopics in a hierarchical structure

3. **Supporting Entities**:
   - `PreparationType` enum (PRELIMS, MAINS, BOTH)
   - `TopicStatus` enum (NOT_STARTED, IN_PROGRESS, COMPLETED)

### Are they still used in any DAO, Repository, or ViewModel?

Yes, these entities are actively used throughout the application:

1. **DAOs**:
   - `SubjectDao`
   - `PreliminarySubjectDao`
   - `MainsSubjectDao`
   - `OptionalSubjectDao`
   - `TopicDao`

2. **Repositories**:
   - `SubjectRepositoryImpl`
   - `TopicRepositoryImpl`

3. **ViewModels**:
   - `SyllabusViewModel` - Main ViewModel handling syllabus data

## 3. ViewModel & Repository

### Which ViewModel is responsible for displaying syllabus data?

`SyllabusViewModel` (in `ui/viewmodel/syllabus/SyllabusViewModel.kt`) is the primary ViewModel responsible for displaying syllabus data. It contains:

- State management via `SyllabusUiState`
- Topic progress tracking via `TopicWithProgress`
- Events handling via `SyllabusEvent`
- Methods for fetching and updating syllabus data

### Is it fetching data from JSON or using Room?

The ViewModel **primarily uses Room** for data access, but has fallback mechanisms to load from JSON:

1. **Normal Flow**:
   - ViewModel calls repository methods to fetch data from the Room database
   - `getTopicsBySubjectUseCase` and similar methods access the database through DAOs

2. **Initialization Flow**:
   - If database is empty, `initializeSyllabus()` triggers JSON loading process
   - `loadSyllabusFromJson()` is called through the repository to load data from JSON files
   - After loading, data is stored in Room for future access

## 4. Syllabus Completion Tracking

### How is progress tracking (completed topics) stored?

Progress is stored in both the database and memory:

1. **Database Storage**:
   - `TopicEntity` has `prelimsProgress` and `mainsProgress` fields (float values from 0.0 to 1.0)
   - `SubjectEntity` variants have `completedTopics` and `totalTopics` fields for overall tracking

2. **In-Memory Representation**:
   - `TopicWithProgress` class tracks progress for each topic
   - `SyllabusUiState` tracks overall UI state including progress data

### Which Entity, DAO, or ViewModel handles it?

The progress tracking involves multiple components:

1. **Entity**: `TopicEntity` stores individual topic progress
2. **DAO**: `TopicDao` provides methods like `updateTopicProgress` to update progress
3. **Repository**: `TopicRepository` handles the business logic for updating progress 
4. **ViewModel**: `SyllabusViewModel` exposes methods like `updateTopicProgress` and manages a `_topicProgressMap` for tracking

### How is the syllabus completion percentage calculated and displayed?

1. **Calculation**:
   - Individual topic progress: Stored directly as a float (0.0 to 1.0)
   - Subject progress: `completedTopics / totalTopics`
   - Overall progress: Weighted average of subject progress values

2. **Display**:
   - `SubtopicItem` in `SyllabusChapterComponents.kt` shows circular progress indicators
   - `SyllabusCard` components show progress bars
   - Progress colors change based on completion level (not started, in progress, good, completed)
   - Numeric percentage calculated and displayed as `"${(progress * 100).toInt()}%"`

## 5. Unused or Conflicting Code

### Unused Code

1. **Duplicate Screen Files**:
   - `MainsScreens.kt` contains individual paper screens that duplicate `MainsSubjectScreen.kt` functionality
   - `OptionalScreens.kt` contains functionality now duplicated in `OptionalSubjectScreen.kt`

2. **Unused Helper Functions**:
   - Multiple instances of `buildHierarchicalSections()` in different files with almost identical code
   - `ObserveTopics()` method in the ViewModel is commented out or unused

3. **Underutilized Generic Components**:
   - `GenericSubjectScreen.kt` exists but isn't fully utilized across all subject types
   - Navigation still routes to specific screens rather than reusing the generic component

### Conflicting Code

1. **JSON vs. Room Conflicts**:
   - `SyllabusViewModel.initializeSyllabus()` has dual pathways - one for JSON, one for database
   - The initialization has multiple fallback mechanisms that can conflict

2. **ID Generation Conflicts**:
   - ID generation for topics follows multiple patterns with fallbacks:
     - Primary: `subjectId * 1000 + index` for chapters
     - Alternative: Uses modulo operations on hash codes
     - These can potentially create ID conflicts

3. **PreparationType Inconsistencies**:
   - Some parts of code use `PreparationType.BOTH` where others use explicit types
   - The `OptionalSubjectScreen` uses `BOTH` while others use specific exam types

4. **Multiple UI Approaches**:
   - Some screens use direct UI rendering while others use data structures like `SectionData`
   - Progress tracking sometimes uses direct properties, other times uses map lookups

## Summary

The syllabus implementation effectively combines JSON data sources with Room database persistence, providing a robust structure for syllabus content. Progress tracking is well-integrated into the database schema and UI components. The main areas for improvement are consolidating duplicate code (especially screen files) and streamlining the initialization process to avoid conflicts between JSON loading and database operations.