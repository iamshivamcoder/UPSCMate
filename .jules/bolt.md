## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2026-06-27 - Adding unique keys to LazyColumn items
**Learning:** Providing a stable, unique `key` parameter to `items` blocks in Jetpack Compose `LazyColumn`/`LazyRow` is a critical performance optimization. It allows Compose to track list items across recompositions (e.g., during filtering or reordering), avoiding unnecessary destruction and recreation of composables, preventing UI jank.
**Action:** Added unique keys (like `id` or `year`) to `LazyColumn` items in `TopicComponents.kt` and `PYQScreen.kt` where filtering and expansion occur.
