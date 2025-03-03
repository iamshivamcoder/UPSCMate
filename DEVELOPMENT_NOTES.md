# UPSCMate Development Notes

## Current Observations and Guidelines

### File Structure Observations

1. **Duplicate Entity Classes**
   - There are two `MockTestEntity` classes:
     - `com.example.upscmate.data.database.entity.practice.MockTestEntity`
     - `com.example.upscmate.data.database.entity.practice.mocktest.MockTestEntity` (imported as `NewMockTestEntity`)
   - This indicates a transition or refactoring in progress
   - Both seem to be registered in AppDatabase.kt

2. **Directory Inconsistencies**
   - Some practice-related entities exist in both `practice/` and `practice/mocktest/`
   - This is reflected in COMPLETE_FILE_STRUCTURE.md with 🔄 markers
   - These inconsistencies should be maintained for now to avoid breaking existing code

### Action Items

1. **Bug Fixes**
   - [x] Verified MockTestEntity.kt is syntax-error free
   - [x] Checked FlashcardDao.kt and FlashcardEntity.kt which were marked with 🔄 - no syntax errors found
   - [ ] Review other files marked with 🔄 for potential improvements (not necessarily syntax errors)

2. **Documentation Updates**
   - [x] Updated FUTURE_FILE_MAPPING.md to reflect hybrid approach
   - [ ] Consider updating DATA_LAYER_GUIDE.md to acknowledge existing structure
   - [ ] Create dedicated migration guides for any future refactoring

3. **Future Refactoring Considerations**
   - Consider consolidating duplicate entities (MockTestEntity)
   - Determine which implementation should be the canonical version
   - Plan a gradual migration strategy that doesn't disrupt existing functionality

### File Status Findings

1. **Files Marked for Refactoring (🔄)**
   - Files marked with 🔄 in COMPLETE_FILE_STRUCTURE.md don't necessarily have syntax errors
   - They may be marked for refactoring for other reasons:
     - Consistency with newer implementations
     - Additional features needed
     - Optimizations or improvements
     - Alignment with architectural guidelines

2. **Duplicate File Analysis**
   - MockTestEntity exists in two locations:
     - `practice/MockTestEntity.kt` - standard implementation
     - `practice/mocktest/MockTestEntity.kt` - newer implementation aliased as `NewMockTestEntity`
   - Both are currently registered in the AppDatabase
   - This suggests an in-progress migration to a new structure

### Development Guidelines

1. **Existing Code**
   - Maintain current structure and patterns
   - Fix bugs without unnecessary refactoring
   - Document any workarounds needed for consistency

2. **New Code**
   - Follow stricter guidelines in FUTURE_FILE_MAPPING.md
   - Place in appropriate directories following clean architecture
   - Document relationships to existing code when necessary

## Long-term Recommendations

1. **Code Consolidation**
   - Plan feature-by-feature consolidation
   - Update references systematically
   - Add comprehensive tests before refactoring

2. **Structure Streamlining**
   - Remove deprecated implementations after verification
   - Standardize naming conventions
   - Improve documentation of architectural decisions

3. **Technical Debt Reduction**
   - Schedule periodic refactoring sessions
   - Prioritize areas with most duplication/confusion
   - Balance with feature development