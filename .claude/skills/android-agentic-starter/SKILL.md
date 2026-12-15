---
name: android-agentic-starter
description: Use when writing or changing Kotlin app code in app/, core/ or feature/ (ViewModels, use cases, repositories, DI, navigation) or its unit tests. Not for docs, Gradle scripts or agent configuration.
---

# App code in this starter

Modules: `feature/<name>/impl` (Compose + ViewModel) → `core:domain` (models, ports, use cases) ← `core:data`
(repositories, engines, error handling). Features see `core:*` and their own `api`, never `core:data`, `core:database`,
`core:datastore`, `core:network` or another feature's `impl`. Hilt bindings live in `core/data/.../di/RepositoryModule.kt`.
Module edges: `docs/system-architecture.md#modules`.

## Pick one presentation pattern per screen

- **MVVM-lite (default):** `@HiltViewModel`, one `StateFlow<UiState>`, user actions are plain functions.
  Example: `feature/settings/impl`.
- **MVI:** only for interdependent state or streaming and async work.
  Extend `MviViewModel<State, Intent>` (`core:ui`). Example: `feature/chat/impl`.
- Move a screen to MVI when you would add a third boolean flag, a second event field in state, or you hit ordering
  bugs between async calls. Never mix both in one screen.

## How much structure (the developer decides)

Module layout is the base for every feature: `api` + `impl`, shared code in `core:*`. Inside an `impl` the dependency
direction is fixed, but the layers are not. Propose the lowest level that fits and say why:

- **0:** screen + ViewModel + repository interface, shared model, no use case or mapper (`feature/settings/impl`).
- **1:** add a use case for real or shared logic; split entity/DTO from the domain model when shapes differ (`feature/chat/impl`).
- **2:** value objects and invariants in `core:domain` when business rules need guarding.

Logic or a repository used by several features goes in `core:domain` (implementation in `core:data`), never inside one
feature. Move up a level when a concrete pain appears. Details and reasons:
`docs/decisions/0005-scale-structure-with-feature-complexity.md` and `docs/decisions/0011-split-into-feature-and-core-modules.md`.

## Read when relevant

- Screens and UI state: `references/presentation.md`
- Repositories, use cases, errors, coroutines: `references/data-and-errors.md`
- Before reporting done: `references/review-checklist.md`

## Done means

`./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck` passes, and new ViewModel or use case logic
has a unit test that uses fakes.
