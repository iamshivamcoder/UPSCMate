# UPSCMate: App Overview and Architecture

## Introduction

UPSCMate is a comprehensive study companion app designed specifically for UPSC (Union Public Service Commission) exam preparation. The app integrates multiple learning approaches including active recall, spaced repetition, mind mapping, and focused study sessions to optimize preparation strategies.

## Core Modules

### 1. Study Module

The Study module serves as the central hub for all learning activities, providing a suite of tools to enhance study effectiveness.

**Key Features:**
- **Pomodoro Timer**: Implements the focused study technique with customizable work/break intervals
- **Notes**: Rich text editor for creating and organizing study notes
- **Flashcards**: Create and review flashcards using spaced repetition algorithms
- **Mind Maps**: Visual tool for creating concept maps and connecting ideas
- **Resource Bank**: Repository for study materials, references, and links
- **Previous Year Questions (PYQ)**: Access to past UPSC papers with solutions
- **Active Recall**: Prompts for self-testing and strengthening memory
- **AI Summarizer**: Tool to condense lengthy materials into concise summaries

**Technical Implementation:**
- Uses Room database for storing study sessions, notes, and resources
- Implements time tracking for productivity analysis
- Employs spaced repetition algorithms for flashcard scheduling

### 2. Practice Module

The Practice module focuses on assessment and testing knowledge through various question formats.

**Key Features:**
- **Daily Challenge**: New daily questions to test knowledge
- **Custom Practice**: Create tailored question sets based on topics/difficulty
- **Mock Tests**: Full-length simulated exams with timing and analysis
- **Performance Review**: Detailed analytics of test performance
- **Spaced Repetition**: Scheduled review of previously encountered questions

**Technical Implementation:**
- Stores questions, answers, and user attempts in Room database
- Implements scoring algorithms and performance metrics
- Tracks historical performance for progress visualization

### 3. Syllabus Module

This module provides a structured approach to the entire UPSC curriculum.

**Key Features:**
- **Preliminary Exam Subjects**: History, Geography, Polity, Economy, Science & Tech, Environment, Current Affairs, CSAT
- **Mains Exam Papers**: General Studies I-IV, Essay
- **Optional Subjects**: Support for various optional papers
- **Progress Tracking**: Visual indicators of syllabus coverage

**Technical Implementation:**
- Hierarchical structure of subjects, topics, and subtopics
- Progress tracking at multiple levels of granularity
- Connects study sessions and practice attempts to specific syllabus topics

### 4. Profile Module

The Profile module handles user preferences, statistics, and settings.

**Key Features:**
- **Analytics**: Visualization of study habits, performance trends, and progress
- **Stats**: Numerical representations of study time, questions attempted, etc.
- **Preferences**: App settings and study preferences
- **Notifications**: Reminders and alert management

**Technical Implementation:**
- User preferences stored in encrypted SharedPreferences
- Analytics calculated from study and practice databases
- Graph and chart visualizations for data representation

## Architecture

UPSCMate follows a clean architecture approach with clear separation of concerns:

### 1. Data Layer
- **Database**: Room database with entities for all data models
- **Repositories**: Handle data operations and business logic
- **Data Sources**: Local database and possibly remote APIs

### 2. Domain Layer
- **Use Cases/Interactors**: Business logic implementation
- **Models**: Core data structures representing the domain

### 3. Presentation Layer
- **ViewModels**: Manage UI state and handle user interactions
- **UI Components**: Reusable Jetpack Compose components
- **Screens**: Complete screens composed of multiple components

### 4. Navigation
- Bottom navigation for main sections
- Nested navigation within sections
- Deep linking support for notifications

## Technical Stack

- **UI Framework**: Jetpack Compose
- **Architecture Pattern**: MVVM with Clean Architecture
- **Database**: Room (SQLite)
- **Dependency Injection**: Hilt
- **Cloud Services**: Firebase (Authentication, Firestore, Cloud Messaging) - [See detailed integration plan](FIREBASE_INTEGRATION_PLAN.md)
- **Asynchronous Programming**: Kotlin Coroutines and Flow
- **Navigation**: Jetpack Navigation Compose
- **Theming**: Custom Material 3 theme implementation

## Data Flow

1. **User Input**: User interacts with UI components
2. **ViewModel Processing**: ViewModel processes actions and updates state
3. **Repository Access**: ViewModel calls repository methods
4. **Data Operations**: Repository performs database operations
5. **Cloud Sync**: Selected data is synchronized with Firebase when online
6. **UI Updates**: Changes flow back to UI via StateFlow/LiveData

## Theme System

UPSCMate implements a comprehensive theming system:

- **Dark/Light/System Modes**: Adaptive theming based on user preference
- **Semantic Colors**: Colors mapped to functional areas (study, practice, revision)
- **Subject-Specific Palettes**: Color schemes for different subjects
- **Status Colors**: Visual indicators for progress, importance, etc.
- **Surface Elevations**: Consistent elevation system for visual hierarchy

## Key Workflows

### Study Session Workflow:
1. User selects study method (timer, flashcards, etc.)
2. Session begins and time is tracked
3. Study progress is recorded in database
4. Analytics are updated based on session data

### Practice Workflow:
1. User selects practice type
2. Questions are fetched based on parameters
3. User attempts questions and receives feedback
4. Results are stored and analytics updated

### Revision Planning Workflow:
1. System identifies topics due for revision
2. Notifications prompt user for scheduled review
3. Revision sessions are tracked and effectiveness measured
4. Spacing algorithms adjust future review schedules

## Performance Considerations

- **Offline-First**: All core functionality works without internet
- **Database Optimization**: Indexes and relations for query performance
- **Lazy Loading**: Content loaded on-demand to minimize memory usage
- **Background Processing**: Analytical calculations performed in background
- **Efficient UI**: Compose optimizations to prevent recomposition

## Firebase Integration Plan

UPSCMate will integrate Firebase services to enhance user experience with cloud capabilities while maintaining its offline-first approach. The integration follows a phased, minimal implementation strategy:

### Phase 1: Firebase Setup

1. **Project Configuration**:
   - Create Firebase project "UPSCMate"
   - Configure Android app with package name
   - Add `google-services.json` to app directory
   - Update Gradle files with Firebase dependencies using Kotlin DSL: