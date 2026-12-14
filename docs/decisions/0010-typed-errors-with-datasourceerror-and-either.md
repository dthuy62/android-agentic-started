# 10. Typed errors with DataSourceError and Arrow Either

Status: Accepted (2026-12-14). Replaces [ADR 3](0003-return-outcome-for-expected-failures.md).

## Context

ADR 3 returned `Outcome<T>` with one flat `AppError`. In practice it left gaps: every data source caught exceptions in
its own way, some flows (Room, DataStore) were not caught at all and could crash the app, bugs were turned into a
generic message and reported nowhere, HTTP errors were not mapped, and every feature's errors would have piled up in
one type. The Flutter starter of this team solved the same problems with `DataSourceError`, mapper chains and
`Either`; this ADR brings that design to Kotlin.

## Decision

- **Types.** `DataSourceError` (`core/common/error`) is an interface with a stable `code` for logs and support and the
  original `cause` for logs only. `CoreError` is the sealed family every feature shares (`NetworkUnavailable`,
  `RateLimited`, `StorageFull`, `Unexpected`). A feature that has failures of its own adds its own sealed family that
  implements `DataSourceError`.
- **Result type.** Data sources, repositories and engines return Arrow's `Either<DataSourceError, T>` (Left is the
  failure), and streams return `Flow<Either<DataSourceError, T>>` that ends after its first `Left`. Use cases combine
  them with `either { ... .bind() }`. Only `arrow-core`'s `Either` and `either {}` are used.
- **One place catches.** `data/error/ErrorHandler` (`runCatching`, `runCatchingStream`) is the only code that catches
  exceptions; a Konsist test enforces it. It rethrows cancellation and fatal errors (Arrow `nonFatalOrThrow`), maps the
  rest with an `ErrorMapper`, and reports only `CoreError.Unexpected` through `ErrorReporter`.
- **Mapper chain.** `CoreErrorMapper` maps what means the same everywhere: a `DataSourceException` carrying a meaning
  attached earlier (for example by an OkHttp interceptor), HTTP 429, a full disk, DNS/connection/timeout failures.
  HTTP codes such as 401 or 404 are left to the feature's mapper, which handles its cases and passes the rest on.
  `NetworkErrorMapper` is for calls that only touch the network, where any `IOException` is a connection problem.
- **Text.** `ui/error/ErrorMessages.kt` is the only place with the text for `CoreError`, through an exhaustive `when`:
  a new `CoreError` without a string does not compile. `Unexpected` shows its `code`. ViewModels keep the error in
  state; screens turn it into text (ADR 8).

Rejected: keeping `Outcome` (a hand-written copy of what Arrow gives, with a fixed error type); Kotlin `Result` (raw
`Throwable`); catching `Throwable` (OutOfMemoryError and cancellation must not become values); a `Cancelled` error
like the Flutter starter has (in Kotlin, cancellation must propagate).

## Consequences

Failures are visible in signatures, layers above `data/` never catch, and bugs reach the reporter instead of hiding
behind a generic message. The cost is the `arrow-core` dependency in `domain/` (pure Kotlin) and the Left-is-failure
convention. Bind a Crashlytics `ErrorReporter` when the project adds Firebase.
