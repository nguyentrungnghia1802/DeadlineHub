# Build and Release

## 1. Build variants

Recommended:

- `debug` — local diagnostics and fixture tooling allowed;
- `release` — no sensitive logs, optimized/shrunk if stable.

Optional `benchmark` only if performance work later justifies it.

## 2. Build quality gates

Before merge/release:

- Gradle build succeeds;
- Kotlin compile succeeds;
- unit tests pass;
- lint passes or approved baseline is documented;
- instrumentation tests for critical flows pass;
- no secrets committed;
- docs updated.

Bootstrap provides a deterministic aggregate command:

```text
./gradlew qualityGate
```

It runs ktlint checks, local unit tests, Android lint, debug/release assembly, and instrumentation APK assembly. Device tests remain explicit because they require a running emulator/device:

```text
./gradlew connectedDebugAndroidTest
```

## 3. Secrets/configuration

Do not commit:

- signing keystores;
- keystore passwords;
- OAuth secrets;
- personal account tokens;
- exported real message fixtures.

Provide `.env.example`/local property guidance only for values truly needed.

## 4. Signing

Use a dedicated release keystore outside version control. Document local/CI setup without documenting secret values.

## 5. R8/ProGuard

Enable release shrinking only after testing Gmail/Room/serialization dependencies. Add keep rules narrowly.

## 6. Versioning

Use semantic-like application versions:

- `versionName`: `0.1.0`, `0.2.0`, `1.0.0`;
- monotonically increasing `versionCode`.

## 7. Pre-release checklist

- Permission explanation accurate.
- Retention verified with test clock/manual test.
- Notification listener survives reboot/process lifecycle as expected.
- Gmail reauthorization behavior tested.
- Source app icons/branding reviewed for distribution suitability.
- Privacy policy prepared if distributing outside personal sideload use.
- Android backup settings reviewed.
- No debug sensitive logging enabled.

## 8. Distribution

MVP may initially be distributed as a signed APK for personal testing.

If publishing to Google Play, perform a separate policy review, especially around Notification Access, user data disclosure, Gmail restricted/sensitive scopes, and privacy requirements.
