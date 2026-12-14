# 11. Split into feature and core modules

Status: Accepted (2026-12-14)

Replaces [ADR 1](0001-use-a-single-app-module.md) on this branch, the super app base. The single-module starter on
`main` keeps ADR 1.

## Context

A super app holds several mini-apps, each owned by its own team. In one `:app` module every boundary depends on review
and Konsist, every change rebuilds everything, and nothing stops a team from reaching into another team's screens.
nowinandroid solves this with feature `api`/`impl` modules over shared `core` modules; ADR 5 already named Gradle
modules as the level to reach once ownership and build time justify it.

## Decision

- `build-logic/convention` holds the shared Gradle setup as convention plugins (`agentic.android.feature.impl` and
  others), so a module's build file only names its namespace and dependencies.
- `core:model`, `core:common` and `core:domain` are pure Kotlin modules: Android types cannot reach them.
  `core:database`, `core:datastore`, `core:network` and `core:data` hold the data layer; `core:designsystem`, `core:ui`
  and `core:navigation` the shared UI; `core:testing` the fakes and rules every module's tests use.
- A mini-app is `feature:<name>:api` (its `NavKey` and `navigateToX()`) plus `feature:<name>:impl` (screens,
  ViewModels, an `xEntry(navigator)` function, tests and screenshot baselines). An impl may depend on other features'
  `api` modules, never on their `impl`, and never on data modules. `:app` alone includes every impl and builds the
  navigation graph.
- The compiler enforces most of this through module dependencies; Konsist guards what one extra line in a build file
  would let through.
- `scripts/new-feature.sh` creates a feature's two modules and registers them.

Rejected: the full nowinandroid set (analytics, notifications, sync, benchmarks: add when needed); dynamic feature
modules (add a mini-app as one when it must be downloaded on demand).

## Consequences

Teams own modules, builds reuse unchanged modules, and a dependency mistake fails to compile. The cost is
`build-logic` to maintain, more build files, and a slower first sync. `mobile-app-config` renames only `:app`; the
other modules keep the `com.example.agenticstarter` package unless the plugin learns to rename every module.
