# UPSCMate Developer Manual

## Table of Contents
1. [Project Overview](#project-overview)
2. [User Flows](#user-flows)
3. [Architecture Overview](#architecture-overview) 
4. [Development Workflow](#development-workflow)
5. [Implementation Guidelines](#implementation-guidelines)
6. [Data Management Strategy](#data-management-strategy)
7. [Current Status & Action Items](#current-status--action-items)

## Project Overview

UPSCMate is a comprehensive UPSC preparation app designed to help aspirants prepare effectively through various learning methods, practice tests, and progress tracking. The app consists of four main modules:

### Study Module
- Pomodoro Timer for focused study sessions
- Notes Management with rich text editing
- Flashcard System with spaced repetition
- Mind Maps for visual learning

### Practice Module
- Question Bank organized by topics
- Mock Tests with performance analytics
- Daily Challenges with streak tracking
- Performance Analytics

### Syllabus Module
- Subject and Topic Management
- Progress Tracking for each topic
- Resource Library for study materials
- Revision Planning

### Profile Module
- User Settings and Preferences
- Progress Analytics
- Study History
- Achievement System

## User Flows

### 1. Study Flow

**Pomodoro Timer**
1. User selects study topic
2. Configures timer (duration, breaks)
3. Starts focused study session
4. App tracks session time
5. Notifies when break is due
6. Repeats cycle based on user settings
7. Saves study session data
8. Updates analytics

**Notes System**
1. User creates new note or opens existing
2. Selects associated topic
3. Uses rich text editor to write content
4. Tags note with keywords
5. Saves and can search/filter later
6. Can export notes to PDF/share

**Flashcard System**
1. User selects flashcard deck
2. Reviews cards with spaced repetition
3. Rates confidence level for each card
4. System schedules future reviews
5. Analytics track mastery over time

### 2. Practice Flow

**Mock Test Flow**
1. User browses available tests
2. Views test details (duration, questions, topics)
3. Starts test with timer
4. Answers questions (can mark for review)
5. Submits or auto-submits at time end
6. Views detailed results and analytics
7. Reviews incorrect answers
8. Saves performance data

**Question Bank Flow**
1. User selects topic/subtopic
2. Filters by difficulty/type
3. Answers questions one by one
4. Views explanations
5. Tracks performance by topic

**Daily Challenge Flow**
1. User receives daily notification
2. Completes daily set of questions
3. Maintains streak for consistency
4. Compares with leaderboard
5. Earns achievements

### 3. Syllabus Tracking Flow

1. User views syllabus overview
2. Drills down to subjects/topics
3. Marks topics as started/in-progress/completed
4. Links study resources to topics
5. Views progress across all subjects
6. Gets recommendations for next study topics
7. Plans revision schedule

### 4. Profile and Analytics Flow

1. User views overall progress dashboard
2. Analyzes study patterns by time/topic
3. Reviews test performance trends
4. Identifies strengths and weaknesses
5. Sets goals and tracks achievement
6. Customizes app settings and preferences

## Architecture Overview

UPSCMate follows a Clean Architecture approach with clear separation of concerns:

### Layer Structure

**Data Layer**
- Local database (Room)
- Repositories
- Preferences 
- Remote data sources

**Domain Layer**
- Business logic
- Use cases
- Domain models
- Mappers

**UI Layer**
- ViewModels
- Composable screens
- Components
- Navigation

### Key Architectural Principles

1. **Single Source of Truth**: Room database serves as the primary data source with consistent access patterns through repositories.

2. **Unidirectional Data Flow**: Data flows from repositories through use cases to ViewModels and UI.

3. **Reactive Programming**: Kotlin Flow for reactive data streams throughout the application.

4. **Separation of Concerns**: Each component has a single responsibility.

5. **Offline-First**: App works fully offline with optional cloud sync.

6. **Dependency Injection**: Hilt manages dependencies across the application.

## Development Workflow

### Feature Implementation Order

When implementing new features, always follow this specific order:

1. **Data Layer First**
   - Define database entities
   - Create DAOs with necessary queries
   - Add entities to the database schema
   - Implement repository interfaces
   - Create repository implementations

2. **Domain Layer Next**
   - Define domain models
   - Create mappers between entity and domain models
   - Develop use cases that encapsulate business logic
   - Define business rules and validations

3. **UI Layer Last**
   - Create ViewModels to handle UI logic
   - Develop UI components
   - Implement screens using components
   - Add navigation routes

### Mock Test Implementation Workflow

For the Mock Test feature specifically:

1. **Data Structure Definition**
   - Mock Test entity for test configuration
   - Question entity for test questions
   - Attempt entity for user responses
   - Appropriate relations between entities

2. **Repository Layer**
   - CRUD operations for tests and questions
   - Recording of user attempts
   - Analytics calculations (scores, accuracy)
   - Performance metrics

3. **Business Logic**
   - Test timing and management
   - Score calculation algorithms
   - Performance analytics
   - Review mechanisms

4. **User Interface**
   - Test selection interface
   - Question navigation and answering
   - Timer visualization
   - Results and analytics display

## Implementation Guidelines

### Database Design Principles

1. **Entity Design**
   - Use meaningful table names
   - Define appropriate indices for query performance
   - Implement foreign key relationships
   - Use proper column types and constraints

2. **DAO Design**
   - Return Flow for continuously updated data
   - Use suspend functions for one-time operations
   - Use transactions for multi-step operations
   - Write efficient queries with proper joins

3. **Entity Relations**
   - One-to-many relationships through foreign keys
   - Many-to-many relationships through junction tables
   - Use embedded objects for complex fields
   - Apply cascade rules for dependencies

### Repository Pattern Implementation

1. **Repository Interface**
   - Define clear, concise methods
   - Use domain models for parameters and returns
   - Document method behavior and exceptions
   - Use Flow for observable data

2. **Repository Implementation**
   - Handle data mapping between layers
   - Implement proper error handling
   - Use appropriate threading
   - Cache frequently accessed data when appropriate

3. **Error Handling Strategy**
   - Define clear error states
   - Use exceptions or Result wrapper consistently
   - Log details for debugging
   - Provide user-friendly error messages

### Best Practices

1. **Naming Conventions**
   - Follow standard naming patterns
   - Use singular form for models and repositories
   - Use descriptive names for functions
   - Document public APIs

2. **Testing Approach**
   - Test repositories with mock DAOs
   - Test ViewModels with mock repositories
   - Test complex business logic in isolation
   - Create integration tests for critical flows

3. **Code Organization**
   - Keep related files together
   - Follow package structure guidelines
   - Avoid code duplication
   - Extract common functionality

## Data Management Strategy

### Local Database Strategy

1. **Schema Evolution**
   - Plan for future changes
   - Create migration paths
   - Version database properly
   - Test migrations thoroughly

2. **Performance Optimization**
   - Use appropriate indices
   - Optimize query complexity
   - Use paging for large datasets
   - Prefetch related data when appropriate

3. **Data Relationships**
   - Design proper entity relations
   - Use embedded objects for complex data
   - Apply cascade rules appropriately
   - Consider denormalization for performance

### Synchronization Strategy

1. **Offline-First Approach**
   - All functionality works without internet
   - Background sync when connected
   - Conflict resolution strategy
   - Data versioning for changes

2. **Firebase Integration**
   - User authentication
   - Cloud storage for user data
   - Analytics tracking
   - Push notifications

## Current Status & Action Items

### Mock Test Module Status

1. **Current Implementation**
   - Basic entities and DAOs are implemented
   - Repository interface is defined with all required methods
   - Repository implementation requires fixes
   - Mapper functions for data transformation exist

2. **Known Issues**
   - Function name mismatch in repository implementation (using `toEntity()` instead of `mapToEntity()`)
   - Flow collection optimization needed in repository
   - Missing proper error handling
   - Performance concerns for analytics calculations

### Action Items

1. **Critical Fixes**
   - Fix method name mismatches in repository implementation
   - Add proper error handling to all repository methods
   - Optimize Flow collection patterns
   - Add caching for frequently accessed data

2. **Enhancements**
   - Implement offline-first sync strategy
   - Add analytics aggregation functions
   - Optimize performance for large datasets
   - Add comprehensive test coverage

3. **Documentation**
   - Complete repository method documentation
   - Document database schema relationships
   - Create migration guides

### Implementation Checklist for New Features

1. **Planning Phase**
   - Define entity relationships
   - Plan data access patterns
   - Identify business rules
   - Design repository API

2. **Data Layer**
   - Create entities
   - Define DAOs
   - Update database schema
   - Create type converters if needed

3. **Domain Layer**
   - Create domain models
   - Implement mappers
   - Define repository interfaces
   - Create use cases

4. **Implementation**
   - Implement repository
   - Write unit tests
   - Integrate with existing features
   - Optimize performance

5. **Testing & Documentation**
   - Complete unit tests
   - Add integration tests
   - Document public APIs
   - Update developer guides