## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Optimize LazyColumn re-renders with unique keys
**Learning:** In Jetpack Compose, LazyColumn and LazyRow items re-render unnecessarily when list data changes if they aren't provided a stable, unique `key`. This can cause performance bottlenecks in lists that are filtered or sorted frequently.
**Action:** Always provide a `key` parameter to `items` and `itemsIndexed` blocks in Lazy layouts using a unique identifier from the data model (e.g., `id`, `uuid`) to let Compose smartly track item positions and avoid unnecessary recompositions.
