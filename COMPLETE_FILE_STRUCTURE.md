# Complete UPSCMate File Structure
**Legend:**
- ✅ = Existing file
- 🔄 = Needs update/refactor
- 📝 = Planned (not yet created)

```
com.example.upscmate/
├── data/
│   ├── database/
│   │   ├── dao/
│   │   │   ├── practice/
│   │   │   │   ├── ✅ QuestionDao.kt
│   │   │   │   ├── ✅ TestDao.kt
│   │   │   │   ├── ✅ MockTestDao.kt
│   │   │   │   ├── 📝 ReviewSessionDao.kt
│   │   │   │   └── 📝 ActiveRecallDao.kt
│   │   │   ├── mocktest/
│   │   │   │   └── ✅ MockTestDao.kt
│   │   │   ├── study/
│   │   │   │   ├── ✅ StudySessionDao.kt
│   │   │   │   ├── ✅ NotesDao.kt
│   │   │   │   ├── 🔄 FlashcardDao.kt
│   │   │   │   ├── ✅ MindMapDao.kt
│   │   │   │   ├── ✅ ResourceDao.kt
│   │   │   │   ├── ✅ PomodoroDao.kt
│   │   │   │   └── ✅ RevisionDao.kt
│   │   │   ├── syllabus/
│   │   │   │   ├── ✅ SubjectDao.kt
│   │   │   │   ├── ✅ TopicDao.kt
│   │   │   │   ├── 📝 MainsSubjectDao.kt
│   │   │   │   └── 📝 OptionalSubjectDao.kt
│   │   │   └── profile/
│   │   │       ├── ✅ UserProfileDao.kt
│   │   │       ├── ✅ UserPreferencesDao.kt
│   │   │       └── 📝 UserAnalyticsDao.kt
│   │   │
│   │   ├── entity/
│   │   │   ├── practice/
│   │   │   │   ├── QuestionEntity.kt
│   │   │   │   ├── TestEntity.kt
│   │   │   │   ├── MockTestEntity.kt
│   │   │   │   ├── ReviewSessionEntity.kt
│   │   │   │   └── ActiveRecallEntity.kt
│   │   │   ├── practice/
│   │   │   │   └── mocktest/
│   │   │   │       ├── MockTestEntity.kt
│   │   │   │       ├── MockTestQuestionEntity.kt
│   │   │   │       └── MockTestAttemptEntity.kt
│   │   │   ├── study/
│   │   │   │   ├── ✅ StudySessionEntity.kt
│   │   │   │   ├── ✅ NoteEntity.kt
│   │   │   │   ├── 🔄 FlashcardEntity.kt
│   │   │   │   ├── ✅ MindMapEntity.kt
│   │   │   │   ├── ✅ ResourceEntity.kt
│   │   │   │   ├── ✅ PomodoroEntity.kt
│   │   │   │   └── ✅ RevisionEntity.kt
│   │   │   ├── syllabus/
│   │   │   │   ├── ✅ SubjectEntity.kt
│   │   │   │   ├── ✅ TopicEntity.kt
│   │   │   │   ├── 📝 MainsSubjectEntity.kt
│   │   │   │   └── 📝 OptionalSubjectEntity.kt
│   │   │   └── profile/
│   │   │       ├── ✅ UserProfileEntity.kt
│   │   │       ├── ✅ UserPreferencesEntity.kt
│   │   │       └── 📝 UserAnalyticsEntity.kt
│   │   │
│   │   ├── relations/
│   │   │   ├── ✅ QuestionWithOptions.kt
│   │   │   ├── ✅ StudySessionWithTopics.kt
│   │   │   ├── ✅ SubjectWithTopics.kt
│   │   │   ├── ✅ UserWithPreferences.kt
│   │   │   └── 📝 UserWithAnalytics.kt
│   │   │
│   │   ├── converter/
│   │   │   ├── ✅ DateConverter.kt
│   │   │   ├── ✅ EnumConverters.kt
│   │   │   ├── ✅ ListConverters.kt
│   │   │   └── ✅ FlashcardConverters.kt
│   │   │
│   │   ├── ✅ AppDatabase.kt
│   │   └── ✅ DatabaseMigrations.kt
│   │
│   ├── repository/
│   │   ├── practice/
│   │   │   ├── ✅ QuestionRepository.kt
│   │   │   ├── ✅ TestRepository.kt
│   │   │   ├── ✅ MockTestRepository.kt
│   │   │   ├── 📝 ReviewSessionRepository.kt
│   │   │   └── 📝 ActiveRecallRepository.kt
│   │   ├── study/
│   │   │   ├── ✅ StudySessionRepository.kt
│   │   │   ├── ✅ NotesRepository.kt
│   │   │   ├── 🔄 FlashcardRepository.kt
│   │   │   ├── ✅ MindMapRepository.kt
│   │   │   ├── ✅ ResourceRepository.kt
│   │   │   ├── ✅ PomodoroRepository.kt
│   │   │   └── ✅ RevisionRepository.kt
│   │   ├── syllabus/
│   │   │   ├── ✅ SubjectRepository.kt
│   │   │   ├── ✅ TopicRepository.kt
│   │   │   ├── 📝 MainsSubjectRepository.kt
│   │   │   └── 📝 OptionalSubjectRepository.kt
│   │   └── profile/
│   │       ├── ✅ UserProfileRepository.kt
│   │       ├── ✅ UserPreferencesRepository.kt
│   │       └── 📝 UserAnalyticsRepository.kt
│   │
│   └── remote/
│       ├── 📝 FirebaseAuthRepository.kt
│       ├── 📝 FirebaseStorageRepository.kt
│       └── 📝 FirebaseSyncRepository.kt
│
├── domain/
│   ├── model/
│   │   ├── practice/
│   │   │   ├── ✅ Question.kt
│   │   │   ├── ✅ Test.kt
│   │   │   ├── ✅ MockTest.kt
│   │   │   ├── 📝 ReviewSession.kt
│   │   │   └── 📝 ActiveRecall.kt
│   │   ├── mocktest/
│   │   │   ├── ✅ MockTest.kt
│   │   │   └── ✅ MockTestQuestion.kt
│   │   ├── study/
│   │   │   ├── ✅ StudySession.kt
│   │   │   ├── ✅ Note.kt
│   │   │   ├── 🔄 Flashcard.kt
│   │   │   ├── ✅ MindMap.kt
│   │   │   ├── ✅ Resource.kt
│   │   │   ├── ✅ Pomodoro.kt
│   │   │   └── ✅ Revision.kt
│   │   ├── syllabus/
│   │   │   ├── ✅ Subject.kt
│   │   │   ├── ✅ Topic.kt
│   │   │   ├── 📝 MainsSubject.kt
│   │   │   └── 📝 OptionalSubject.kt
│   │   └── profile/
│   │       ├── ✅ UserProfile.kt
│   │       ├── ✅ UserPreferences.kt
│   │       └── 📝 UserAnalytics.kt
│   │
│   ├── usecase/
│   │   ├── practice/
│   │   │   ├── ✅ GetQuestionsUseCase.kt
│   │   │   ├── ✅ SubmitAnswerUseCase.kt
│   │   │   ├── ✅ CreateMockTestUseCase.kt
│   │   │   ├── ✅ EvaluateMockTestUseCase.kt
│   │   │   └── 📝 GetReviewItemsUseCase.kt
│   │   ├── study/
│   │   │   ├── ✅ StartStudySessionUseCase.kt
│   │   │   ├── ✅ CreateNoteUseCase.kt
│   │   │   ├── 🔄 CreateFlashcardUseCase.kt
│   │   │   ├── ✅ CreateMindMapUseCase.kt
│   │   │   └── ✅ TrackStudyProgressUseCase.kt
│   │   ├── syllabus/
│   │   │   ├── ✅ GetSubjectsUseCase.kt
│   │   │   ├── ✅ UpdateTopicProgressUseCase.kt
│   │   │   ├── 📝 GetMainsSubjectsUseCase.kt
│   │   │   └── 📝 GetOptionalSubjectsUseCase.kt
│   │   └── profile/
│   │       ├── ✅ UpdateProfileUseCase.kt
│   │       ├── ✅ SavePreferencesUseCase.kt
│   │       └── 📝 GenerateAnalyticsReportUseCase.kt
│   │
│   └── mapper/
│       ├── practice/
│       │   ├── ✅ QuestionMapper.kt
│       │   ├── ✅ TestMapper.kt
│       │   ├── ✅ MockTestMapper.kt
│       │   └── 📝 ReviewSessionMapper.kt
│       ├── mocktest/
│       │   └── ✅ MockTestMapper.kt
│       ├── study/
│       │   ├── ✅ StudySessionMapper.kt
│       │   ├── ✅ NoteMapper.kt
│       │   ├── 🔄 FlashcardMapper.kt
│       │   └── ✅ MindMapMapper.kt
│       └── syllabus/
│           ├── ✅ SubjectMapper.kt
│           ├── ✅ TopicMapper.kt
│           ├── 📝 MainsSubjectMapper.kt
│           └── 📝 OptionalSubjectMapper.kt
│
├── ui/
│   ├── screens/
│   │   ├── study/
│   │   │   ├── ✅ StudyScreen.kt
│   │   │   ├── ✅ NotesScreen.kt
│   │   │   ├── 🔄 FlashcardScreen.kt
│   │   │   ├── ✅ MindMapScreen.kt
│   │   │   ├── ✅ ResourceScreen.kt
│   │   │   ├── ✅ PomodoroScreen.kt
│   │   │   └── ✅ RevisionScreen.kt
│   │   ├── practice/
│   │   │   ├── ✅ PracticeScreen.kt
│   │   │   ├── ✅ QuestionScreen.kt
│   │   │   ├── 📝 MockTestScreen.kt
│   │   │   └── 📝 ReviewScreen.kt
│   │   ├── syllabus/
│   │   │   ├── ✅ SyllabusScreen.kt
│   │   │   ├── ✅ SubjectScreen.kt
│   │   │   ├── 📝 MainsScreen.kt
│   │   │   └── 📝 OptionalScreen.kt
│   │   └── profile/
│   │       ├── ✅ ProfileScreen.kt
│   │       ├── ✅ SettingsScreen.kt
│   │       └── ✅ AnalyticsScreen.kt
│   │
│   ├── components/
│   │   ├── common/
│   │   │   ├── ✅ LoadingIndicator.kt
│   │   │   ├── ✅ ErrorMessage.kt
│   │   │   └── ✅ ProgressBar.kt
│   │   ├── study/
│   │   │   ├── ✅ StudyCard.kt
│   │   │   ├── ✅ NoteItem.kt
│   │   │   └── 🔄 FlashcardItem.kt
│   │   └── practice/
│   │       ├── ✅ QuestionCard.kt
│   │       ├── ✅ AnswerOption.kt
│   │       └── 📝 MockTestItem.kt
│   │
│   ├── viewmodel/
│   │   ├── study/
│   │   │   ├── ✅ StudyViewModel.kt
│   │   │   ├── ✅ NotesViewModel.kt
│   │   │   ├── 🔄 FlashcardViewModel.kt
│   │   │   └── ✅ MindMapViewModel.kt
│   │   ├── practice/
│   │   │   ├── ✅ PracticeViewModel.kt
│   │   │   ├── ✅ QuestionViewModel.kt
│   │   │   ├── 📝 MockTestViewModel.kt
│   │   │   └── 📝 ReviewViewModel.kt
│   │   └── profile/
│   │       ├── ✅ ProfileViewModel.kt
│   │       └── ✅ SettingsViewModel.kt
│   │
│   ├── navigation/
│   │   ├── ✅ NavGraph.kt
│   │   └── ✅ Screen.kt
│   │
│   └── theme/
│       ├── ✅ Color.kt
│       ├── ✅ Theme.kt
│       └── ✅ Type.kt
│
├── di/
│   ├── ✅ AppModule.kt
│   ├── ✅ DatabaseModule.kt
│   ├── ✅ RepositoryModule.kt
│   └── ✅ ViewModelModule.kt
│
└── utils/
    ├── ✅ Constants.kt
    ├── ✅ Extensions.kt
    ├── ✅ TimeUtils.kt
    └── ✅ Logger.kt
```

## Key Points:

1. **Consolidation Needed**:
   - 🔄 Merge `flashcard/` and `flashcards/` directories
   - 🔄 Review and update all Flashcard-related components

2. **Priority New Features**:
   - 📝 Mains and Optional subjects in Syllabus module
   - 📝 Mock Tests and Review system in Practice module
   - 📝 Firebase integration components
   - 📝 Analytics enhancements

3. **Testing Requirements**:
   - Create corresponding test files for all new components
   - Update tests for refactored components

4. **Documentation Updates**:
   - ✅ Update documentation for new file structure (done for mocktest package)
   - Add implementation guides for new features
   - Document migration steps for refactoring