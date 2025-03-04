# Utility Package

This package contains utility classes and functions used across the application.

## Contents

- **Resource.kt**: Generic wrapper class for handling API and data operation results with success, error, and loading states.
- **FlowUtils.kt**: Extension functions for Kotlin Flow API, including error handling, retry mechanisms, and result transformation.
- **TimeUtils.kt**: Utilities for time-related operations like formatting.
- **DatabaseRecoveryUtil.kt**: Tools for database backup and recovery operations.
- **BuildErrorDiagnostic.kt**: Diagnostic utilities to help with build issues.

## Usage

Import the required utilities using:

```kotlin
import com.example.upscmate.util.Resource
import com.example.upscmate.util.FlowUtils
import com.example.upscmate.util.TimeUtils
import com.example.upscmate.util.DatabaseRecoveryUtil
```

### Example: Using Resource

```kotlin
fun fetchData(): Flow<Resource<List<Item>>> = flow {
    emit(Resource.Loading())
    try {
        val result = api.getItems()
        emit(Resource.Success(result))
    } catch (e: Exception) {
        emit(Resource.Error("Failed to fetch items", e))
    }
}
```

### Example: Using FlowUtils

```kotlin
// Convert a flow to a Result flow with error handling
val resultFlow = dataFlow.asResult()

// Add retry logic to a flow
val retriedFlow = dataFlow.retryWithDelay(maxAttempts = 3, delayMs = 1000)
```

### Example: Using TimeUtils

```kotlin
// Format seconds into MM:SS format
val formattedTime = TimeUtils.formatTime(seconds = 125) // Returns "02:05"
```