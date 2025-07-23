# Typography Best Practices for UPSC Mate App

## Introduction

Effective typography is crucial for educational apps like UPSC Mate. This guide provides best practices for using typography in the app to create a professional, readable, and visually appealing user experience.

## Typography System Overview

The UPSC Mate app uses a carefully designed typography system with two primary font categories:
- **Serif fonts** for headers (providing an academic, authoritative feel)
- **Sans-serif fonts** for body text (maximizing readability on screens)

## General Typography Guidelines

### 1. Maintain Visual Hierarchy

Establish a clear information hierarchy using typography:
- Use larger styles (display, headline) for important headers
- Use medium styles (title) for section headers
- Use smaller styles (body, label) for detailed content
- Never skip levels in a hierarchy (e.g., don't jump from headlineLarge to headlineSmall)

### 2. Use Content-Specific Text Styles

Apply the appropriate text style based on content type:
- **Questions**: Use `UPSCMateTextStyles.questionText` for exam questions and practice tests
- **Explanations**: Use `UPSCMateTextStyles.explanationText` for detailed explanations
- **Study Notes**: Use `UPSCMateTextStyles.studyNoteText` for condensed information
- **Flashcards**: Use `UPSCMateTextStyles.flashcardTitle` and `UPSCMateTextStyles.flashcardContent`
- **Quotes**: Use `UPSCMateTextStyles.quoteText` for quotations and citations
- **Key Points**: Use `UPSCMateTextStyles.keyPointText` for important information
- **Statistics**: Use `UPSCMateTextStyles.statisticsText` for numerical data

### 3. Optimize for Readability

- Use proper line height (already defined in text styles)
- Ensure sufficient contrast between text and background
- Add appropriate padding around text blocks
- Keep line lengths comfortable (generally 50-75 characters per line)
- Use paragraph breaks for long content blocks

### 4. Text Formatting Guidelines

- Use bold sparingly for emphasis
- Avoid all-caps text except for very small UI elements
- Don't use underlining (it can be confused with links)
- Consider using color for emphasis (following the app's color system)
- Use italic only for quotes or specific emphasis

## Subject-Specific Typography Guidelines

### History

- Use `headlineMedium` for major historical periods
- Use `titleLarge` for significant events
- Consider using `quoteText` for historical quotes

### Geography

- Use `headlineMedium` for geographical categories
- Use `titleLarge` for specific regions/features
- Use `statisticsText` for geographical statistics

### Economics & Polity

- Use `headlineSmall` for concept headings
- Use `bodyLarge` for detailed explanations
- Use `keyPointText` for important concepts

### Current Affairs

- Use `titleLarge` for news topics
- Use `bodyMedium` for details
- Use `keyPointText` for analysis points

## Common Typography Issues to Avoid

1. **Inconsistent styling**: Stick to defined text styles
2. **Too many font variations**: Limit emphasis techniques
3. **Poor contrast**: Ensure text is readable against backgrounds
4. **Overly small text**: Avoid going smaller than `bodySmall` for important content
5. **Text crowding**: Add adequate spacing between text blocks

## Implementation Examples

Use MaterialTheme typography for UI elements:
```kotlin
Text("Section Title", style = MaterialTheme.typography.headlineMedium)
```

Use UPSCMateTextStyles for specific content types:
```kotlin
Text("What is the capital of India?", style = UPSCMateTextStyles.questionText)
```

## Accessibility Considerations

- Text should scale properly with system font size changes
- Maintain sufficient contrast ratios (4.5:1 minimum for normal text)
- Support dark mode with appropriate text colors
- Consider font size adjustments for different screen sizes

---

By following these typography guidelines, you'll create a consistent, readable, and professional experience throughout the UPSC Mate app.