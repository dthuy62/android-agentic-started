# Codebase summary

Each module's packages sit under the root package (`namespace` in `app/build.gradle.kts`): `core/data` is
`<root>.core.data`, `feature/chat/impl` is `<root>.feature.chat.impl`. Paths below are relative to a module's
`src/main/kotlin/<root>/`, so they survive a rename done with `mobile-app-config`.

## Modules

| Module (package)                          | Holds                                                                                   | Never holds                       |
|-------------------------------------------|-----------------------------------------------------------------------------------------|-----------------------------------|
| `:app` (root package)                     | `MainApplication` (Hilt entry), `MainActivity` (applies the theme, hosts `AppNavigation`), `MainViewModel` (stored `ThemeMode`), `navigation/` | feature logic |
| `:core:model` (`core.model`)              | `ChatMessage`, `ChatRole`, `ThemeMode`                                                   | Android imports                   |
| `:core:common` (`core.common`)            | `DispatcherProvider`, `@ApplicationScope`; `error/`: `DataSourceError`, `CoreError`, `ErrorMapper` | Android imports            |
| `:core:domain` (`core.domain`)            | `engine/` (`ChatEngine`), `repository/` (`ChatRepository`, `SettingsRepository`), `usecase/` (`SendMessageUseCase`, `ObserveMessagesUseCase`) | implementations, Android imports |
| `:core:data` (`core.data`)                | `error/` (`ErrorHandler`, `ErrorReporter`, `CoreErrorMapper`, `PaymentErrorMapper`), `engine/` (`EchoChatEngine`), `repository/` (`ChatRepositoryImpl`, `DataStoreSettingsRepository`, `PaymentRepositoryImpl`), `di/` (`RepositoryModule`, `CoroutinesModule`, `TimeModule`) | UI types |
| `:core:database` (`core.database`)        | `AppDatabase`, `dao/`, `entity/`, `di/DatabaseModule`; `schemas/` (generated)            | domain rules                      |
| `:core:datastore` (`core.datastore`)      | `DataStoreModule` (provides `DataStore<Preferences>`)                                    | domain rules                      |
| `:core:network` (`core.network`)          | `ChatNetworkDataSource`, `RetrofitChatNetwork`, `FakeChatNetworkDataSource`, `payment/` (`PaymentGateway`, `FakePaymentGateway`), `di/NetworkModule` | domain rules                |
| `:core:designsystem` (`core.designsystem`) | `theme/`: `AppTheme`, `Spacing`, `ContentWidth`                                         | feature code                      |
| `:core:ui` (`core.ui`)                    | `mvi/MviViewModel`, `error/` (`message()` and the error strings)                        | feature logic                     |
| `:core:navigation` (`core.navigation`)    | `Navigator` (`navigate(key)`, `goBack()`) over the Nav3 back stack; `NavigationResults` hands a result back to the opener | screens                           |
| `:core:testing` (`core.testing`)          | `Fakes.kt` (fake repositories and engine), `MainDispatcherRule`, `TestDispatchers`, `robolectric.properties` | production code |

`build-logic/convention/` holds the convention plugins every module applies (`agentic.android.feature.impl` adds
Hilt, the core UI modules, Robolectric and Roborazzi). `core:model`, `core:common`, `core:domain` and `core:testing` are
JVM modules.

## Features

| Module (package)                | Holds                                                                                              |
|---------------------------------|----------------------------------------------------------------------------------------------------|
| `:feature:home:api`             | `HomeRoute`, the start destination                                                                 |
| `:feature:home:impl`            | `HomeScreen` (grid of `MiniApp` tiles), `HomeViewModel`, `HomeModule` (declares the tile set), tests, `HomeScreenshotTest` |
| `:feature:shop:api`             | `ShopRoute`                                                                                        |
| `:feature:shop:impl`            | `ShopScreen`, `ShopViewModel` (opens payment, listens for `PaymentResult`), `ShopMiniAppModule`, tests, screenshots |
| `:feature:payment:api`          | `PaymentRoute(orderId)`, `navigateToPayment(orderId)`, `PaymentResult` (`Paid`, `Cancelled`)       |
| `:feature:payment:impl`         | `PaymentScreen`, `PaymentViewModel` (assisted `orderId`), `PaymentEntry.kt`; no Home tile, tests, screenshots |
| `:feature:chat:api`             | `ChatRoute` (a `NavKey`)                                                                           |
| `:feature:chat:impl`            | `ChatScreen`, `ChatViewModel`, `ChatContract.kt`, `ChatEntry.kt` (`chatEntry(navigator)`), `ChatMiniAppModule` (Home tile), tests, `ChatScreenshotTest` and its baselines |
| `:feature:settings:api`         | `SettingsRoute` (a `NavKey`), `Navigator.navigateToSettings()`                                     |
| `:feature:settings:impl`        | `SettingsScreen`, `SettingsViewModel`, `SettingsEntry.kt` (`settingsEntry(navigator)`), tests, `SettingsScreenshotTest` and its baseline |

| Feature  | Pattern              | Structure level                                              | Notes                                                       |
|----------|----------------------|--------------------------------------------------------------|-------------------------------------------------------------|
| home     | MVVM-lite            | 0: no repository; tiles come from Hilt (`Set<MiniApp>`)      | knows no other feature; opens a tile's route                |
| shop     | MVVM-lite            | 0: no repository; the order id is made on the client (a shortcut) | sample caller of payment; takes the result back      |
| payment  | MVVM-lite            | 1: `PaymentRepository`, own error family `PaymentError`      | fake gateway: card succeeds, e-wallet is refused            |
| chat     | MVI (`MviViewModel`) | 1: use cases, Room entity split from the domain model        | streaming reply, offline-first sync, opens settings through `feature:settings:api` |
| settings | MVVM-lite            | 0: ViewModel talks to the repository directly                | theme mode in DataStore                                     |

## App package map

The root package of `:app` holds only the entry points above and one sub-package:

| Package       | Holds                                                                                           | Never holds                                      |
|---------------|-------------------------------------------------------------------------------------------------|--------------------------------------------------|
| `navigation`  | `NavGraph.kt` (`AppNavigation()`): builds the entries from each feature's `xEntry` function; the only file that knows every feature `impl` | feature logic; screens |

App unit tests live in `app/src/test`: `.../architecture/ArchitectureTest.kt` (Konsist) and `.../docs/DocsTest.kt`.
Instrumented tests live in `app/src/androidTest` (`NavigationTest`, `HiltTestRunner`).

## Lifetimes

| Object                                                           | Scope                                 | Created by                                                 |
|------------------------------------------------------------------|---------------------------------------|------------------------------------------------------------|
| `ChatViewModel`, `SettingsViewModel`                             | back stack entry; cleared when popped | `hiltViewModel()` default argument of the screen, called from `ChatEntry.kt` / `SettingsEntry.kt` |
| `MainViewModel`                                                  | activity                              | `by viewModels()` in `MainActivity`                        |
| `ChatRepositoryImpl`, `DataStoreSettingsRepository`              | app singleton                         | `@Binds @Singleton` in `core:data` `RepositoryModule`      |
| `AppDatabase`, `DataStore<Preferences>`                          | app singleton                         | `DatabaseModule` (`core:database`), `DataStoreModule` (`core:datastore`) |
| `ChatNetworkDataSource`, `Retrofit`, `OkHttpClient`              | app singleton                         | `NetworkModule` (`core:network`)                           |
| `DispatcherProvider`, `@ApplicationScope` scope                  | app singleton                         | `CoroutinesModule` (`core:data`)                           |
| `SendMessageUseCase`, `ObserveMessagesUseCase`, `EchoChatEngine` | unscoped, new per injection           | `@Inject constructor`                                      |
| `Clock`                                                          | unscoped (`Clock.System`)             | `TimeModule` (`core:data`)                                 |

## Generated and local files

`build/`, `.gradle/` and `core/database/schemas/` are generated; hooks block hand edits. Commit `core/database/schemas/`
(it records each database version for migrations). `local.properties`, `.idea/` and signing files stay out of git; see
`.gitignore`.
