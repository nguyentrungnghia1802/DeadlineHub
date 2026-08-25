# Agent Rules — DeadlineHub

## 1. Authority and source of truth

1. Read `README.md`, `Agent.md`, `task.md`, and all relevant docs before modifying code.
2. The documentation set is the project source of truth.
3. If code and docs disagree, determine intended behavior from PRD/ADR/task acceptance criteria, fix the inconsistency, and update docs in the same task.
4. Do not silently change product scope.
5. New architectural decisions require an ADR entry.
6. Keep documentation aligned with the actual codebase at task completion.

## 2. Product invariants

7. This app surfaces **deadline-like source messages**; it is not a task manager.
8. Do not add calendar creation, reminders, automatic deadline entities, AI chat, or task management without an explicit scope change.
9. Group Inbox content by source app.
10. Order source groups by newest accepted candidate (`lastContentUpdateAt DESC`).
11. A sync with no new accepted candidate must not move a source group upward.
12. Show source icon/name and small latest-content-update date/time beneath the app name.
13. Show sender, source message/capture time, and available raw message content.
14. Long content must support collapsed preview + `View more`/`Show less`.
15. Notification-derived "full message" means all text exposed by the notification; never fabricate missing source content.
16. Candidate content retention is 72 hours from `capturedAt` unless an ADR explicitly changes it.
17. No custom backend in MVP.
18. No LLM/cloud message classification in MVP.
19. Do not use AccessibilityService, root, private database scraping, or reverse-engineered source APIs to read chat content.

## 3. Supported sources

20. Notification-backed MVP sources: Zalo, Messenger, LINE, Slack, Webex, Asana.
21. Gmail is an API-backed source using read-only authorization.
22. Use a shared notification extraction pipeline with source profiles; avoid duplicated parsers unless source behavior requires an override.
23. Keep source package mappings centralized and testable.
24. Treat external app/API behavior as untrusted and changeable.
25. Never claim full synchronization for notification-only sources.

## 4. Deadline detector rules

26. The detector must be deterministic and independently unit-testable.
27. Preserve raw message content; normalize only into a separate detection representation.
28. MVP languages: Vietnamese, English, Japanese.
29. Favor recall over precision within reasonable noise limits.
30. Use explicit stable signal/rule IDs.
31. Keep weights and acceptance threshold centralized.
32. Do not change detector threshold/weights solely to satisfy one failing test; reason about regression impact.
33. Every detector bug fix must add or update a regression fixture.
34. Material detector behavior changes require detector version bump and documentation update.
35. Do not attempt to compute/store a canonical final deadline unless project scope changes.

## 5. Data and privacy rules

36. Minimize stored data.
37. Do not store arbitrary Notification objects or unnecessary extras.
38. Never log raw private messages in release builds.
39. Never commit real user messages, tokens, email addresses, or other private data as fixtures.
40. Test fixtures must be synthetic or anonymized.
41. Request least-privilege permissions/scopes.
42. Gmail must use read-only access only for MVP.
43. Never embed confidential secrets in the APK/repository.
44. Do not export or cloud-backup message history in MVP.
45. Cleanup of expired data must be idempotent and tested.

## 6. Engineering quality

46. Use Kotlin and Jetpack Compose.
47. Use Room/SQLite for local persisted candidate data.
48. Use WorkManager for deferrable periodic Gmail/maintenance work.
49. Use coroutines with structured concurrency; never `GlobalScope`.
50. Do not block the main thread with parsing, DB, or network operations.
51. Inject `Clock` where current time affects behavior.
52. Prefer immutable state and explicit nullability.
53. Avoid `!!` except when framework/test constraints make it provably safe; document why.
54. UI code must not directly access DAO/API clients.
55. Keep domain detector independent from Android UI/framework payloads.
56. Use typed errors where recovery behavior differs.
57. Do not swallow exceptions.
58. Avoid speculative abstractions and unnecessary multi-module complexity.
59. Prefer official AndroidX/Google SDKs when they satisfy the requirement.
60. Check current official docs before introducing or upgrading external API integrations.

## 7. Task execution protocol

61. Work through `task.md` in order unless a task explicitly permits parallel execution.
62. Do not mark a task complete before all its acceptance criteria pass.
63. Before coding a task, inspect relevant current implementation and docs.
64. Implement the smallest coherent change that fully satisfies the task.
65. Add/update tests in the same task.
66. Run the narrowest relevant tests early, then the required broader validation before completion.
67. If the implementation or tests reveal an error, debug and fix it immediately; do not leave a known task-related failure for a later task.
68. Continue fixing task-related compile, lint, test, runtime, and integration errors until the task meets its definition of done.
69. Do not bypass a failing test by deleting it, weakening an assertion, suppressing a real error, or lowering quality gates without documented justification.
70. If an external limitation blocks the exact behavior, implement the safest supported fallback, document the limitation, and keep the app stable.
71. Update documentation whenever behavior, architecture, schema, detector rules, integration assumptions, or UI contracts change.
72. Mark checklist items only after verification.
73. Keep `task.md` truthful; never mark unverified work complete.

## 8. Git discipline

74. Keep unrelated changes out of the current task.
75. Use clear conventional-style commit messages when Git is available.
76. A task may have multiple commits when useful.
77. Before the final task commit, ensure tests/quality gates for that task pass.
78. Do not commit generated secrets, local IDE state, keystores, private fixtures, build outputs, or tokens.
79. Do not rewrite public/shared history unless explicitly instructed.

## 9. Testing rules

80. Detector logic requires comprehensive unit tests.
81. Retention tests must use fake/injected time, not sleeps.
82. Source normalization requires fixture tests.
83. Dedup behavior requires regression tests.
84. Room schema changes require migration tests once release persistence matters.
85. Critical Compose behavior requires UI tests.
86. Physical-device source validation is required before MVP completion.
87. Never use personal real messages as committed test data.

## 10. Completion requirements

88. A task is complete only when code builds, relevant tests pass, lint/quality checks required by the project pass, docs are current, and acceptance criteria are met.
89. The project is 100% complete only when every required task in `task.md` is checked and final release validation passes.
90. Do not stop at "mostly working" if a reproducible project-owned bug remains within the current task scope.
91. Fix newly discovered project-owned defects encountered while validating the current task if they block acceptance or are directly caused/exposed by the task.
92. For unrelated pre-existing defects that do not block the task, document them as new unchecked tasks rather than silently ignoring them.
93. Never claim a source can read data it cannot access under official/platform-supported behavior.
94. Never fabricate successful test/device/API results.
95. When a physical-device or account-dependent validation cannot be executed in the agent environment, leave that checklist item unchecked and provide exact manual validation instructions.
