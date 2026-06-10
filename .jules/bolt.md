## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Memoizing expensive array operations in LazyColumn
**Learning:** Performing expensive array operations like `.sortedBy`, `.filter`, or `.map` directly inline within a `LazyColumn`'s `items` block (or generally inside any frequently recomposed Composable) causes the operation to re-execute on every recomposition. In lists, this happens constantly during scrolling, leading to severe jank.
**Action:** Always wrap derived state computations (like sorting or filtering a list) in a `remember` block (e.g. `remember(list) { list.sortedBy { ... } }`) to memoize the result and avoid O(n log n) recalculations on scroll.
