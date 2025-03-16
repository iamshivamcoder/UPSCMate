# UPSC Mate App Functionality Test Plan

## Overview
This test plan provides a systematic approach to verify the functionality of the UPSC Mate app. Follow these steps to ensure that all key features are working as expected.

## Prerequisites
1. Latest app build installed
2. Access to a real test account (with permission)
3. Internet connection available
4. Debug logging enabled
5. Backup of production data (if testing in production environment)

## Test Categories

### A. Authentication
1. **Sign Up**
   - Create a new account with email and password
   - Verify email verification flow
   - Check error handling for invalid inputs

2. **Sign In**
   - Sign in with valid credentials
   - Test incorrect password handling
   - Verify "Forgot Password" functionality

3. **Profile Management**
   - Update profile information
   - Change profile picture
   - Test password change functionality

### B. Core Navigation
1. **Bottom Navigation**
   - Verify all four tabs work: Study, Practice, Syllabus, Profile
   - Check navigation state preservation when switching tabs
   - Ensure proper highlighting of current tab

2. **Deep Linking**
   - Test deep links to specific content
   - Verify back navigation works correctly
   - Check proper state restoration

### C. Study Features
1. **Study Sessions**
   - Create a new study session
   - Pause/resume functionality
   - Complete session and verify stats update

2. **Notes**
   - Create a new note
   - Edit existing notes
   - Delete notes
   - Verify rich text formatting

3. **Resources**
   - Browse and filter resource categories
   - Open and view resource content
   - Test download functionality if applicable
   - Search resources

### D. Practice Features
1. **Daily Challenge**
   - Access and complete daily challenge
   - Verify score calculation
   - Check progress tracking

2. **Custom Practice**
   - Create custom practice sessions with different parameters
   - Test question navigation
   - Verify answer submission and feedback

3. **Mock Tests**
   - Start a mock test session
   - Navigate through questions
   - Submit test and view results
   - Check analytics after test completion

### E. Syllabus Features
1. **Syllabus Navigation**
   - Browse through different syllabus sections
   - Check content loading and rendering
   - Verify topic hierarchy display

2. **Progress Tracking**
   - Mark topics as completed
   - Check progress indicators update
   - Verify overall progress calculation

3. **Subject Details**
   - Open individual subjects
   - View topic lists
   - Check content rendering

### F. Profile Features
1. **Profile Information**
   - View profile data
   - Verify stats display
   - Check study streak calculation

2. **Onboarding**
   - Complete profile onboarding process
   - Verify data is saved correctly
   - Check navigation after completion

3. **Settings**
   - Change app theme
   - Modify notification preferences
   - Test other settings options

## Testing Procedure

### For Each Feature
1. **Preparation**