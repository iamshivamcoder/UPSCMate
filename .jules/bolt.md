## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-25 - Avoid O(N) Lookups and Missing Keys in Compose LazyColumn Items
**Learning:** Using `O(N)` list lookups (like `.find {}`) inside a `LazyColumn`'s `items` lambda can severely degrade scrolling performance, especially when items might be re-rendered. Moreover, failing to provide a unique, stable `key` parameter to `items` can cause unnecessary recompositions or state issues.
**Action:** Always pre-compute a lookup map outside the `LazyColumn` (e.g., using `associateBy` inside `remember`) for `O(1)` access, and ensure that `items` is called with a stable `key` parameter (e.g., `key = { it.id }`) to optimize Compose UI rendering performance.
