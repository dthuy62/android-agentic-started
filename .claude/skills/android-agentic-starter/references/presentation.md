# Screens and UI state

- A stateful `XScreen(viewModel: XViewModel = hiltViewModel(), ...)` in the feature's `impl` collects state and calls a
  stateless `XContent(state, onAction...)`. `XContent` has a `@Preview` and no Hilt.
- `UiState` is an immutable data class, or a sealed interface when states exclude each other
  (`Loading` / `Content` / `Error`). Never parallel booleans such as `isLoading` + `hasError`.
- Lists in state are `ImmutableList` (`persistentListOf()`, `toImmutableList()`).
- Collect with `collectAsStateWithLifecycle()`.
- Events (ADR 8): a click that only navigates calls the screen's callback directly; UI behaviour that follows state
  (scroll, focus) is a `LaunchedEffect(key)` in the screen; a message the ViewModel raises (snackbar) is a nullable
  field in state plus a `messageShown()` call that clears it. No effect channel or `SharedFlow`.
- ViewModels keep a `DataSourceError` in state; the screen gets the text with `error.message()` from `core:ui`
  (`error/ErrorMessages.kt`). ViewModels never hold `Throwable` or SDK types.
- Screens take navigation callbacks (`onOpenSettings`, `onBack`). The feature's `XEntry.kt` wires them to the
  `Navigator`, and `app`'s `navigation/NavGraph.kt` calls the entry.
