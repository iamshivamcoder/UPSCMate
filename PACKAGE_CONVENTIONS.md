# Package Naming Conventions

This guide outlines the package naming conventions used in the UPSCMate app to maintain consistency and clarity.

## General Rules

1. **Use Singular Form**
   - ✅ Use: `model`, `util`, `repository`, `mapper`
   - ❌ Avoid: `models`, `utils`, `repositories`, `mappers`

2. **Feature-based Organization**
   - Group related classes by feature within their appropriate layer
   - Example: `domain.mapper.study`, `domain.mapper.practice`

## Utility Package Structure

Utilities are organized into logical subpackages:

- **util.core**: Core utilities used across all layers
  - `FlowUtils.kt`: Flow extensions and reactive programming helpers
  - `TimeUtils.kt`: Date and time formatting and manipulation

- **util.text**: Text formatting and processing utilities
  - `FormatUtils.kt`: Number, percentage, and currency formatting

- **util.io**: File and I/O related utilities 
  - `FileUtils.kt`: File operations, size formatting, type detection

- **util.ui**: UI-specific utilities
  - `ViewExtensions.kt`: Extensions for view-related operations

## Mapper Placement

Mapper classes should be placed only in the domain layer:

- ✅ Correct: `domain.mapper.{feature}.{Entity}Mapper`
- ❌ Incorrect: `data.mapper.{feature}.{Entity}Mapper`

This ensures a clear separation of concerns and follows the dependency rule of Clean Architecture (inner layers should not depend on outer layers).

## Implementation Tips

1. When creating new packages, always use the singular form
2. If you find packages using plural form, consider refactoring for consistency
3. Use descriptive, consistent naming across all layers
4. Follow proper capitalization: package names in lowercase, class names in PascalCase