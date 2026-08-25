# DeadlineHub

DeadlineHub is a local-first Android application that surfaces source messages
which look like deadlines. It is intentionally not a task manager, calendar, or
reminder application.

The complete product and engineering source of truth lives in
[`docs/`](docs/README.md). Agents and contributors must read
[`docs/Agent.md`](docs/Agent.md) and follow the ordered checklist in
[`docs/task.md`](docs/task.md) before changing implementation.

## Repository baseline

The repository contains the Android app, its source-of-truth documentation, and
the local/CI quality configuration. Product scope remains local-first and
notification/Gmail read-only; no backend or task-management feature is included.

## Bootstrap toolchain

- Android SDK Platform 37 (`compileSdk`/`targetSdk` 37), minimum API 23.
- JDK 17 or newer to run Gradle; source/target bytecode is Java 17.
- The checked-in Gradle Wrapper downloads the pinned Gradle distribution and
  validates its SHA-256 checksum.
- Kotlin, Compose, Room, WorkManager, KSP, and quality-tool versions are pinned
  in [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

Set `ANDROID_HOME` to an SDK containing Platform 37. On Windows, also ensure
`JAVA_HOME` points to a JDK 17+ installation before using `gradlew.bat`.
Machine-specific paths belong in environment variables or ignored
`local.properties`; never commit them.

## Build and quality commands

From the repository root:

```powershell
# Format Kotlin/Kotlin DSL sources.
.\gradlew.bat ktlintFormat

# Deterministic non-device gate: formatting, unit tests, lint, debug/release
# APKs, and instrumentation-test APK compilation.
.\gradlew.bat qualityGate

# Run instrumentation and Compose launch tests on a connected emulator/device.
.\gradlew.bat connectedDebugAndroidTest
```

The POSIX equivalents use `./gradlew`. Useful focused commands are
`testDebugUnitTest`, `ktlintCheck`, `lintDebug`, `assembleDebug`,
`assembleRelease`, and `assembleDebugAndroidTest`.

The repository now contains the project-owned MVP foundation through the Inbox/Settings,
notification ingestion, Gmail sync boundary, WorkManager cleanup/scheduling, and redacted
logging tasks. The default build deliberately keeps Gmail OAuth unconfigured until an owner
supplies the Google Cloud client/account outside Git. Source-app and real-account validation
tasks remain explicitly listed in `docs/task.md` and must not be inferred from synthetic tests.

CI runs the non-device `qualityGate` from `.github/workflows/android.yml`; use a connected
emulator/device for `connectedDebugAndroidTest` and the manual source matrix.
