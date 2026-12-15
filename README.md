# Android Agentic Starter

Multi-module Android app: Jetpack Compose, Clean Architecture, Hilt, Room, DataStore, Navigation 3.
The layout follows the [Now in Android](https://github.com/android/nowinandroid) style: shared code lives in `core/*`
modules, and each feature is an `api` module (its route) plus an `impl` module (its screens).
Two presentation patterns, each used where it fits: **MVVM-lite** (default) and **MVI** (complex screens).

## Run it

Requirements: Android Studio (current stable), JDK 21, Android SDK 37.

```bash
./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck
```

Architecture rules are checked by the Gradle module graph and by Konsist tests, code smells by detekt
(`config/detekt/detekt.yml`), formatting by ktlint (`./gradlew ktlintFormat` fixes it). The module rules are in
[system architecture](docs/system-architecture.md#modules).

## Layout

```
app/                    MainActivity, NavGraph (the one back stack), Hilt root
core/model              ChatMessage, ThemeMode                          (JVM)
core/common             DispatcherProvider, DataSourceError, CoreError  (JVM)
core/domain             ports (repository, engine) and use cases        (JVM)
core/data               repositories, engines, ErrorHandler, DI bindings
core/database           Room: AppDatabase, DAO, entity
core/datastore          DataStore<Preferences>
core/network            Retrofit and the fake chat backend
core/designsystem       AppTheme, Spacing, ContentWidth
core/ui                 MviViewModel, error texts
core/navigation         Navigator over the Nav3 back stack
core/testing            shared fakes and test rules                     (JVM, tests only)
feature/<name>/api      XRoute : NavKey, navigateToX() extension
feature/<name>/impl     screens, ViewModels, XEntry.kt, tests
feature/home/...        start screen: a grid of every mini-app's tile
feature/payment/...     shared payment flow, opened by other mini-apps (fake gateway)
feature/shop/...        sample mini-app that pays through payment and gets the result back
feature/chat/...        MVI example
feature/settings/...    MVVM-lite example
build-logic/convention  convention plugins that every module applies
```

## First 10 minutes

1. Give the app its identity with the [mobile-app-config](https://github.com/dthuy62/mobile-app-config) plugin.
   Claude Code offers to install it when you open this folder (see `.claude/settings.json`); then run
   `/mobile-app-config:android` and ask for your package and app name. From a shell:
   ```bash
   pipx install git+https://github.com/dthuy62/mobile-app-config.git
   mobile-app-config package-name --application-id com.acme.app --app-name "Acme" --root-project-name "acme-android"
   ```
   Codex: `codex plugin marketplace add dthuy62/mobile-app-config`. Flavors (`dev`, `stg`, `prod`) are optional:
   `mobile-app-config flavors`.
2. Add a feature: `scripts/new-feature.sh profile`. It creates `feature/profile/api` and `feature/profile/impl`,
   and registers both in `settings.gradle.kts`, `:app` and `navigation/NavGraph.kt`.
3. Swap the assistant: implement the `ChatEngine` port (in `core/domain`) in `core/data` (Gemini, on-device model,
   your API), then change one `@Binds` in `core/data/.../di/RepositoryModule.kt`.
4. Read `docs/README.md` (guides, architecture, decisions) and `AGENTS.md` (same rules for AI agents).
5. Enable the pre-commit hook once per clone: `scripts/install-git-hooks.sh`. It runs `ktlintCheck` and `detekt` when
   Kotlin files are staged. GitHub Actions (`.github/workflows/ci.yml`) runs the full verify command on every push to
   `main` and every pull request.

## Working with AI agents

- `AGENTS.md` holds the commands and never-break rules for every agent; `CLAUDE.md` imports it.
- Skills in `.claude/skills/` (`android-agentic-starter`, `new-feature`, `setup-starter`, `adr`) load on demand.
  Codex and OpenCode read them through the `.agents/skills` and `.opencode/skills` symlinks. On Windows, enable
  Developer Mode and `git config --global core.symlinks true` before cloning, or those agents will not see them.
- Architecture decisions and their reasons: `docs/decisions/`.
- Hooks (`.claude/settings.json`, `.codex/hooks.json`) block edits to generated files and flag Kotlin files over
  400 lines. They need `python3`. Test the agent layer with `python3 -m unittest discover -s tools/agents -t tools/agents`.

## Not included on purpose (add when needed)

Firebase SDK and Crashlytics, product flavors, a real backend or AI engine (the starter ships a fake backend and an
echo engine), and a store (Play) release pipeline. Test builds to Firebase App Distribution are included: see
`docs/ci-cd.md`.
