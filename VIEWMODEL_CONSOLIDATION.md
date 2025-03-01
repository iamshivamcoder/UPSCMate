# UPSCMate ViewModel Consolidation Guide

## Current Issues
1. ViewModels are scattered across multiple directories
2. Inconsistent package naming (`viewmodel` vs `viewmodels`)
3. Feature-specific ViewModels mixed with screens
4. Potential import conflicts

## Step-by-Step Consolidation Plan

### 1. Directory Structure Setup
```
ui/viewmodel/
├── practice/
│   ├── MockTestViewModel.kt
│   ├── PracticeViewModel.kt
│   ├── QuestionViewModel.kt
│   └── ReviewViewModel.kt
├── study/
│   ├── FlashCardViewModel.kt
│   ├── MindMapViewModel.kt
│   ├── NotesViewModel.kt
│   ├── PomodoroTimerViewModel.kt
│   ├── ResourceBankViewModel.kt
│   ├── ResourceDetailViewModel.kt
│   ├── StudyProgressViewModel.kt
│   ├── StudySessionViewModel.kt
│   └── StudyViewModel.kt
├── syllabus/
│   ├── MainsViewModel.kt
│   ├── OptionalViewModel.kt
│   └── SyllabusViewModel.kt
└── profile/
    ├── ProfileViewModel.kt
    └── SettingsViewModel.kt
```

### 2. File Movement Plan

#### Study Module ViewModels
```bash
# Move study-related ViewModels
mv app/src/main/java/com/example/upscmate/ui/screens/study/pomodoro/PomodoroTimerViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/mindmap/MindMapViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/flashcards/FlashCardViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceBankViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/resources/ResourceDetailViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/StudyViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/StudyProgressViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/

mv app/src/main/java/com/example/upscmate/ui/screens/study/StudySessionViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/study/
```

#### Practice Module ViewModels
```bash
mv app/src/main/java/com/example/upscmate/ui/screens/practice/mock/MockTestViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/practice/
```

#### Syllabus Module ViewModels
```bash
mv app/src/main/java/com/example/upscmate/ui/screens/syllabus/SyllabusViewModel.kt \
   app/src/main/java/com/example/upscmate/ui/viewmodel/syllabus/
```

### 3. Package Updates

#### Study Module
```kotlin
// PomodoroTimerViewModel.kt
- package com.example.upscmate.ui.screens.study.pomodoro
+ package com.example.upscmate.ui.viewmodel.study

// MindMapViewModel.kt
- package com.example.upscmate.ui.screens.study.mindmap
+ package com.example.upscmate.ui.viewmodel.study

// FlashCardViewModel.kt
- package com.example.upscmate.ui.screens.study.flashcards
+ package com.example.upscmate.ui.viewmodel.study

// ResourceBankViewModel.kt, ResourceDetailViewModel.kt
- package com.example.upscmate.ui.screens.study.resources
+ package com.example.upscmate.ui.viewmodel.study

// StudyViewModel.kt, StudyProgressViewModel.kt, StudySessionViewModel.kt
- package com.example.upscmate.ui.screens.study
+ package com.example.upscmate.ui.viewmodel.study
```

#### Practice Module
```kotlin
// MockTestViewModel.kt
- package com.example.upscmate.ui.screens.practice.mock
+ package com.example.upscmate.ui.viewmodel.practice
```

#### Syllabus Module
```kotlin
// SyllabusViewModel.kt
- package com.example.upscmate.ui.screens.syllabus
+ package com.example.upscmate.ui.viewmodel.syllabus
```

### 4. Import Updates

#### Study Screens
```kotlin
// FlashcardsScreen.kt
- import com.example.upscmate.ui.screens.study.flashcards.FlashCardViewModel
+ import com.example.upscmate.ui.viewmodel.study.FlashCardViewModel

// MindMapScreen.kt
- import com.example.upscmate.ui.screens.study.mindmap.MindMapViewModel
+ import com.example.upscmate.ui.viewmodel.study.MindMapViewModel

// PomodoroScreen.kt
- import com.example.upscmate.ui.screens.study.pomodoro.PomodoroTimerViewModel
+ import com.example.upscmate.ui.viewmodel.study.PomodoroTimerViewModel

// ResourceBankScreen.kt, ResourceDetailScreen.kt
- import com.example.upscmate.ui.screens.study.resources.ResourceBankViewModel
- import com.example.upscmate.ui.screens.study.resources.ResourceDetailViewModel
+ import com.example.upscmate.ui.viewmodel.study.ResourceBankViewModel
+ import com.example.upscmate.ui.viewmodel.study.ResourceDetailViewModel
```

#### Practice Screens
```kotlin
// MockTestScreen.kt
- import com.example.upscmate.ui.screens.practice.mock.MockTestViewModel
+ import com.example.upscmate.ui.viewmodel.practice.MockTestViewModel
```

#### Syllabus Screens
```kotlin
// SyllabusScreen.kt
- import com.example.upscmate.ui.screens.syllabus.SyllabusViewModel
+ import com.example.upscmate.ui.viewmodel.syllabus.SyllabusViewModel
```

### 5. Dependency Injection Updates

```kotlin
// di/ViewModelModule.kt

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelModule {
    @Provides
    @ViewModelScoped
    fun provideStudyViewModel(
        // dependencies...
    ): StudyViewModel = StudyViewModel(/* ... */)

    // Add other ViewModel providers...
}
```

### 6. Testing Steps

1. **Build Verification**
```bash
./gradlew clean
./gradlew build
```

2. **Unit Tests**
```bash
# Run all ViewModel tests
./gradlew testDebugUnitTest --tests "*.ui.viewmodel.*"
```

3. **UI Tests**
```bash
# Run all UI tests
./gradlew connectedAndroidTest
```

4. **Manual Testing Checklist**
- [ ] Study feature navigation and functionality
- [ ] Practice module features
- [ ] Syllabus navigation and state management
- [ ] Profile screens and settings
- [ ] All ViewModel injections working
- [ ] State management preserved
- [ ] Navigation working correctly

### 7. Cleanup Steps

1. **Remove Empty Directories**
```bash
# Remove old viewmodel directories
rm -r app/src/main/java/com/example/upscmate/ui/viewmodels
rm -r app/src/main/java/com/example/upscmate/ui/screens/*/viewmodel
```

2. **Update Documentation**
- [ ] Update architecture documentation
- [ ] Update developer guides
- [ ] Update package structure documentation

### 8. Verification Checklist

1. **Code Structure**
- [ ] All ViewModels in correct packages
- [ ] No duplicate ViewModels
- [ ] Consistent naming conventions
- [ ] Proper package declarations

2. **Functionality**
- [ ] All features working
- [ ] State management preserved
- [ ] Navigation working
- [ ] Dependency injection working

3. **Build & Tests**
- [ ] Clean build passes
- [ ] All tests passing
- [ ] No import errors
- [ ] No runtime errors

### 9. Rollback Plan

1. **Before Starting**
- Create a new git branch: `viewmodel-consolidation`
- Commit current state

2. **During Migration**
- Commit after each major step
- Test frequently

3. **If Issues Occur**
```bash
git checkout main
git branch -D viewmodel-consolidation
```

### 10. Future Maintenance

1. **New ViewModels**
- Create in appropriate module directory under `ui/viewmodel/`
- Follow naming convention: `[Feature]ViewModel.kt`
- Add to dependency injection module if needed

2. **Package Structure**
- Keep ViewModels grouped by feature
- Maintain clear separation from UI components
- Follow established patterns

3. **Documentation**
- Update architecture diagrams
- Maintain package documentation
- Document any new patterns