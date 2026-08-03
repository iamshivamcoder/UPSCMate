## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Avoid O(N) `.find { }` lookups inside LazyColumn `items()` blocks
**Learning:** Performing list lookups using `.find { }` inside `items()` blocks of a `LazyColumn` (or any loop inside Compose) causes O(N) operations per item rendered, leading to O(N^2) complexity during recompositions, which degrades scrolling and rendering performance.
**Action:** Pre-compute a lookup `Map` (using `.associateBy { }`) wrapped in a `remember` block before the `LazyColumn` or loop to reduce the lookup complexity to O(1) inside the `items()` block.
