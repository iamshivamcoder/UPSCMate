## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.
## 2026-06-08 - Memoizing List Sorting in LazyColumn
**Learning:** In Jetpack Compose, passing a dynamically sorted list (like `uiState.list.sortedBy { ... }`) directly to the `items` block of a `LazyColumn` causes an O(n log n) sorting operation to run on every recomposition of the screen. This severely degrades scrolling performance for longer lists.
**Action:** Use `remember(key) { ... }` to memoize the sorted list outside of the `LazyColumn` and pass the memoized list to the `items` block so the sorting only occurs when the underlying data changes.
