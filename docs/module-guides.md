# Module guides

How-to guides for the recurring jobs. Rules and reasons are in [code standards](code-standards.md) and the ADRs.

## Chat (MVI reference)

`feature/chat/impl` shows the full path: `ChatScreen` -> `ChatViewModel` (`MviViewModel<ChatState, ChatIntent>`) ->
`ObserveMessagesUseCase` / `SendMessageUseCase` (`core:domain`) -> `ChatRepository` and `ChatEngine` -> Room and
`EchoChatEngine` (`core:data`). The contract (`ChatContract.kt`) holds the state and intents; scrolling stays in the
screen, and opening settings is a callback that `ChatEntry.kt` wires to `navigateToSettings()` from
`feature:settings:api` ([ADR 8](decisions/0008-model-ui-events-as-state.md)). The sequence is in
[system architecture](system-architecture.md#sending-a-chat-message).

Use it as the model when a screen has streaming or async work, or interdependent state.

## Settings (MVVM-lite, level 0)

`feature/settings/impl` shows the smallest shape: one `UiState` as a `StateFlow`, plain functions for actions, and the
ViewModel injecting `SettingsRepository` directly because a use case would be a pass-through. Use it as the model for
forms and simple screens.

## Add a screen

```bash
scripts/new-feature.sh profile          # MVVM-lite
scripts/new-feature.sh profile --mvi    # MviViewModel + Contract file
```

A screen is a new feature. The script creates two modules, `:feature:profile:api` (the route, a `NavKey`) and
`:feature:profile:impl` (Screen, ViewModel, `profileEntry(navigator)`, tests), registers both in `settings.gradle.kts`
and `:app`, and calls `profileEntry(navigator)` in `navigation/NavGraph.kt`. Then:

1. Pass any navigation to the screen as a callback. The `api` module already has `navigateToProfile()`; another feature
   that opens profile depends on `feature:profile:api` and calls it.
2. Put text in the impl's `res/values/strings.xml`, and run the verify command.

Details for agents: skill `new-feature`.

## Share logic between features

Logic or a repository used by two features goes in `core:domain` (ports and use cases); its implementation goes in
`core:data`. Shared UI goes in `core:ui` or `core:designsystem`. Features never depend on each other's `impl`. If one
must open the other, it calls the `navigateToX()` function from the other's `api` module.

## Take payments

`feature/payment` is a shared flow other mini-apps open with `navigateToPayment(orderId)`; `feature/shop` is the
sample caller. Only the order id travels: the amount comes from the server, and card details stay in the provider's
SDK.

1. Implement `PaymentGateway` (`core/network/.../payment/`) with your backend and the provider's SDK, and provide it
   in `NetworkModule` instead of `FakePaymentGateway`. Keep provider keys out of git (per-flavor `BuildConfig` from
   `~/.gradle/gradle.properties` or CI secrets).
2. Map the provider's decline codes in `PaymentErrorMapper` (`core:data`) to `PaymentError`; payment's screen gives
   each one a text.
3. In the caller, after `PaymentResult.Paid`, fetch the order's status from your server before you deliver anything.
4. Digital goods sold inside the app (premium, coins) must use Google Play Billing instead: add a `:feature:billing` pair
   (paywall) and keep entitlements (`isPremium`) in `core:domain`/`core:data`, since many features read them.

## Swap the AI engine

1. Implement the `ChatEngine` port (`core:domain`) in `core/data`'s `engine` package, for example `GeminiChatEngine`. It
   wraps its token `Flow` with `ErrorHandler.runCatchingStream` (a feature mapper for SDK-specific errors if needed),
   like `EchoChatEngine`.
2. Change the one `@Binds` for `ChatEngine` in `core/data/.../di/RepositoryModule.kt`.
3. Keep prompt templates, safety settings and model names in `core:data`.
4. Add a test for the new engine in `core/data/src/test`. The `SendMessageUseCase` tests use `FakeChatEngine` from
   `core:testing`, so they do not change.

## Connect a backend

Chat syncs offline-first ([ADR 9](decisions/0009-offline-first-with-room-as-source-of-truth.md)). With no backend URL the
app uses `FakeChatNetworkDataSource` in `core:network`, an in-memory copy.

1. Point the build at your server: `./gradlew assembleDebug -PbackendUrl=https://api.example.com/` (or set
   `backendUrl` in `~/.gradle/gradle.properties`). The URL must end with `/`. `core:network`'s `di/NetworkModule` then
   provides `RetrofitChatNetwork` instead of the fake. The value becomes `BuildConfig.BACKEND_URL`.
2. Change the endpoints in the private `ChatApi` interface (`core/network/.../RetrofitChatNetwork.kt`) and the fields of
   `NetworkChatMessage` to match the server. Mapping to and from the Room entity stays in `ChatRepositoryImpl`
   (`core:data`).
3. Add headers such as auth tokens with an OkHttp interceptor in `NetworkModule`; never put tokens in `BuildConfig`.
4. For a new resource, add a `XNetworkDataSource` interface in `core:network` with a Retrofit and a fake implementation,
   and keep the repository reading from Room.

## Change the database

The app uses Room 3 (`androidx.room3`, [ADR 6](decisions/0006-use-room-3.md)). Everything database-related lives in
`core:database`.

1. Edit the entity (`entity/`) or DAO (`dao/`).
2. Bump `version` in `AppDatabase` and provide a migration:
   - basic changes: `autoMigrations = [AutoMigration(from = 1, to = 2)]` on `@Database`. Room fails the build for
     ambiguous changes such as deleting or renaming a table or column and asks for an `AutoMigrationSpec`;
   - complex changes (for example splitting a table): a `Migration(from, to)` from `androidx.room3.migration`, whose
     `suspend fun migrate(connection: SQLiteConnection)` runs SQL, registered with `addMigrations(...)` in
     `DatabaseModule`.
3. Build once so Room exports the new JSON into `core/database/schemas/`, and commit it. Never edit that folder by hand.
4. Avoid `fallbackToDestructiveMigration`: it deletes all data. If losing data is acceptable for some versions,
   `fallbackToDestructiveMigrationFrom(...)` and `fallbackToDestructiveMigrationOnDowngrade()` are narrower.
   Chat history is real user data, so the starter does not use any of them.
5. Test migrations with `MigrationTestHelper` from `androidx.room3:room3-testing`, with the schema folder as assets.
   `core:database` has no `androidTest` source set yet; add one, and a test runner, when the first migration appears.

## Change the app identity

Package, applicationId, app name, flavors and Firebase change only through the `mobile-app-config` plugin
([ADR 4](decisions/0004-change-identity-via-mobile-app-config.md)). Steps: skill `setup-starter`.
