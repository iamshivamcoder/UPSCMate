## 2024-05-18 - Replacing collectAsState with collectAsStateWithLifecycle
**Learning:** Using `collectAsState` in Jetpack Compose UI can cause memory leaks or unnecessary background updates when the UI is not visible (e.g. Activity is stopped or app goes to background). Using `collectAsStateWithLifecycle` is the recommended way to collect Flow in Compose to make sure resources are freed when UI goes to background.
**Action:** Replaced `collectAsState` with `collectAsStateWithLifecycle` across the entire app. Handled imports correctly and used `initialValue` instead of `initial` when passing the initial state.

## 2024-05-18 - Adding stable keys to Compose Lazy lists
**Learning:** Omitting the `key` parameter in Compose `items()` calls within `LazyColumn`, `LazyRow`, or `LazyGrid` forces Compose to use positional indices. This causes unnecessary recompositions when lists change or scroll, degrading performance. Providing stable, unique keys (e.g., entity IDs) allows Compose to smartly track item movements and avoid unnecessary recompositions. However, providing duplicate keys will cause an `IllegalStateException` crash at runtime.
**Action:** Added unique `key` parameters to all `items()` iterations across the app where distinct identifiers were available, such as `TopicComponents.kt`, `PYQScreen.kt`, `MindMapComponents.kt`, and `FlashcardComponentsExt.kt`.
