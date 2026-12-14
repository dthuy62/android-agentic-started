---
paths:
  - "core/*/src/test/**"
  - "feature/*/impl/src/test/**"
  - "app/src/test/**"
  - "app/src/androidTest/**"
---

# Tests

- Test ViewModels and use cases on the JVM with fakes of domain interfaces; add a fake to the shared
  `core/testing/.../Fakes.kt` instead of using a mocking library.
- Use `MainDispatcherRule` for code that touches `Dispatchers.Main`.
- Assert on `state.value`, not on internal calls.
- One behaviour per test; name tests after the behaviour (`sending blank message does nothing`).
- Cover the failure path: a fake that returns a `Left(DataSourceError)` and the UI state it produces.
- Add Compose tests against `XContent` only when a screen has non-trivial rendering logic; they run on the JVM with
  Robolectric in the feature's `src/test` (see `feature/chat/impl/.../ChatContentTest.kt`).
- A new feature `impl` gets an `XScreenshotTest.kt` with light, dark and tablet entries (see `ChatScreenshotTest.kt`).
  After an intended UI change run `./gradlew recordRoborazziDebug`, look at the PNGs and commit them; never re-record to
  silence an unexpected diff.
- Instrumented tests (`app/src/androidTest`, `@HiltAndroidTest`) only for flows that need a device.
