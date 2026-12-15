# 11. Scope data by user id

Status: Accepted (2026-12-15)

## Context

The app needs sign-in, and with it a rule for what happens to one user's data when another user signs in on the same
device. Clearing by hand at each sign-out does not hold: every new cache, table or SDK is one more thing to remember.
The Flutter starter of this team solves it with three scopes (app, user, screen), a `SessionManager` that awaits a
list of `UserDataStore`s before it emits the end of a session, and a login that waits for that. This ADR brings the
design to Kotlin and uses what the platform adds.

## Decision

- **Three scopes.** Pick the narrowest. *Screen*: a ViewModel, cleared with its back stack entry. *User*: data that
  must not reach the next user (their messages, caches, ids given to SDKs). *App*: the device's, kept for everyone
  (theme, connectivity). App scope never holds user data.
- **Data belongs to a user id.** `SessionManager` (`domain/session`) is the only way to sign in or out. The id of the
  user the local data belongs to is stored with the session. When the id changes (a sign-out, or a sign-in as
  someone else) the manager cancels the user scope, clears every `UserDataStore`, then emits the new
  `SessionState`. Signing in again as the owner keeps the data. A failed clear keeps the owner, so the next sign-in of
  someone else clears again.
- **Stores register themselves.** Each `UserDataStore` is bound with `@Binds @IntoSet` next to its code and the
  manager receives the set; a Konsist test fails for one that is not bound. `AppDatabase` holds only user data and is
  one store (`clearAllTables()`), so a table added later is cleared with no extra code.
- **Work is cancelled with the session.** Work for the user that outlives a screen runs in `@UserScope`, whose
  children the manager cancels and joins before clearing. A Konsist test keeps `@ApplicationScope` out of
  `data/repository`.
- **One lock, not cancellable.** Sign-in and sign-out run under one `Mutex`, after the stored session is restored, so
  a sign-in waits for a sign-out still clearing; clearing runs `NonCancellable`, so leaving the screen cannot leave
  half a user's data.
- **Sign-out order.** The stored session is removed first. If that fails, `signOut()` returns the error and the user
  stays signed in, because the next launch would otherwise sign them back in; `expire()` goes on, since the token is
  already refused. Then the state becomes `Ending`, which shows nothing of the user, so no screen writes their data
  while it is cleared; then the stores are cleared and the state becomes `SignedOut`.
- **Screens follow the session.** `MainActivity` builds the navigation inside `key(userId)`: a session change drops
  the whole back stack and clears every screen's ViewModel. Nothing navigates on sign-in or sign-out.
- **Session at rest.** The session is encrypted with Tink, its key in the Android Keystore. One that can never be
  read again (`SessionError.Unreadable`: key lost, bytes not a session) is removed and reads as signed out; a disk
  error keeps it for the next launch. `android:allowBackup="false"` keeps user data out of device backups.

Rejected: a Hilt custom `@UserScoped` component (the compiler would stop singletons from holding user objects, but
ViewModels cannot be injected from a custom component, so every screen would reach it through entry points); one
database file per user (as safe as `clearAllTables()` here, with more code); listing the stores in one module (in a
multi-module app it would have to know every feature); `EncryptedSharedPreferences` (deprecated).

## Consequences

Adding user data needs no clean-up code when it lives in `AppDatabase`, and one `@IntoSet` binding otherwise, which a
test checks. A sign-out cancels sync work, so a write not yet pushed is lost from the server copy: push before
sign-out, or warn, when that matters. Sign-in is a fake (`FakeAuthGateway`); a real backend adds a gateway and an
`okhttp3.Authenticator` that refreshes the token and calls `SessionManager.expire()` when the refresh is refused.
Amends [ADR 9](0009-offline-first-with-room-as-source-of-truth.md): the sync push runs in `@UserScope`.
