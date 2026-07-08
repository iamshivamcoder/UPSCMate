## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2025-05-18 - Optimized LazyColumn Lookups
**Learning:** Found O(N) operations (e.g., `list.find { it.id == id }`) being performed inside `items` lambdas of `LazyColumn`s. Since the lambda runs for every visible item, this results in O(N^2) complexity, leading to severe scroll jank on longer lists.
**Action:** When filtering or enriching data in `LazyColumn`s, pre-compute a lookup map outside the `LazyColumn` block using `.associateBy()`. This changes the O(N) lookup inside the scroll to an O(1) hash map lookup. Additionally, always provide stable IDs using the `key` parameter to prevent unnecessary `LazyColumn` item recompositions.
