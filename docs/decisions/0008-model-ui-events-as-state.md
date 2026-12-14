# 8. Model UI events as state, not as an effect channel

Status: Accepted (2026-12-14)

Replaces the "Effect" part of [ADR 2](0002-default-to-mvvm-lite-and-use-mvi-when-needed.md).

## Context

`MviViewModel` had a `Channel` of one-shot effects, collected with `CollectEffects`. The Android guide on
[UI events](https://developer.android.com/topic/architecture/ui-layer/events) advises against this: an event sent while
no collector is active can be lost or arrive late, and the event is invisible in the state a test or a screenshot sees.
In `ui/chat` both effects were avoidable: "open settings" started in the UI, and "scroll to bottom" followed a change
that was already in state.

## Decision

The ViewModel exposes state only. Pick the first rule that fits:

- **Event starts in the UI and needs no business logic** (navigation from a click, opening a sheet): the UI handles
  it directly, calling the navigation callback. It never goes through the ViewModel.
- **UI behaviour that follows a state change** (scroll to the new message, focus a field): the screen reacts to the
  state with `LaunchedEffect(key)`.
- **ViewModel raises something the user must see once** (a snackbar after a save, navigate after login succeeds): put it
  in state, for example `val userMessage: UserMessage?`, and add an intent or function such as `messageShown()` that the
  screen calls after handling it, which clears it.

`MviViewModel` keeps `State` and `Intent` only; `UiEffect` and `CollectEffects` are removed.
Rejected: keeping the `Channel` (can drop events, as above); `SharedFlow(replay = 0)` (drops events with no collector).

## Consequences

Every event is visible in `state.value`, so tests and previews cover it. A ViewModel-raised event costs one field
and one "shown" call. Screens that need a third flag still move to MVI, as ADR 2 says.
