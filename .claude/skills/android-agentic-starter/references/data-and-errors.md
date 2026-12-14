# Data, errors and coroutines

- Errors (ADR 10): data sources, repositories and engines return `Either<DataSourceError, T>` (Left = failure), streams
  `Flow<Either<DataSourceError, T>>`. Wrap every call in `errors.runCatching { }` / `errors.runCatchingStream(flow)`
  (`ErrorHandler`, in `core:data`); it is the only code allowed to catch (Konsist). Combine in use cases with
  `either { x.bind() }`; use only `Either` and `either {}` from Arrow.
- A failure every feature treats alike goes in `CoreError` (`core:common`) with a text in `core:ui`
  (`error/ErrorMessages.kt`). A failure with a feature-specific meaning (an HTTP 404 for this request) gets the feature's
  own sealed `DataSourceError` family and an `ErrorMapper` that handles it and passes the rest to `CoreErrorMapper` (or
  `NetworkErrorMapper` for network-only calls). Only `CoreError.Unexpected` is reported, so do not map bugs to anything else.
- Never catch `CancellationException` without rethrowing it.
- Inject `DispatcherProvider`; never reference `Dispatchers.IO` directly.
- Add a use case only for real logic or reuse (`SendMessageUseCase`, in `core:domain`). No pass-through use cases.
- Interfaces go in `core:domain` (`repository/`, `engine/`), implementations in `core:data`, one `@Binds` in
  `core/data/.../di/RepositoryModule.kt`.
- Avoid primitive obsession for finite or risky concepts: enums, sealed types or `@JvmInline value class` instead
  of raw `String`, `Int` or `Boolean`. Parse wire values at the `core:data` boundary.
- Prefer AndroidX/Jetpack or a maintained library over a hand-written helper. Versions go only in
  `gradle/libs.versions.toml`.
- Room 3 (`androidx.room3`): change entities or DAOs in `core:database`, bump the database version and provide a
  migration; `core/database/schemas/` is generated. Steps: `docs/module-guides.md`.
- Repositories are offline-first (ADR 9): the UI reads Room only; network data sources live in `core:network` with
  their own `@Serializable` wire model, a Retrofit and a fake implementation. Never overwrite local rows with a server
  copy. Work that must outlive a screen runs in the `@ApplicationScope` scope (`core:common`), not `viewModelScope`.
- Read time from an injected `kotlin.time.Clock` (provided by `TimeModule`), never `System.currentTimeMillis()` (a
  Konsist test enforces it).
