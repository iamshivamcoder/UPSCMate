## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Missing Keys in LazyColumn/LazyRow Iterables
**Learning:** In Jetpack Compose, omitting the `key` parameter in `LazyColumn`/`LazyRow` items (especially when items are re-ordered or filtered, like in search results) forces Compose to track components by their positional index. This can lead to heavy and unnecessary UI recomposition, deteriorating scroll and search performance. Providing a stable, unique key (e.g., `item.id`) allows Compose to intelligently manage the lifecycle of each row.
**Action:** Always provide a stable, unique key to `items` inside Compose Lazy components, especially when rendering lists from view models or search inputs.
