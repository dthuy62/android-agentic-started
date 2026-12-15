# Quick start

Requirements: Android Studio (current stable), JDK 21, Android SDK 37.

## Run and verify

Open the project in Android Studio and run the `app` configuration, or from a shell:

```bash
./gradlew assembleDebug
```

Verify everything before saying a task is done:

```bash
./gradlew assembleDebug testDebugUnitTest verifyRoborazziDebug lintDebug detekt ktlintCheck
```

`./gradlew ktlintFormat` fixes formatting. This is the same command CI runs, and it covers every module.

## Make it yours

Give the app its package, applicationId and name with the `mobile-app-config` plugin, never by hand. The steps, including
flavors and Firebase, are in skill `setup-starter` and in the root `README.md`.

## Add a feature

```bash
scripts/new-feature.sh profile          # MVVM-lite
scripts/new-feature.sh profile --mvi    # MVI with a Contract file
```

The script creates `:feature:profile:api` and `:feature:profile:impl` and registers them in `settings.gradle.kts` and
`:app`, adds the new entry to `navigation/NavGraph.kt`, and gives it a Home tile (`ProfileMiniAppModule`; delete that
file if the screen is part of another mini-app). A feature's entry is a function in its `impl`, like
the one in `feature/settings/impl` (`SettingsEntry.kt`):

```kotlin
fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsRoute> { SettingsScreen(onBack = navigator::goBack) }
}
```

Keep it simple first: inject a repository interface from `core:domain` into the ViewModel and add a use case only when
logic is real or shared ([code standards](code-standards.md#how-much-structure-per-feature)). More recipes:
[module guides](module-guides.md).

## Turn on the local checks

```bash
scripts/install-git-hooks.sh
```

The pre-commit hook runs `ktlintCheck` and `detekt` when Kotlin files are staged. Skip it once with
`git commit --no-verify`; CI still runs the full command on every push to `main` and every pull request.

## Send builds to testers

Merging a pull request into `develop` builds a signed release APK and sends it to Firebase App Distribution. It needs a
one-time setup (Firebase app, signing key, GitHub secrets); without it the step is skipped and CI stays green. See
[CI/CD](ci-cd.md).

## Where to read next

[System architecture](system-architecture.md) for the module graph and the big picture,
[codebase summary](codebase-summary.md) for where things live, and `AGENTS.md` for the rules AI agents follow.
