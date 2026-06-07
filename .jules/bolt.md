## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Missing unique key in dynamically filtered/sorted Lazy items
**Learning:** In Compose UI, missing a unique `key` parameter for `items` within `LazyColumn`/`LazyRow` can lead to poor scrolling performance or unnecessary re-renders when the underlying items list is dynamically filtered or sorted.
**Action:** Always provide a stable, unique `key` parameter to `LazyColumn`/`LazyRow` items (e.g. `items(itemsList, key = { it.id })`) to optimize recomposition when the list changes.
