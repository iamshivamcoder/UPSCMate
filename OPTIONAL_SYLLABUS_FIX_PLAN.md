## Optional Syllabus Fix Implementation Plan

### Problem Statement
The optional syllabus content is not properly displaying in the optional subject screen. Users need to see the complete syllabus content for optional subjects (particularly Psychology Paper I and Paper II) to effectively prepare for their UPSC exams.

### Current Status
- OptionalSubjectEntity has been created with fields for paperOneSyllabus and paperTwoSyllabus
- OptionalSubjectScreen has been implemented but may not be correctly displaying the syllabus content
- Data is likely not being properly loaded or rendered in the UI

### Implementation Plan

#### 1. Diagnose Current Issues (Day 1)

**Data Inspection**
- [ ] Verify database contains proper syllabus content for optional subjects
  ```kotlin
  // Command to check database content
  val optionalSubjects = optionalSubjectDao.getAllOptionalSubjects().first()
  optionalSubjects.forEach { subject ->
      Timber.d("Subject: ${subject.name}")
      Timber.d("Paper I Syllabus: ${subject.paperOneSyllabus?.take(100)}...")
      Timber.d("Paper II Syllabus: ${subject.paperTwoSyllabus?.take(100)}...")
  }
  ```

**UI Investigation**
- [ ] Debug SyllabusViewModel to verify data flow
  ```kotlin
  // Add debug logs in SyllabusViewModel
  Timber.d("Loading optional subject: $subjectId")
  Timber.d("Subject data: ${subject}")
  Timber.d("Paper I Syllabus length: ${subject.paperOneSyllabus?.length ?: 0}")
  Timber.d("Paper II Syllabus length: ${subject.paperTwoSyllabus?.length ?: 0}")
  ```

- [ ] Check if syllabus content is reaching the UI components
  ```kotlin
  // Add debug in Composable
  Timber.d("Rendering syllabus for ${subjectName} with content length: ${syllabus?.length ?: 0}")
  ```

#### 2. Fix Data Loading (Day 1-2)

**Ensure Proper Data Population**
- [ ] Update the JSON loader to properly extract and populate syllabus content
  ```kotlin
  // Ensure JSON loader extracts syllabus content
  val paperOneSyllabus = json.optString("paperOneSyllabus")
  val paperTwoSyllabus = json.optString("paperTwoSyllabus")
  ```

**Update Repository Implementation**
- [ ] Modify SubjectRepositoryImpl to correctly map syllabus data
  ```kotlin
  // Update the mapping logic in SubjectRepositoryImpl
  SubjectEntity(
      // Existing fields...
      paperOneSyllabus = optionalSubject.paperOneSyllabus,
      paperTwoSyllabus = optionalSubject.paperTwoSyllabus
  )
  ```

#### 3. Enhance UI Display (Day 2-3)

**Update CommonSubjectDetailScreen**
- [ ] Ensure the screen properly displays syllabus content sections
  ```kotlin
  // Add proper syllabus section display
  if (!syllabus.isNullOrEmpty()) {
      Text(
          text = "Syllabus",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(top = 16.dp)
      )
      Text(
          text = syllabus,
          style = MaterialTheme.typography.bodyMedium,
          modifier = Modifier.padding(top = 8.dp)
      )
  }
  ```

**Create Expandable Syllabus Sections**
- [ ] Implement expandable sections for better readability
  ```kotlin
  // Create expandable sections for syllabus content
  @Composable
  fun SyllabusSection(
      title: String,
      content: String,
      initiallyExpanded: Boolean = false
  ) {
      var expanded by remember { mutableStateOf(initiallyExpanded) }
      
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
      ) {
          Row(
              modifier = Modifier
                  .fillMaxWidth()
                  .clickable { expanded = !expanded }
                  .padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
          ) {
              Text(
                  text = title,
                  style = MaterialTheme.typography.titleMedium,
                  modifier = Modifier.weight(1f)
              )
              Icon(
                  imageVector = if (expanded) 
                      Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                  contentDescription = if (expanded) "Collapse" else "Expand"
              )
          }
          
          if (expanded) {
              Text(
                  text = content,
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
              )
          }
      }
  }
  ```

#### 4. Add Missing Content (Day 3)

**Update JSON Resources**
- [ ] Ensure syllabus content JSON files contain proper data
  ```json
  {
    "id": 21,
    "name": "Psychology Paper I",
    "code": "PSY-1",
    "paperOneSyllabus": "1. Foundations of Psychology...",
    "paperTwoSyllabus": null
  },
  {
    "id": 22,
    "name": "Psychology Paper II",
    "code": "PSY-2",
    "paperOneSyllabus": null,
    "paperTwoSyllabus": "1. Psychology in the Indian context..."
  }
  ```

**Update Database**
- [ ] Run a one-time update to ensure all data is populated
  ```kotlin
  // Update database with missing syllabus content
  viewModel.onEvent(SyllabusEvent.UpdateSyllabusFromJson)
  ```

#### 5. Testing & Validation (Day 4)

**Unit Tests**
- [ ] Test repository methods for retrieving syllabus content
  ```kotlin
  @Test
  fun `getSubjectById should return optional subject with syllabus`() = runTest {
      // Arrange
      val subjectId = 21L
      val expected = "Test Syllabus Content"
      
      // Mock behavior
      // ...
      
      // Act
      val result = repository.getSubjectById(subjectId)
      
      // Assert
      assertEquals(expected, result?.paperOneSyllabus)
  }
  ```

**UI Tests**
- [ ] Verify screen displays syllabus content properly
  ```kotlin
  @Test
  fun optionalSubjectScreen_displaysSyllabusContent() {
      // Arrange
      // ...
      
      // Act
      composeTestRule.setContent {
          OptionalSubjectScreen(subjectId = 21, navController = navController)
      }
      
      // Assert
      composeTestRule.onNodeWithText("Foundations of Psychology").assertIsDisplayed()
  }
  ```

#### 6. Documentation Update (Day 4-5)

**Code Documentation**
- [ ] Add proper documentation for enhanced code
  ```kotlin
  /**
   * Displays the syllabus content for optional subjects with expandable sections
   * for better readability and navigation.
   *
   * @param syllabus The syllabus content to display
   * @param modifier Modifier for customizing the layout
   */
  @Composable
  fun SyllabusContent(syllabus: String?, modifier: Modifier = Modifier) {
      // Implementation...
  }
  ```

**User Documentation**
- [ ] Update help resources to guide users on accessing syllabus content