## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.
## 2024-11-20 - O(1) Lookups in Compose Lazy Lists
**Learning:** Using O(N) operations like `.find {}` directly inside the `items` lambda of a `LazyColumn`/`LazyRow` creates an O(N*M) bottleneck (where N is the list size and M is the number of visible items), as the lambda executes on every re-render for every visible item.
**Action:** Pre-compute lookup maps (e.g., using `.associateBy {}` inside a `remember` block) outside the `LazyColumn`/`LazyRow` to enable O(1) access inside the `items` lambda.
