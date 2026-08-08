## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-18 - Replacing O(n) find in items with O(n) hash map lookup
**Learning:** Using `.find {}` inside Jetpack Compose `items` loop runs in O(N^2) complexity, leading to layout stutters when scrolling or lists get large.
**Action:** Use `associateBy {}` outside the loop within a `remember` block to build an O(1) map, mapping IDs to items.
