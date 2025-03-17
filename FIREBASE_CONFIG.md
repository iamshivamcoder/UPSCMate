# Firebase Configuration Instructions

## Fixing Permission Issues and App Check Configuration

### 1. Firebase App Check Setup

To resolve the "Too many attempts" error with Firebase App Check:

1. **Register Debug Token**:
   - Go to Firebase Console: https://console.firebase.google.com/
   - Select your project
   - Navigate to Project Settings > App Check
   - In the "App Check token registration for debug builds" section:
     - Choose your Android app from the dropdown
     - Click the "Debug token" button in the app to get the token value
     - Enter that token in the console
     - Click "Register token"

2. **Enable Play Integrity**: 
   - In App Check settings, enable the Play Integrity provider for your Android app
   - Save the changes

### 2. Firebase Security Rules

To fix the "Missing or insufficient permissions" error:

1. **Deploy Firestore Rules**:
   - Install Firebase CLI tools if not already installed:
     ```
     npm install -g firebase-tools
     ```
   - Log in to Firebase:
     ```
     firebase login
     ```
   - Initialize Firebase in your project if not already done:
     ```
     firebase init
     ```
     Select Firestore when prompted
   
   - Deploy the provided security rules:
     ```
     firebase deploy --only firestore:rules
     ```

2. **Verify Rules in Console**:
   - Go to Firebase Console
   - Navigate to Firestore Database > Rules
   - Confirm that the rules match what's in your `firestore.rules` file

### 3. App Debug Mode

If you continue to experience issues:

1. In the app's debug screen, check "App Check Status"
2. If rate limiting is detected, wait 15 minutes before trying again
3. Make sure the app is using the debug token in development builds

These changes will ensure your app can:
- Properly authenticate with Firebase App Check
- Access user profiles and other data through Firestore
- Gracefully handle any permission or rate limit errors