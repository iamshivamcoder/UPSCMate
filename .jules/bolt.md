## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Replacing O(N) list .find{} with pre-computed O(1) Map Lookups
**Learning:** Performing `O(N)` list `.find {}` operations directly within the Jetpack Compose UI layout (e.g. `items` lambda or loops building out Lazy/List layouts) forces linear-time lookups on every item rendering, resulting in unnecessary layout delay/stutters.
**Action:** Replace `O(N)` linear search inside loop blocks with a pre-computed lookup map (using `.associateBy`) initialized inside a `remember` block outside the loop. Additionally, added a stable unique `key` parameter to `LazyColumn`/`LazyRow`/`LazyGrid` items lambda for optimal rendering.
