## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-25 - Avoid O(N) operations in LazyColumn items lambda
**Learning:** Performing O(N) lookup operations (like `.find { }` on a list) directly inside the `items` lambda of a `LazyColumn` causes severe performance degradation, as these expensive operations are re-run on every composition of every item during scrolling.
**Action:** Always pre-compute a map (e.g., using `.associate { }` inside `remember`) outside of the `LazyColumn` and use O(1) map lookups inside the `items` lambda. Additionally, always provide a unique `key` to `items` to prevent unnecessary re-renders when the list data changes.
