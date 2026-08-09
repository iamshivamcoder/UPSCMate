## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-06-25 - Prevent object allocation inside LazyColumn/Composable
**Learning:** Instantiating expensive objects like `SimpleDateFormat` (or allocating arrays/objects) directly inside a `LazyColumn` iterations or a `Composable` function creates heavy Garbage Collection (GC) pressure. It causes performance stutter when lists are scrolled due to constant re-allocation upon recomposition.
**Action:** Always hoist expensive object allocations outside `LazyColumn` structures and cache them using `remember` or top-level properties so they are only initialized once.
