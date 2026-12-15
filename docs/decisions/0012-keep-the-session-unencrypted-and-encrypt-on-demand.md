# 12. Keep the session unencrypted and encrypt it on demand

Status: Accepted (2026-12-15)

Amends [ADR 11](0011-scope-data-by-user-id.md): the "Session at rest" decision.

## Context

ADR 11 encrypted the session with Tink, its key in the Android Keystore. That protects the token only on a rooted
device or from a copied file: app-private storage already keeps other apps out. Every app made from the starter paid
for it: a dependency, a failure of its own (a lost Keystore key, an unreadable session), a branch that removes such a
session, and tests for both. For an app whose identity lives only on the device, such as a guest mode, a lost key
loses the identity and its data for good. Adding encryption later is easy (read the plain value if present, write it
encrypted); removing it from a shipped app is not.

While checking this, the encryption turned out to hide a gap: on Android 12 and later, `android:allowBackup="false"`
stops cloud backup but not a transfer to a new device, and the app had no `dataExtractionRules`.

## Decision

- The session (user id, access token) and the data owner are stored in app-private DataStore, not encrypted
  (`DataStoreSessionStore`). `SessionStore` stays the seam: an app that needs encryption binds another implementation.
- `res/xml/data_extraction_rules.xml` excludes every file from cloud backup and from device transfer, besides
  `allowBackup="false"`: no session or user data leaves the device, and a new phone starts signed out.
- A corrupt session file reads as empty (`ReplaceFileCorruptionHandler`): signed out, and with no data owner the next
  sign-in clears the local data. `SessionError.Unreadable` is removed; a disk error still reads as signed out and keeps
  the session for the next launch.
- [Module guides](../module-guides.md), "Encrypt the session", says when and how to add encryption back.

## Consequences

The token can be read on a rooted device or from a copy of the app's files; apps that must meet OWASP MASVS-L2, or
hold high-value long-lived tokens, encrypt the session. Unlike this team's Flutter starter, whose token sits in
`flutter_secure_storage`. An app that adds a file it wants carried to a new phone adds an `<include>` to the extraction
rules.
