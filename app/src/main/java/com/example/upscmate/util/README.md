# Utility Packages

This directory contains organized utility packages and classes used across the application.

## Package Organization

The utilities have been organized into the following packages:

### util.core
- **FlowUtils.kt**: Flow extensions and reactive programming helpers
- **TimeUtils.kt**: Date and time formatting and manipulation
- **Resource.kt**: Generic wrapper for data operations with states, including a compatibility layer for resource handling

### util.text
- **FormatUtils.kt**: Number, percentage, and currency formatting

### util.io
- **FileUtils.kt**: File operations, size formatting, and type detection

### util (root)
- **DatabaseRecoveryUtil.kt**: Database backup and recovery tools
- **BuildErrorDiagnostic.kt**: Build diagnostic utilities

## Usage Examples

### Core Utilities

```kotlin
import com.example.upscmate.util.core.FlowUtils
import com.example.upscmate.util.core.TimeUtils
import com.example.upscmate.util.Resource

// Flow utilities
val resultFlow = dataFlow.asResult()
val retriedFlow = dataFlow.retryWithDelay(maxAttempts = 3, delayMs = 1000)

// Time utilities
val formattedTime = TimeUtils.formatTime(125) // "02:05"
val formattedDate = TimeUtils.formatDate(timestamp) // "Jan 5, 2023"
val relativeTime = TimeUtils.formatRelativeTime(timestamp) // "2 hours ago"
```

### Text Formatting

```kotlin
import com.example.upscmate.util.text.FormatUtils

// Format percentage
val percentage = FormatUtils.formatPercentage(0.756f) // "75.6%"

// Format currency
val price = FormatUtils.formatCurrency(1299.99) // "₹1,299.99"

// Format numbers
val formattedNumber = FormatUtils.formatNumber(1000000) // "1,000,000"
```

### File Operations

```kotlin
import com.example.upscmate.util.io.FileUtils

// Format file size
val size = FileUtils.formatFileSize(2500000) // "2.5 MB"

// Check file type
val isImage = FileUtils.isImageFile("photo.jpg") // true
val isDocument = FileUtils.isDocumentFile("report.pdf") // true
```

## Maintenance Guidelines

1. **Package Organization**: Place utilities in the appropriate package based on functionality
2. **Naming Convention**: Use descriptive names ending with "Utils"
3. **Documentation**: Include KDoc comments for all public methods
4. **Testing**: Unit test utility functions to ensure correctness