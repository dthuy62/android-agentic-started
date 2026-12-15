# 9. Offline-first, with Room as the source of truth

Status: Accepted (2026-12-14)

## Context

A real app talks to a backend, but chat history is user data that must survive a bad network and must never be
replaced by an older or empty copy from a server. The Android guide on the
[data layer](https://developer.android.com/topic/architecture/data-layer/offline-first) recommends offline-first
repositories: the UI reads only the local store, and the network keeps it in sync.

## Decision

- `ChatRepositoryImpl` reads and writes Room only. The UI never waits for the network to show data.
- After a local write, the repository pushes the whole local snapshot to `ChatNetworkDataSource` in the
  `@ApplicationScope` scope (`@UserScope` since [ADR 11](0011-scope-data-by-user-id.md)), so leaving the screen does not cancel it. A failed push is logged; the next write sends
  the snapshot again.
- `refresh()` restores from the backend only when the device has no messages (a new install). It never overwrites
  local rows, so a sync bug cannot delete history.
- The network has its own model (`NetworkChatMessage`), kept apart from the Room entity and the domain model.
- `di/NetworkModule` binds Retrofit (`RetrofitChatNetwork`) when the `backendUrl` Gradle property is set, and the
  in-memory `FakeChatNetworkDataSource` otherwise, so the starter runs with no server.

Rejected: network-first reads (blank screen offline); replacing local rows with the server copy on every refresh
(loses unsent messages); per-row sync flags and WorkManager now (needs a schema migration and a scheduler before any
project has a backend). Move to those when a project needs two-way sync across devices.

## Consequences

The app works offline by default, and sync failures never reach the user's data. The snapshot push is simple but
sends every message each time; replace it with incremental sync (sync flags plus WorkManager, as nowinandroid does)
when the history grows or several devices write.
