## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.
## 2024-05-19 - Pre-computing Lookup Maps for Lazy Components
**Learning:** O(N) operations like `.find {}` directly inside `items` lambdas cause UI rendering performance bottlenecks in Jetpack Compose, as they are re-evaluated for every item during composition and scrolling.
**Action:** Pre-compute lookup maps (e.g., using `.associateBy {}`) inside a `remember` block outside the Lazy component for O(1) access inside the `items` lambda.
