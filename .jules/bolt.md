## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-19 - Optimizing LazyColumn/LazyRow/LazyVerticalGrid performance with `key`
**Learning:** Re-renders of items in a `LazyColumn`, `LazyRow` or `LazyVerticalGrid` can be expensive when items are inserted, deleted, or reordered (or simply recomposed). By providing a unique, stable `key` to `items()`, Jetpack Compose can smartly map data to UI nodes, resulting in significantly fewer re-renders and better scrolling performance.
**Action:** Always provide a stable `key` parameter to `items()` calls in Lazy layouts if the elements have a unique identifier.
