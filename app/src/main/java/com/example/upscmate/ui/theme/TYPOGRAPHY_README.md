# Typography System for UPSCMate App

## Overview

The UPSCMate app uses a carefully designed typography system to create a premium, professional look that enhances readability and establishes a clear visual hierarchy. This document explains our typography choices and how to use them in the app.

## Design Philosophy

Our typography system follows these key principles:

1. **Hierarchical Clarity**: Distinct visual separation between different text elements
2. **Professional Appearance**: Academic and authoritative feel suitable for UPSC preparation
3. **Optimized Readability**: Comfortable reading experience for extended study sessions
4. **Consistent Visual Language**: Unified text appearance across the app

## Font Families

We use a combination of fonts to achieve our design goals:

- **Serif Fonts (Headers)**: Used for headings to provide an academic, authoritative feel
- **Sans-Serif Fonts (Body)**: Used for body text to maximize readability on screens

## Typography Scale

Our typography system follows a carefully designed scale:

### Heading Typography

| Style | Font | Weight | Size | Line Height | Letter Spacing | Use Case |
|-------|------|--------|------|-------------|---------------|----------|
| `displayLarge` | Serif | Light | 57sp | 64sp | -0.25sp | Hero headers, splash screens |
| `displayMedium` | Serif | Light | 45sp | 52sp | 0sp | Major section headers |
| `displaySmall` | Serif | Normal | 36sp | 44sp | 0sp | Important announcements |
| `headlineLarge` | Serif | SemiBold | 32sp | 40sp | 0sp | Primary headers |
| `headlineMedium` | Serif | SemiBold | 28sp | 36sp | 0sp | Section headers |
| `headlineSmall` | Serif | SemiBold | 24sp | 32sp | 0sp | Subsection headers |
| `titleLarge` | Serif | Bold | 22sp | 28sp | 0sp | Card headers, important UI elements |

### Body Typography

| Style | Font | Weight | Size | Line Height | Letter Spacing | Use Case |
|-------|------|--------|------|-------------|---------------|----------|
| `titleMedium` | Sans-Serif | Bold | 18sp | 24sp | 0.1sp | Emphasized UI elements |
| `titleSmall` | Sans-Serif | Medium | 16sp | 22sp | 0.1sp | Minor UI elements |
| `bodyLarge` | Sans-Serif | Normal | 16sp | 24sp | 0.5sp | Primary body text |
| `bodyMedium` | Sans-Serif | Normal | 14sp | 20sp | 0.25sp | Secondary body text |
| `bodySmall` | Sans-Serif | Normal | 12sp | 16sp | 0.4sp | Supporting text, captions |
| `labelLarge` | Sans-Serif | Medium | 14sp | 20sp | 0.1sp | Buttons, interactive elements |
| `labelMedium` | Sans-Serif | Medium | 12sp | 16sp | 0.5sp | Small buttons, tags |
| `labelSmall` | Sans-Serif | Medium | 11sp | 16sp | 0.5sp | Smallest interactive elements |

## UPSC-Specific Text Styles

In addition to the Material 3 typography styles, we've created custom text styles for UPSC-specific content:

| Style | Font | Weight | Size | Line Height | Letter Spacing | Use Case |
|-------|------|--------|------|-------------|---------------|----------|
| `questionText` | Sans-Serif | Medium | 17sp | 26sp | 0.15sp | Exam questions, practice tests |
| `explanationText` | Sans-Serif | Normal | 15sp | 24sp | 0.5sp | Explanations for questions |
| `studyNoteText` | Sans-Serif | Normal | 14sp | 22sp | 0.25sp | Study notes, condensed content |
| `flashcardTitle` | Serif | SemiBold | 20sp | 28sp | 0sp | Flashcard titles |
| `flashcardContent` | Sans-Serif | Normal | 16sp | 24sp | 0.5sp | Flashcard content |
| `quoteText` | Serif | Normal, Italic | 16sp | 24sp | 0.5sp | Quotes, citations |
| `keyPointText` | Sans-Serif | Medium | 15sp | 22sp | 0.25sp | Important facts, key points |
| `statisticsText` | Sans-Serif | Medium | 18sp | 24sp | 0sp | Statistics, numerical data |

## Usage Guidelines

1. **Heading Text**:
   - Use serif styles for all headings
   - Maintain proper hierarchy (don't skip levels)
   - Avoid using display styles too frequently

2. **Body Text**:
   - Use sans-serif styles for all body content
   - `bodyLarge` for primary content
   - `bodyMedium` for secondary content
   - `bodySmall` for tertiary/supporting content

3. **Interactive Elements**:
   - Use label styles for buttons and interactive elements
   - Ensure sufficient contrast with backgrounds

4. **Custom Styles**:
   - Use appropriate UPSC-specific styles for specialized content
   - Maintain consistency within content types (e.g., use `questionText` for all exam questions)

## Implementation

The typography system is implemented in `Typography.kt` and integrated into the app's theme in `Theme.kt`. To use these styles in your Composables:

```kotlin
// For Material 3 typography styles
Text("Heading Example", style = MaterialTheme.typography.headlineMedium)

// For UPSC-specific styles
Text("Question Example", style = UPSCMateTextStyles.questionText)
```

This typography system is designed to be flexible and scalable while maintaining visual consistency across the UPSCMate app.