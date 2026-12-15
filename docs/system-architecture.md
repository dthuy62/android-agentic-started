# System architecture

## Modules

```mermaid
flowchart TD
    APP[":app<br/>MainActivity, NavGraph, Hilt root"] --> IMPL["feature:*:impl<br/>Screen, ViewModel, XEntry"]
    APP --> DATA[":core:data<br/>repositories, engines, ErrorHandler, bindings"]
    IMPL --> API["feature:*:api<br/>XRoute, navigateToX()"]
    IMPL --> SHARED[":core:ui, :core:designsystem<br/>:core:navigation"]
    IMPL --> DOM[":core:domain<br/>ports, use cases"]
    API --> NAV[":core:navigation<br/>Navigator"]
    DATA --> DOM
    DATA --> IO[":core:database, :core:datastore<br/>:core:network"]
    DATA --> COM[":core:common"]
    DOM --> COM
    DOM --> MODEL[":core:model"]
```

- The arrows are the only allowed edges. `:app` uses `:core:data` and every feature `impl`. A feature `impl` uses its own
  `api`, the core UI modules and `:core:domain`. A feature `api` uses `:core:navigation` only. `:core:data` uses
  `:core:domain`, the three data-source modules and `:core:common`. `:core:domain` uses `:core:model` and `:core:common`.
- A feature never depends on `:core:data` or on another feature's `impl`. Two features reach each other only through
  `api` modules.
- Gradle enforces the edges: a module sees only what its build file declares. The pure JVM modules (`:core:model`,
  `:core:common`, `:core:domain`) cannot use Android types at all.
- Konsist (`ArchitectureTest`) covers what a build file cannot express: no feature imports a data package, features reach
  each other through `api` packages only, no feature build file depends on another feature's `impl`, time is not read
  with `System.currentTimeMillis()`, and only `ErrorHandler` catches exceptions. See
  [code standards](code-standards.md#automated-checks).
- The module split is recorded in [ADR 11](decisions/0011-split-into-feature-and-core-modules.md).
- Repositories are offline-first: the UI reads Room only, and the network keeps it in sync
  ([ADR 9](decisions/0009-offline-first-with-room-as-source-of-truth.md)).
- How many layers a feature really needs is a per-feature decision
  ([ADR 5](decisions/0005-scale-structure-with-feature-complexity.md)); the edges above are the only fixed part.

## Presentation patterns: which, when

Both share one idea: **unidirectional data flow with a single immutable state**.

|                 | MVVM-lite (default)                   | MVI                                                                                               |
|-----------------|---------------------------------------|---------------------------------------------------------------------------------------------------|
| State           | one `UiState` in a `StateFlow`        | one `State` in a `StateFlow`                                                                      |
| Input           | public functions on the ViewModel     | one `onIntent(Intent)` entry point                                                                |
| Events          | in state, or handled in the UI        | in state, or handled in the UI ([ADR 8](decisions/0008-model-ui-events-as-state.md))             |
| Pick it when    | simple screens, settings, small forms | interdependent state, streaming or async work, you want inputs logged                            |
| Example         | `feature/settings/impl`               | `feature/chat/impl`                                                                               |

Start with MVVM-lite. Move a screen to MVI when you would add a third boolean flag, a second event field in state, or you
hit ordering bugs between async calls. Never mix both in one screen. Why this split and not MVC, MVP or many flows per
screen: [ADR 2](decisions/0002-default-to-mvvm-lite-and-use-mvi-when-needed.md).

```mermaid
flowchart LR
    V["View<br/>XScreen / XContent"] -- "onIntent(intent)" --> VM["MviViewModel"]
    VM -- "setState { copy(...) }" --> S["StateFlow&lt;State&gt;"]
    S --> V
```

## Sending a chat message

The chat feature (`feature/chat/impl`) is the reference for streaming and persistence. The use case lives in
`core:domain`, the repository and engine implementations in `core:data`.

```mermaid
sequenceDiagram
    participant U as User
    participant S as ChatScreen
    participant V as ChatViewModel
    participant C as SendMessageUseCase
    participant R as ChatRepository
    participant E as ChatEngine
    U->>S: tap Send
    S->>V: onIntent(SendClicked)
    V->>C: invoke(text)
    C->>R: append(User, text)
    C->>R: observeMessages().first()
    C->>E: streamReply(history)
    loop each token
        E-->>C: token
        C-->>V: Streaming(text so far)
        V-->>S: state.streamingText
    end
    C->>R: append(Assistant, reply)
    C-->>V: Done
    Note over R,V: Room Flow emits the stored messages,<br/>ViewModel updates state; the screen scrolls
```

## Errors

```mermaid
flowchart LR
    X["Exception in core:data<br/>(IO, HTTP, Room, SDK)"] --> H["ErrorHandler.runCatching /<br/>runCatchingStream"]
    H --> M["feature mapper, then<br/>CoreErrorMapper"]
    M --> L["Either.Left(DataSourceError)"]
    M -. "Unexpected only" .-> R["ErrorReporter"]
    L --> VM["ViewModel keeps the error<br/>in UI state"]
    VM --> UI["core:ui message()<br/>string resource"]
```

Expected failures are values, not exceptions, and `ErrorHandler` (in `core:data`) is the only code that catches
([ADR 10](decisions/0010-typed-errors-with-datasourceerror-and-either.md)). Cancellation is always rethrown.

## Dependency injection and lifetimes

Hilt wires everything. Interfaces live in `core:domain`, implementations in `core:data`, and their `@Binds` are in
`core/data/.../di/RepositoryModule.kt`. Each infrastructure module provides its own objects: `DatabaseModule`
(`core:database`), `DataStoreModule` (`core:datastore`) and `NetworkModule` (`core:network`). `CoroutinesModule` and
`TimeModule` (`core:data`) provide `DispatcherProvider`, the application scope and `Clock`. Lifetimes are listed in the
[codebase summary](codebase-summary.md#lifetimes).

## Navigation

Navigation 3 with one back stack. `app/.../navigation/NavGraph.kt` owns it: it wraps the stack in a `Navigator`
(`core:navigation`), starts on `HomeRoute` and builds `entryProvider { homeEntry(navigator); chatEntry(navigator); ... }`.
Each feature `impl` has an `XEntry.kt` that registers its screen.

- Features open each other through `navigateToX()` extensions in the other feature's `api` module. Chat opens settings
  with `navigateToSettings()` from `feature:settings:api`.
- Home is a launcher. A mini-app's `impl` puts a tile on it with a Hilt `@IntoSet` provider of `MiniApp` (`core:ui`:
  title, icon, route, order), as `ChatMiniAppModule` does. Home lists every tile it is given and depends on no other
  feature, so adding a mini-app never edits Home. A screen that belongs to another mini-app provides no tile.
- A screen that hands something back (payment, a picker) puts its result type in its `api` module and sends it with
  `NavigationResults.send()` (`core:navigation`) before it closes. The opener's ViewModel collects
  `results<PaymentResult>()` from `init`, since it stays alive under the opened screen, and filters by its own request
  id. See `feature/shop` and `feature/payment`. Results are not kept across process death, so the opener re-checks the
  server.
- Screens take navigation as callbacks (`onOpenSettings`, `onBack`), and the entry wires them to the `Navigator`.
- Two entry decorators (saved-state holder, then ViewModel store) scope `hiltViewModel()` to the back stack entry, so it
  is cleared on pop.

## Plugging in AI (model or API)

`ChatEngine` is the seam, a port in `core:domain`: the domain asks for a `Flow` of tokens and does not care where they
come from.

| Engine                       | What changes                                                                                      |
|------------------------------|---------------------------------------------------------------------------------------------------|
| `EchoChatEngine` (current)   | nothing; works offline for demos and tests                                                        |
| Gemini via Firebase AI Logic | new `GeminiChatEngine` in `core/data` (`engine` package), change one `@Binds`                     |
| On-device model              | new `OnDeviceChatEngine` in `core/data` (`engine` package), model download handled in `core:data`, change one `@Binds` |

Keep prompt templates, safety settings and model names in `core:data`, never in a ViewModel. Steps:
[module guides](module-guides.md#swap-the-ai-engine).

## Working with AI agents

Agents start from `AGENTS.md` and load skills (`.claude/skills/`) and path-scoped rules (`.claude/rules/`) on demand.
Decisions and their reasons live in `decisions/`, one file per decision.
