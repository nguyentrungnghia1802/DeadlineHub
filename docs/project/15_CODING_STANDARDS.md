# Coding Standards

## 1. Language

- Kotlin first.
- Prefer immutable data structures/state.
- Use nullability explicitly instead of sentinel strings.
- Avoid `!!` except in tests or provably safe framework constraints with explanation.

## 2. Coroutines

- Structured concurrency.
- No `GlobalScope`.
- Inject dispatchers when domain/data tests benefit.
- Cancellation must propagate.

## 3. Compose

- State hoisting.
- ViewModels expose immutable UI state.
- Composables should not directly access repositories/databases.
- Provide previews with synthetic data only.
- Stable keys for message/source lists.

## 4. Domain purity

Deadline detector must be pure/deterministic for a given input + configuration.

Do not reference Android UI objects from detector code.

## 5. Time

Inject `Clock` into code that depends on current time.

Store instants; format at the UI edge.

## 6. Error model

Use typed/domain errors where behavior differs. Do not swallow exceptions silently.

## 7. Naming

- `CandidateMessage` — accepted deadline-like source message.
- `NormalizedMessage` — source-independent pre-classification model.
- `SourceState` — adapter/source status.
- `lastContentUpdateAt` — newest accepted candidate timestamp.
- `lastSuccessfulSyncAt` — technical API synchronization state.

Do not use ambiguous names such as `updatedAt` when the distinction matters.

## 8. Comments

Comments explain why/constraints, not obvious syntax.

Regex rules require stable IDs and a short semantic explanation.

## 9. Constants

Centralize:

- retention duration;
- detector threshold;
- signal weights;
- source registry;
- worker unique names;
- Gmail lookback/overlap settings.

## 10. Dependencies

Before adding a dependency:

1. state the need;
2. prefer AndroidX/official SDK when suitable;
3. check maintenance/current compatibility;
4. add minimal artifact;
5. add tests around the integration boundary.

## 11. Formatting/static analysis

Use ktlint through the pinned `org.jlleitschuh.gradle.ktlint` Gradle plugin and the repository `.editorconfig`. Run `ktlintCheck` in quality gates and `ktlintFormat` for automatic formatting. Android lint runs with dependency checks and warnings treated as errors. Do not add a competing formatter without an ADR.

## 12. No speculative abstraction

Build only abstractions required by current adapters/core extension points. Avoid generic plugin frameworks or backend interfaces not needed by MVP.
