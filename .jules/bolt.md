## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-19 - Using Stable Keys in Compose Lazy Lists
**Learning:** Not providing a unique, stable `key` parameter to `items` inside `LazyColumn`, `LazyRow`, or `LazyVerticalGrid` can cause Compose to unnecessarily recalculate and re-render list items during UI updates (like scrolling, data loading, or filtering). This significantly affects UI rendering performance, especially for long lists or when the items contain complex UI logic.
**Action:** Always provide a stable, unique `key` parameter (like `key = { it.id }`) to `LazyColumn`/`LazyRow` items to optimize Compose UI rendering performance.
