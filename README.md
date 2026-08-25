# DeadlineHub

DeadlineHub is a local-first Android application that surfaces source messages
which look like deadlines. It is intentionally not a task manager, calendar, or
reminder application.

The complete product and engineering source of truth lives in
[`docs/`](docs/README.md). Agents and contributors must read
[`docs/Agent.md`](docs/Agent.md) and follow the ordered checklist in
[`docs/task.md`](docs/task.md) before changing implementation.

## Repository baseline

Bootstrap inspection on 2026-08-25 found `main` at `e16591e`, with this README
as the only tracked project file and the complete `docs/` source-of-truth set as
pre-existing untracked work. Those documents were preserved without rewriting
their product scope and added as the initial development baseline.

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

The bootstrap UI is deliberately only a launchable Compose shell. Production
Room entities, source implementations, workers, detector behavior, and Inbox or
Settings features belong to their ordered tasks in `docs/task.md`.
