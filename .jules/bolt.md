## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-25 - Prevent Unnecessary Recompositions in Compose Lazy Lists
**Learning:** Calling `SimpleDateFormat` inside `LazyColumn` iterations for object formatting creates expensive re-allocations and re-calculations on scroll or state update. Also, omitting the `key` parameter in Compose `items()` forces Compose to use positional indexing, resulting in unnecessary recompositions and degraded scrolling performance when list ordering changes or structural modifications occur.
**Action:** Caching `SimpleDateFormat` globally as a top-level property and providing stable IDs to the `key` parameter (like `{ it.timestamp }`, `{ it.year }`, `{ it.component1() }`) allows Compose to intelligently skip identical list items instead of recomposing the entire view unnecessarily.
