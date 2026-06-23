## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Stable Keys in Lazy Lists for Performance
**Learning:** Providing stable `key` parameters to Compose Lazy lists (`LazyColumn`, `LazyVerticalGrid`) items significantly improves UI scrolling performance by allowing Compose to smartly identify, reorder, and prevent unnecessary recompositions of items when the underlying data changes. Avoid relying on positional indices, especially for dynamically reordered or filtered lists.
**Action:** Replaced `items(size)` with `items(list, key = { unique_id })` across various app screens to optimize scrolling rendering.
