## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Adding stable keys to LazyList items
**Learning:** Using `LazyColumn` and `LazyVerticalGrid` without unique `key` parameters for items can lead to unnecessary re-renders in Jetpack Compose, degrading performance, especially for long lists or when the data changes (e.g., reordering, filtering).
**Action:** Added `key` parameters to `items` blocks in various Compose UI files across the app to provide stable identifiers and improve recomposition performance.
