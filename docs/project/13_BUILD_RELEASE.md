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

The repository intentionally leaves the release variant unsigned unless the owner supplies a
local signing configuration. A reproducible local flow is:

```powershell
keytool -genkeypair -v -keystore $env:DEADLINEHUB_KEYSTORE `
  -alias deadlinehub-release -keyalg RSA -keysize 2048 -validity 10000
.\gradlew.bat assembleRelease
& "$env:ANDROID_HOME\build-tools\36.1.0\apksigner.bat" sign `
  --ks $env:DEADLINEHUB_KEYSTORE `
  --ks-key-alias deadlinehub-release `
  app\build\outputs\apk\release\app-release-unsigned.apk
```

Keep keystore passwords in the shell/CI secret store, never in `signing.properties` committed
to Git. The checked-in release build has shrinking disabled until the owner-provided OAuth
implementation is tested with R8; the release code path still uses the same redacted logger
and contains no debug-only payload logging.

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
- Neutral project-owned adaptive launcher icon is declared through `@mipmap/ic_launcher`
  with a pre-API-26 vector fallback; no source-app trademarks are bundled.

CI runs `.github/workflows/android.yml` on `main` pushes and pull requests. It installs the
checked-in Android platform and executes `qualityGate`; connected-device tests remain a local
emulator/device gate because hosted CI has no source accounts or physical notification apps.

## 8. Distribution

MVP may initially be distributed as a signed APK for personal testing.

If publishing to Google Play, perform a separate policy review, especially around Notification Access, user data disclosure, Gmail restricted/sensitive scopes, and privacy requirements.
