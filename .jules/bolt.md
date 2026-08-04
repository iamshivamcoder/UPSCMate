## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## $(date +%Y-%m-%d) - O(N) LazyColumn Optimization
**Learning:** Performing O(N) list searches (`.find { ... }`) inside the `items` lambda of a Jetpack Compose `LazyColumn` creates significant rendering overhead as the function is executed on every item composition/scroll. Additionally, lacking stable `key`s leads to unnecessary recompositions.
**Action:** Extract O(N) lookup operations into O(1) HashMaps (using `associateBy`) wrapped in `remember` outside the `LazyColumn`. Always provide stable, unique `key`s using `.component1()` or explicit properties (never `.hashCode()`) when rendering lists to allow Compose to track them efficiently.
