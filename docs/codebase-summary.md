# Codebase summary

Paths below are relative to the app's package root (`namespace` in `app/build.gradle.kts`), so they survive a rename
done with `mobile-app-config`.

## Package map

| Package                               | Holds                                                 | Never holds                            |
|---------------------------------------|-------------------------------------------------------|----------------------------------------|
| `core/common`                         | `DispatcherProvider`, `@ApplicationScope`, `@UserScope`; `error/`: `DataSourceError`, `CoreError`, `ErrorMapper` | Android imports                        |
| `core/mvi`                            | `MviViewModel`, `UiState`, `UiIntent`                    | feature logic                          |
| `domain/model`                        | plain data classes and enums                          | annotations from Room or serialization |
| `domain/repository`, `domain/engine`  | interfaces (ports)                                    | implementations                        |
| `domain/usecase`                      | logic that is real or reused                          | pass-through wrappers                  |
| `domain/session`                      | `SessionManager`, `SessionState`, `UserDataStore`     | implementations                        |
| `data/session`                        | `SessionManagerImpl`, encrypted `SessionStore`, `AppDatabaseUserDataStore` | UI types                  |
| `data/local`, `data/preferences`      | Room, DataStore                                       | domain rules                           |
| `data/network`                        | network data sources and their wire models (Retrofit, fake) | domain rules                     |
| `data/repository/impl`, `data/engine` | port implementations, mappers                         | UI types                               |
| `di`                                  | Hilt modules                                          | business logic                         |
| `navigation`                          | `NavGraph.kt`, the only file that knows every feature | feature logic                          |
| `ui/<feature>`                        | Screen, ViewModel, Route, Contract                    | imports from `data/` or other features |
| `ui/theme`                            | `AppTheme`, `Spacing`                                 | feature code                           |

Root files: `MainApplication` (Hilt entry), `MainActivity` (applies the theme, hosts `AppNavigation`) and
`MainViewModel` (exposes the stored `ThemeMode` and the `SessionState`; `MainActivity` builds a new navigation per user).

## Features

| Feature       | Pattern              | Structure level                                       | Notes                                       |
|---------------|----------------------|-------------------------------------------------------|---------------------------------------------|
| `ui/chat`     | MVI (`MviViewModel`) | 1: use cases, Room entity split from the domain model | streaming reply, offline-first sync, scroll on new message |
| `ui/settings` | MVVM-lite            | 0: ViewModel talks to the repository directly         | theme mode in DataStore, sign out           |
| `ui/login`    | MVVM-lite            | 0: ViewModel talks to `SessionManager`                | shown while signed out; fake gateway        |

## Lifetimes

| Object                                                           | Scope                                 | Created by                                |
|------------------------------------------------------------------|---------------------------------------|-------------------------------------------|
| `ChatViewModel`, `SettingsViewModel`, `LoginViewModel`          | back stack entry; cleared when popped or when the user changes | `hiltViewModel()` in `NavGraph.kt`        |
| `MainViewModel`                                                  | activity                              | `by viewModels()`                         |
| `ChatRepositoryImpl`, `DataStoreSettingsRepository`              | app singleton                         | `@Binds @Singleton` in `RepositoryModule` |
| `AppDatabase`, `DispatcherProvider`, `@ApplicationScope` scope   | app singleton                         | `DatabaseModule`, `CoroutinesModule`      |
| `@UserScope` scope                                               | app singleton; children cancelled when the user changes | `CoroutinesModule`        |
| `SessionManagerImpl`, `SessionStore`, `Set<UserDataStore>`       | app singleton                         | `SessionModule`                           |
| `ChatNetworkDataSource`, `Retrofit`, `OkHttpClient`              | app singleton                         | `NetworkModule`                           |
| `SendMessageUseCase`, `ObserveMessagesUseCase`, `EchoChatEngine` | unscoped, new per injection           | `@Inject constructor`                     |

## Generated and local files

`build/`, `.gradle/` and `app/schemas/` are generated; hooks block hand edits. Commit `app/schemas/` (it records each
database version for migrations). `local.properties`, `.idea/` and signing files stay out of git; see `.gitignore`.
