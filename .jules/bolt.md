## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.
## 2024-08-10 - O(N) Lookups in Compose LazyColumn items
**Learning:** Performing O(N) operations like `.find {}` directly inside the `items()` loop of a Compose `LazyColumn` forces the calculation to run multiple times during rendering and scrolling (O(N) * M iterations). This can significantly degrade scrolling performance, especially with long lists or complex lists.
**Action:** When data lookup is needed inside a LazyColumn, pre-compute a lookup map outside the Lazy component using `remember { list.associateBy { it.id } }`. This allows O(1) lookups inside the UI loop.
