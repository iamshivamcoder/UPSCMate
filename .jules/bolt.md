## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2026-07-04 - O(1) map lookup & keys for LazyColumn performance
**Learning:** Performing an O(N) operation like list `.find {}` directly inside the `items` lambda of a `LazyColumn` or `LazyRow` drastically reduces rendering performance. Additionally, not providing a stable unique `key` to `items` causes unnecessary recompositions and degrades scroll performance when the list changes.
**Action:** Avoid expensive operations inside list render loops. Pre-compute lookup maps (e.g., using `.associate {}` wrapped in `remember`) outside the Lazy component for O(1) access. Always provide a unique `key` identifier for items where possible.
