## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-21 - Optimize Compose Lazy Layouts
**Learning:** Supplying unique, stable `key` parameters to Compose's Lazy Layouts (such as `LazyColumn`, `LazyRow`, and `LazyVerticalGrid`) `items` functions prevents unnecessary UI re-renders and improves scroll performance. Failing to provide a `key` or providing a duplicate `key` can lead to unstable lists, lag, or potential `IllegalStateException` crashes at runtime when list order changes.
**Action:** Always provide unique values (e.g. `it.id`, `it.year`, `it.timestamp`) to the `key` parameter in the `items()` lambda for Compose Lazy Components across all lists, grids, and collections instead of relying on default item positions.
