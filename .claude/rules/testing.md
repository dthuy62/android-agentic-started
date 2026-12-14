---
paths:
  - "app/src/test/**"
  - "app/src/androidTest/**"
---

# Tests

- Test ViewModels and use cases on the JVM with fakes of domain interfaces; add a fake to the shared `testing/Fakes.kt`
  instead of using a mocking library.
- Use `MainDispatcherRule` for code that touches `Dispatchers.Main`.
- Assert on `state.value`, not on internal calls.
- One behaviour per test; name tests after the behaviour (`sending blank message does nothing`).
- Cover the failure path: a fake that returns a `Left(DataSourceError)` and the UI state it produces.
- Add Compose tests against `XContent` only when a screen has non-trivial rendering logic; they run on the JVM with
  Robolectric in `app/src/test` (see `ui/chat/ChatContentTest.kt`).
- A new screen gets light and dark entries in `screenshots/ScreenshotTest.kt`. After an intended UI change run
  `./gradlew recordRoborazziDebug`, look at the PNGs and commit them; never re-record to silence an unexpected diff.
- Instrumented tests (`app/src/androidTest`, `@HiltAndroidTest`) only for flows that need a device.
