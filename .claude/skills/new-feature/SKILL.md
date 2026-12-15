---
name: new-feature
description: Use when adding a new screen, feature or mini-app to this Android super app starter, from scaffolding the feature modules to navigation and tests.
---

# Add a feature (a mini-app)

1. Run `scripts/new-feature.sh <name>` (lowercase letters and digits). It creates two modules and registers them:
   - `feature/<name>/api`: `<Name>Route` and `Navigator.navigateTo<Name>()`, the only things other features may use.
   - `feature/<name>/impl`: an MVVM-lite `<Name>ViewModel`, `<Name>Screen` + `<Name>Content`, `<name>Entry(navigator)`
     and a starter `<Name>ViewModelTest`. Add `--mvi` for an `MviViewModel` with a `<Name>Contract` file instead.
   - both in `settings.gradle.kts`, the impl in `app/build.gradle.kts`, and `<name>Entry(navigator)` in
     `navigation/NavGraph.kt`.
   - a Home tile: `<Name>MiniAppModule` provides a `MiniApp` (title, icon, route, order) `@IntoSet`. Pick a real
     icon and order. Delete the file when the screen is part of another mini-app rather than a mini-app of its own.
2. Then run `./gradlew ktlintFormat`.
3. To open it from another feature, add `implementation(projects.feature.<name>.api)` to that feature's
   `build.gradle.kts` and call `navigator.navigateTo<Name>()`. Never depend on another feature's `impl`. When the
   opened screen hands something back, put the result type in its `api`, send it with `NavigationResults`, and collect
   it in the opener's ViewModel (copy `feature/shop` and `feature/payment`).
4. Keep MVVM-lite unless the MVI rule in skill `android-agentic-starter` applies. Pick the lowest structure level that
   fits (see "How much structure" there): inject a `core:domain` repository interface directly, with no use case or
   mapper, when that is enough. Logic shared with another feature goes in `core:domain`, not in either feature.
5. Extend `<Name>ViewModelTest` with fakes from `core:testing` (add a fake there for a new domain interface) and
   `MainDispatcherRule`.
6. Put user-facing text in the impl module's `src/main/res/values/strings.xml`. Add a `<Name>ScreenshotTest` with light
   and dark entries for `<Name>Content` (copy `feature/chat/impl`), run `./gradlew recordRoborazziDebug` and check the
   PNGs in the module's `src/test/screenshots/`.
7. Run `./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck`.
