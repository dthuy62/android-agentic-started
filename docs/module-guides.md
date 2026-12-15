# Module guides

How-to guides for the recurring jobs. Rules and reasons are in [code standards](code-standards.md) and the ADRs.

## Chat (MVI reference)

`ui/chat` shows the full path: `ChatScreen` -> `ChatViewModel` (`MviViewModel<ChatState, ChatIntent>`) ->
`ObserveMessagesUseCase` / `SendMessageUseCase` -> `ChatRepository` and `ChatEngine` -> Room and `EchoChatEngine`.
The contract (`ChatContract.kt`) holds the state and intents; scrolling and navigation stay in the screen
([ADR 8](decisions/0008-model-ui-events-as-state.md)). The sequence is in
[system architecture](system-architecture.md#sending-a-chat-message).

Use it as the model when a screen has streaming or async work, or interdependent state.

## Settings (MVVM-lite, level 0)

`ui/settings` shows the smallest shape: one `UiState` as a `StateFlow`, plain functions for actions, and the ViewModel
injecting `SettingsRepository` directly because a use case would be a pass-through. Use it as the model for forms and
simple screens.

## Add a screen

```bash
scripts/new-feature.sh profile          # MVVM-lite
scripts/new-feature.sh profile --mvi    # MviViewModel + Contract file
```

It creates `ui/profile/` (Route, ViewModel, Screen + Content) and a starter ViewModel test. Then register the route in
`navigation/NavGraph.kt` with an `entry<ProfileRoute> { ProfileScreen(...) }` line, pass any navigation as callbacks, put
text in `strings.xml`, and run the verify command. Details for agents: skill `new-feature`.

## Share logic between features

A use case or repository used by two features lives in `domain/`, not inside either feature. Both ViewModels inject it.
Features never import each other; if one must open the other, `NavGraph.kt` passes a callback.

## Swap the AI engine

1. Implement `ChatEngine` in `data/engine` (for example `GeminiChatEngine`). It wraps its token `Flow<String>` with
   `ErrorHandler.runCatchingStream` (a feature mapper for SDK-specific errors if needed), like `EchoChatEngine`.
2. Change the one `@Binds` for `ChatEngine` in `di/RepositoryModule.kt`.
3. Keep prompt templates, safety settings and model names in `data/`.
4. Add a fake or a test for the new engine; `SendMessageUseCase` tests keep using a fake engine.

## Connect a backend

Chat syncs offline-first ([ADR 9](decisions/0009-offline-first-with-room-as-source-of-truth.md)). With no backend the
app uses `FakeChatNetworkDataSource`, an in-memory copy.

1. Point the build at your server: `./gradlew assembleDebug -PbackendUrl=https://api.example.com/` (or set
   `backendUrl` in `~/.gradle/gradle.properties`). The URL must end with `/`. `di/NetworkModule` then binds
   `RetrofitChatNetwork`.
2. Change the endpoints in `ChatApi` (`data/network/RetrofitChatNetwork.kt`) and the fields of `NetworkChatMessage` to
   match the server. Mapping to and from the Room entity stays in `ChatRepositoryImpl`.
3. The access token is added by `data/network/AuthInterceptor`; add other headers the same way in `NetworkModule`, and
   never put tokens in `BuildConfig`.
4. For a new resource, add a `XNetworkDataSource` interface with a Retrofit and a fake implementation, and keep the
   repository reading from Room.

## Encrypt the session

The session is stored unencrypted in app-private DataStore ([ADR 12](decisions/0012-keep-the-session-unencrypted-and-encrypt-on-demand.md)).
Encrypt it when the app must meet OWASP MASVS-L2 (finance, health, enterprise), holds long-lived high-value tokens, or
an audit asks for it.

1. Add `com.google.crypto.tink:tink-android` to `gradle/libs.versions.toml`, and provide an `Aead` in `di/SessionModule`
   from `AndroidKeysetManager` (keyset in its own shared preferences, master key `android-keystore://...`). Build it
   lazily (`dagger.Lazy<Aead>`): it touches the Keystore, which must not run on the main thread.
2. Write `EncryptedSessionStore : SessionStore` and bind it instead of `DataStoreSessionStore`. Encrypt the session
   (user id and token as one value) with associated data such as `"session.v1"`, and keep the data owner in plain text:
   it must stay readable when the key is lost.
3. Migrate: when `readSession()` finds the plain `user_id` and `access_token` and no encrypted value, write the
   encrypted value and remove the plain keys in one `edit`.
4. A lost key (`GeneralSecurityException` on decrypt, such as after a Keystore reset): remove the session and read it
   as signed out, keeping the data owner, so the same user signing in again keeps their data. Map it to its own
   `DataSourceError` so `SessionManagerImpl.restoreSession` can tell it from a disk error, which must keep the session.
5. Guest mode or any identity that exists only on the device: do not encrypt that id. A lost key would lose the guest
   and their data for good; encrypt only the tokens.

## Change the database

The app uses Room 3 (`androidx.room3`, [ADR 6](decisions/0006-use-room-3.md)).

1. Edit the entity or DAO in `data/local`.
2. Bump `version` in `AppDatabase` and provide a migration:
   - basic changes: `autoMigrations = [AutoMigration(from = 1, to = 2)]` on `@Database`. Room fails the build for
     ambiguous changes such as deleting or renaming a table or column and asks for an `AutoMigrationSpec`;
   - complex changes (for example splitting a table): a `Migration(from, to)` from `androidx.room3.migration`, whose
     `suspend fun migrate(connection: SQLiteConnection)` runs SQL, registered with `addMigrations(...)` in
     `DatabaseModule`.
3. Build once so Room exports the new JSON into `app/schemas/`, and commit it. Never edit that folder by hand.
4. Avoid `fallbackToDestructiveMigration`: it deletes all data. If losing data is acceptable for some versions,
   `fallbackToDestructiveMigrationFrom(...)` and `fallbackToDestructiveMigrationOnDowngrade()` are narrower.
   Chat history is real user data, so the starter does not use any of them.
5. Test migrations with `MigrationTestHelper` from `androidx.room3:room3-testing` in `androidTest`, with the schema
   folder as assets. Add this when the first migration appears; `androidTest` and `HiltTestRunner` are already set up.

## Change the app identity

Package, applicationId, app name, flavors and Firebase change only through the `mobile-app-config` plugin
([ADR 4](decisions/0004-change-identity-via-mobile-app-config.md)). Steps: skill `setup-starter`.
