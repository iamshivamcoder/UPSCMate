## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - [Provide stable keys for Lazy lists to avoid unnecessary re-renders]
**Learning:** In Jetpack Compose, missing `key` parameters in `LazyColumn`/`LazyRow` items can cause unnecessary structural recalculations and re-renders when list data changes or local state (like `isExpanded`) toggles. This is explicitly called out as an optimization pattern to avoid performance bottlenecks on long lists.
**Action:** Always provide a stable, unique `key` parameter to `items` within Lazy components (e.g. `items(items = myList, key = { it.id })`) to help Compose optimally track index changes and preserve state without wasteful recomposition.
