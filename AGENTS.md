# AGENTS.md

Android super app starter: Gradle modules like nowinandroid, Jetpack Compose, Hilt, Room, DataStore, Navigation 3.
`:app` assembles `feature/<name>/{api,impl}` mini-apps over `core/*`; shared Gradle setup is in `build-logic/`.
Dependencies point `feature:*:impl` → `core:domain` ← `core:data`; the module map is in `docs/codebase-summary.md`.

## Verify (run before saying a task is done)

```bash
./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck
```

`ktlintFormat` fixes formatting. Module dependencies enforce most rules below; Konsist tests in
`app/src/test/.../architecture/` guard the rest.

## Never

- Depend on `core:data`, `core:database`, `core:datastore` or `core:network` from a feature, or add Android types to
  `core:model`, `core:common` or `core:domain` (pure Kotlin modules).
- Depend on another feature's `impl`; open it through its `api` module (`navigator.navigateToX()`). Only `:app`
  includes every impl, in `navigation/NavGraph.kt`.
- Write module build logic by hand when a convention plugin in `build-logic/` covers it.
- Edit generated files (`build/`, `.gradle/`, `core/database/schemas/`); a hook blocks it.
- Change the applicationId or app name by hand; use the `mobile-app-config` plugin (it renames `:app` only).
- Put dependency versions anywhere but `gradle/libs.versions.toml`.
- Mix MVVM-lite and MVI in one screen, or add MVC or MVP.

These fix the direction of dependencies only. How many layers a feature needs is the developer's call; propose the
lowest level that fits (skill `android-agentic-starter`).

## When you need more

| Task                                             | Read first                        |
|--------------------------------------------------|-----------------------------------|
| Write ViewModel, use case, repository or DI code | skill `android-agentic-starter`   |
| Add a screen or a mini-app (feature module)      | skill `new-feature`               |
| Change Compose UI                                | `.claude/rules/compose-ui.md`     |
| Write or fix tests                               | `.claude/rules/testing.md`        |
| Understand the system, onboard, find a recipe    | `docs/README.md`                  |
| Change CI, signing, versioning or distribution   | `docs/ci-cd.md`                   |
| Make or question an architecture decision        | `docs/decisions/` and skill `adr` |
| First-time setup, rename, flavors, Firebase      | skill `setup-starter`             |

Skills live in `.claude/skills/` (also reachable as `.agents/skills/` and `.opencode/skills/`).
