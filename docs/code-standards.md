# Code standards

## Conventions

- **Screens:** `XScreen` (stateful) + `XContent` (stateless, previewable, testable without Hilt).
- **State:** immutable data class; sealed interface when states are exclusive; `ImmutableList` for lists. Never
  parallel booleans such as `isLoading` + `hasError`.
- **Errors:** data sources return `Either<DataSourceError, T>` through `ErrorHandler` (`core:data`), the only code that
  catches; the ViewModel keeps the error in UI state; screens get the text from `core:ui`
  ([ADR 10](decisions/0010-typed-errors-with-datasourceerror-and-either.md)).
- **Coroutines:** inject `DispatcherProvider`, never reference `Dispatchers.IO` directly; never swallow
  `CancellationException`.
- **Use cases:** only for real logic or reuse (`SendMessageUseCase`, in `core:domain`). No pass-through wrappers.
- **DI:** Hilt; interfaces in `core:domain`, implementations in `core:data`, all repository and engine `@Binds` in
  `core/data/.../di/RepositoryModule.kt`.
- **Navigation:** Navigation 3; each feature exposes `XRoute : NavKey` and `navigateToX()` in its `api` module; the
  `impl` has `XScreen` and an `XEntry.kt` that registers it; `app`'s `NavGraph.kt` owns the graph.
- **Strings and spacing:** text from the module's `res/values/strings.xml`, spacing from `Spacing` in `core:designsystem`,
  colors and type from `MaterialTheme`.
- **Dependencies:** versions only in `gradle/libs.versions.toml`. A module's build file lists only the edges allowed in
  [system architecture](system-architecture.md#modules).
- **File size:** split a ViewModel or screen that passes ~400 lines. Large ViewModels are the usual way a clean
  structure rots.

## How much structure per feature

Modules are the starting point for every feature: `feature:<name>:api` for what other code may use, `feature:<name>:impl`
for the rest, and shared code in `core:*` ([ADR 11](decisions/0011-split-into-feature-and-core-modules.md)). Inside an
`impl`, the number of layers is the developer's call ([ADR 5](decisions/0005-scale-structure-with-feature-complexity.md)).
Start at the lowest level that fits and move up when a concrete pain appears:

| Level | Shape inside a `feature/<name>/impl`                                                                    | Example                |
|-------|---------------------------------------------------------------------------------------------------------|------------------------|
| 0     | screen, ViewModel, repository interface from `core:domain`; one model from `core:model`; no use case, no mapper | `feature/settings/impl` |
| 1     | add a use case for real or shared logic; split entity/DTO from the domain model when shapes differ      | `feature/chat/impl`    |
| 2     | value objects and invariants in `core:domain` when business rules need guarding                         | none yet               |

Logic or a repository used by several features goes in `core:domain` (or `core:data` for its implementation), never
inside one feature.

## Testing

- ViewModels and use cases: plain JVM tests with fakes of domain interfaces and `MainDispatcherRule`; no mocking
  library. Fakes (`FakeChatRepository`, `FakeChatEngine`, `FakeSettingsRepository`), `MainDispatcherRule` and
  `TestDispatchers` live in `core:testing`; add a new fake there.
- Assert on `state.value`, not on internal calls. One behaviour per test, named after the behaviour. Cover the failure
  path with a fake that returns a `Left`.
- Add Compose tests against `XContent` only when a screen has non-trivial rendering. They run on the JVM with
  Robolectric in the feature's `src/test` (example: `feature/chat/impl/.../ChatContentTest.kt`), so no device is needed.
- Screenshot tests (Roborazzi) render `XContent` in `XScreenshotTest.kt` (for example `ChatScreenshotTest.kt`, which
  covers light, dark and tablet sizes). Baselines live in each impl's `src/test/screenshots/`. After an intended UI
  change run `./gradlew recordRoborazziDebug` and commit the new PNGs. `verifyRoborazziDebug` fails on any other diff.
- Unit tests run per module. `testDebugUnitTest` covers every module; in the pure Kotlin modules (`core:model`,
  `core:common`, `core:domain`) it runs their `test` task.
- `app/src/androidTest` holds the few end-to-end tests that need a real device (`NavigationTest`, Hilt via
  `HiltTestRunner`). Run them with `./gradlew connectedDebugAndroidTest`; CI only compiles them.

## Automated checks

- **Gradle** enforces the module edges: a module sees only what its build file declares, and the pure JVM modules have
  no Android types.
- **Konsist** (`app/src/test/.../architecture/ArchitectureTest.kt`) fails the unit tests when a feature imports a data
  package (`core.data`, `core.database`, `core.datastore`, `core.network`), when a feature imports another feature's
  `impl`, when a feature build file depends on another feature's `impl`, when code calls `System.currentTimeMillis()`, or
  when anything but `ErrorHandler` catches exceptions. Features are discovered from the package layout, so new features
  are covered without editing the test.
- **detekt** (`config/detekt/detekt.yml`, defaults plus a few relaxations) flags code smells. **ktlint** checks
  formatting with `.editorconfig` (`./gradlew ktlintFormat` fixes it).
- **`DocsTest`** (`app/src/test/.../docs/DocsTest.kt`, part of the unit tests) fails when docs link to a missing file or
  anchor, name a repo path under `app/`, `docs/`, `scripts/`, `config/`, `tools/`, `gradle/`, `.github/` or `.claude/`
  that no longer exists, miss a top-level app package in the package map, or repeat a verify command that differs from
  `AGENTS.md`.
- **Where they run:** agent hooks while an agent edits, an optional pre-commit hook (`scripts/git-hooks/pre-commit`,
  enable with `scripts/install-git-hooks.sh`) running ktlint and detekt, and CI (`.github/workflows/ci.yml`) running
  the full verify command from `AGENTS.md`. CI is the authoritative gate; the others give earlier feedback and can be
  skipped.
- A check that blocks a legitimate case is a conversation, not a wall: change the rule in a reviewed commit and record
  why in an ADR.

## Definition of done

The verify command in `AGENTS.md` passes, new ViewModel or use case logic has a unit test with fakes, and anything that
changed structure, commands or conventions is reflected in `docs/` or a new ADR.
