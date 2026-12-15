# Super app: multi-module base (branch `feat/super-app-monorepo`)

Goal: the same app (chat + settings) split into Gradle modules the way nowinandroid does it, so each mini-app is a
`feature:<name>:api` + `feature:<name>:impl` pair and the compiler enforces boundaries. Reference: nowinandroid
`2982e63` (2026-10-20).

Each phase ends with the full verify command green and one commit.

## Module map

| Module                    | Kind            | Holds (moved from `app/`)                                            |
|---------------------------|-----------------|----------------------------------------------------------------------|
| `:app`                    | application     | `MainActivity`, `MainApplication`, `MainViewModel`, nav wiring, Hilt root |
| `:core:model`             | JVM             | `ChatMessage`, `ThemeMode`                                           |
| `:core:common`            | JVM             | `DispatcherProvider`, `ApplicationScope`, `error/` types             |
| `:core:domain`            | JVM             | repository and engine interfaces, use cases                          |
| `:core:database`          | Android + Room  | `AppDatabase`, DAO, entity, `DatabaseModule`                         |
| `:core:datastore`         | Android         | DataStore settings source                                            |
| `:core:network`           | Android         | `ChatNetworkDataSource`, fake, Retrofit, `NetworkModule`             |
| `:core:data`              | Android + Hilt  | repository impls, `ErrorHandler`, mappers, engine, bindings          |
| `:core:designsystem`      | Android Compose | `Theme`, `Spacing`, `ContentWidth`                                   |
| `:core:ui`                | Android Compose | `MviViewModel`, `ui/error` texts                                     |
| `:core:navigation`        | Android         | `Navigator`, back stack state                                        |
| `:core:testing`           | Android         | fakes, `MainDispatcherRule`, `HiltTestRunner`                        |
| `:feature:chat:api/impl`  | feature         | `ChatNavKey` / chat screen, ViewModel, entry                         |
| `:feature:settings:api/impl` | feature      | `SettingsNavKey` / settings screen, ViewModel, entry                 |

Allowed edges: `app → feature:*:impl → feature:*:api → core:navigation`; `impl → core:{ui,designsystem,domain,model}`;
`core:data → core:{domain,database,datastore,network,common}`; `core:domain → core:{model,common}`. A feature impl
never depends on another impl, and nothing but `:app` and `core:data` sees data modules.

## Phases

1. `build-logic/convention`: plugins `agentic.android.application`, `.android.library`, `.android.library.compose`,
   `.android.feature.api`, `.android.feature.impl`, `.hilt`, `.android.room`, `.jvm.library`; detekt and ktlint
   applied to every module. `:app` switches to them, nothing moves yet.
2. JVM core: `core:model`, `core:common`, `core:domain`.
3. Data: `core:database`, `core:datastore`, `core:network`, `core:data`.
4. UI core: `core:designsystem`, `core:ui`, `core:navigation`, `core:testing`.
5. Features: chat and settings as api/impl; `:app` builds the `entryProvider`.
6. Guards: Konsist over all modules (layer and feature rules), screenshot tests per feature, CI artifact paths.
7. Agent layer: ADR 11 replaces ADR 1, AGENTS.md, docs, skills, `new-feature` scaffold creates an api/impl pair.

Open: `mobile-app-config` renames only `:app`; module packages stay `com.example.agenticstarter.*` unless the plugin
learns to walk every module (decide later).
