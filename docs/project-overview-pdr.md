# Product requirements

## Product

Android Agentic Starter is a starter project for Android apps that humans and AI coding agents extend together. It
ships a small, explicit multi-module architecture with a working example of each presentation pattern, and enforces its
rules with the Gradle module graph, tests and linters instead of prose alone.

## Goals

- Keep module boundaries enforced: features do not depend on data modules or on each other's `impl`, and `core:domain`
  stays free of Android.
- Let each feature choose how much structure it needs inside its `impl`, from a few files to the full stack, without
  breaking the dependency direction ([ADR 5](decisions/0005-scale-structure-with-feature-complexity.md)).
- Keep modules small enough for precise agent edits, and give agents short, reliable instructions (`AGENTS.md`, skills,
  rules, hooks).
- Make the AI seam obvious: replacing the chat engine touches `core:data` and one `@Binds`.
- Fail fast: the same checks run in agent hooks, an optional pre-commit hook and CI.

## Requirements

1. Gradle modules: `:app`; shared code in `:core:*`; one `api` and one `impl` module per feature
   ([ADR 11](decisions/0011-split-into-feature-and-core-modules.md)).
2. MVVM-lite by default and MVI where a screen needs it; one pattern per screen
   ([ADR 2](decisions/0002-default-to-mvvm-lite-and-use-mvi-when-needed.md)).
3. Expected failures are `Either<DataSourceError, T>` values caught only in `ErrorHandler`, and cancellation is never
   swallowed ([ADR 10](decisions/0010-typed-errors-with-datasourceerror-and-either.md)).
4. App identity changes only through the `mobile-app-config` plugin
   ([ADR 4](decisions/0004-change-identity-via-mobile-app-config.md)).
5. Dependency versions live only in `gradle/libs.versions.toml`.
6. The example app (chat with a placeholder engine, settings) runs end to end with no backend: chat falls back to an
   in-memory fake when no backend URL is set.
7. Konsist, detekt and ktlint run in the verify command and in CI.
8. A merge into `develop` builds a signed release APK and sends it to Firebase App Distribution, and does nothing
   (CI stays green) when Firebase is not configured ([ADR 7](decisions/0007-distribute-test-builds-with-fastlane-and-firebase.md)).

## Non-goals

These are left out on purpose and added when a project needs them: Firebase SDK and Crashlytics, product flavors
(available through `mobile-app-config`), a real backend or AI engine (the starter ships a fake backend and a placeholder
engine), a store (Play) release pipeline, AAB uploads, and a shared base ViewModel hierarchy beyond `MviViewModel`.

## Acceptance

```bash
./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck
python3 -m unittest discover -s tools/agents -t tools/agents
```

The first command is the verify command from `AGENTS.md`; it includes the docs checks, but not the `test` tasks of the
pure JVM modules (`core:domain`, `core:model`, `core:common`). The second is only needed when working on the agent
hooks and instructions in `tools/agents/`, and needs Python 3.
