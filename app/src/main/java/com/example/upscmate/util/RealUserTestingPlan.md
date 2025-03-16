# UPSC Mate Real User Testing Plan

## Introduction
This document provides guidance for safely testing the UPSC Mate app with real user data. Since the app serves real users, we must ensure testing doesn't compromise user data or experience.

## Testing Prerequisites

1. **Environment Setup**
   - Debug build with logging enabled
   - Proper Firebase AppCheck configuration
   - Access to a controlled test account
   - Network connection with appropriate permissions

2. **Test Account Requirements**
   - Use a dedicated test account with explicit permission
   - Avoid using administrator/developer accounts for regular testing
   - Ensure the test account has appropriate permission scope

## Core Feature Testing

### 1. Authentication Flow

**Test Steps:**
1. Launch app and verify Firebase initialization logs
2. Sign in with test credentials
3. Verify Authentication state changes in logs
4. Check for any AppCheck errors or Firebase connectivity issues

**Expected Results:**
- No Firebase initialization errors
- Successful authentication with proper state transitions
- No AppCheck provider errors in logs

### 2. Profile & Onboarding

**Test Steps:**
1. Navigate to Profile screen
2. Verify profile data loads correctly (name, stats, streak)
3. Check if onboarding state is correctly determined
4. If onboarding required, complete the process with valid data
5. Verify data persistence after completion

**Expected Results:**
- Profile displays correct user information
- Onboarding state correctly determined based on profile data
- Onboarding completion updates user profile and persists changes
- Proper redirection after onboarding completion

### 3. Study Features

**Test Steps:**
1. Navigate to Study tab
2. Create and complete a study session
3. Verify session data is recorded properly
4. Check stats update on profile screen

**Expected Results:**
- Study session creation works without errors
5. Session data properly saved to backend
6. Stats reflect completed study time

### 4. Practice Features

**Test Steps:**
1. Navigate to Practice tab
2. Complete a practice session or mock test
3. Check results calculation
4. Verify analytics update

**Expected Results:**
- Practice session loads with valid questions
- Results calculated correctly
- Data properly synced with backend

### 5. Syllabus Navigation

**Test Steps:**
1. Navigate to Syllabus tab
2. Browse different subjects and topics
3. Mark topics as completed
4. Verify progress indicators update

**Expected Results:**
- Syllabus content loads properly
- Navigation between subjects works
- Progress tracking updates when topics are marked complete

## Data Integrity Verification

After each test operation, verify:

1. **Local Database Consistency**
   - Check that local Room database reflects the changes
   - Verify entity relationships are maintained

2. **Firebase Synchronization**
   - Confirm data is properly synced to Firebase
   - Check for any sync errors in logs

3. **UI State Updates**
   - Verify UI components update to reflect data changes
   - Check for any UI inconsistencies or lag

## Troubleshooting Common Issues

### Firebase AppCheck Errors
If logs show "No AppCheckProvider installed":
1. Verify AppCheck initialization in Application.onCreate()
2. Check Firebase dependencies in build.gradle
3. Ensure proper provider is used based on build type

### Authentication Issues
If sign-in fails or user data doesn't load:
1. Check Firebase Auth initialization
2. Verify internet connectivity
3. Check Firebase security rules
4. Look for token expiration issues

### Performance Problems
If UI becomes unresponsive:
1. Check if Firebase operations are running on background threads
2. Look for excessive recomposition in Compose UI
3. Monitor memory usage for leaks

## Reporting Issues

When reporting issues:
1. Include relevant logs, but remove any personal user data
2. Specify the exact steps to reproduce
3. Note environment details (device, OS version)
4. Use issue templates for consistency

## Data Privacy Guidelines

1. **Never share real user data** in issue reports or logs
2. **Sanitize all logs** before sharing them
3. **Avoid screenshots** that contain real user information
4. **Clean up test data** after testing is complete

## Safe Testing Practices

1. **Read before Write** - Test read operations before making changes
2. **Reversible Changes** - When testing, make changes that can be undone
3. **Incremental Testing** - Test one feature at a time
4. **Validate assumptions** - Don't assume data exists, check first
5. **Clean up** - Always restore state after testing