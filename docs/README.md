# DeadlineHub — Project Documentation

DeadlineHub is a local-first Android application that collects messages which **look like deadlines** from supported communication/work apps and groups them by source application.

The product deliberately does **not** create tasks, calendar events, reminders, or automatic deadlines. Its job is only to surface likely deadline-related messages so the user can manually transfer the information elsewhere.

## Core product behavior

- Messages are grouped by source app.
- The app with the newest accepted deadline-like message is shown first.
- Each app header shows its logo, name, and a small `Updated <date/time>` line.
- Each message shows sender, sent/received time, and message content.
- Long messages are collapsed and expose a `View more` action.
- Raw captured message content is kept for at most 72 hours, then deleted automatically.
- Notification-based sources are processed when Android posts notifications.
- Polling-capable sources may also be checked periodically; the default periodic interval is approximately 6 hours.
- No project backend/server is required for the MVP.

## Supported sources

| Source | MVP ingestion | Notes |
|---|---|---|
| Zalo | Android notification listener | Only content exposed by Zalo notifications can be captured. |
| Messenger | Android notification listener | Same limitation as above. |
| LINE | Android notification listener | Same limitation as above. |
| Slack | Android notification listener | Optional official API adapter can be added later. |
| Webex | Android notification listener | Optional official API adapter can be added later. |
| Asana | Android notification listener | Optional official API adapter can be added later. |
| Gmail | Gmail API + optional notification hint | Use read-only authorization and fetch message details; periodic sync ~6h. |

## Documentation map

1. `00_PRODUCT_OVERVIEW.md` — vision, principles, vocabulary.
2. `01_PRD.md` — product requirements and acceptance criteria.
3. `02_SCOPE_AND_REQUIREMENTS.md` — functional/non-functional scope.
4. `03_UX_UI_SPEC.md` — screen behavior and app sorting rules.
5. `04_SYSTEM_ARCHITECTURE.md` — modules, boundaries, data flow.
6. `05_SOURCE_ADAPTERS.md` — contract for every source adapter.
7. `06_NOTIFICATION_INGESTION.md` — Android notification capture details.
8. `07_GMAIL_INTEGRATION.md` — Gmail authorization and synchronization.
9. `08_DEADLINE_DETECTION_ENGINE.md` — deadline-like classification logic.
10. `09_DATA_MODEL_AND_RETENTION.md` — Room schema and 72-hour deletion.
11. `10_SYNC_AND_SCHEDULING.md` — realtime vs periodic ingestion.
12. `11_SECURITY_PRIVACY.md` — least privilege and local-first rules.
13. `12_TESTING_STRATEGY.md` — unit/integration/UI/device tests.
14. `13_BUILD_RELEASE.md` — builds, signing, release checklist.
15. `14_EDGE_CASES.md` — known failure modes and expected handling.
16. `15_CODING_STANDARDS.md` — Kotlin/Compose conventions.
17. `16_ADR.md` — architectural decisions.
18. `17_REFERENCE_MATRIX.md` — source capability matrix and official references.
19. `Agent.md` — mandatory rules for AI/software agents.
20. `task.md` — ordered implementation checklist from zero to production-ready MVP.

## Source of truth

These documents are the project source of truth. If implementation changes behavior, architecture, data handling, UI rules, source integration, or acceptance criteria, the implementing agent must update the corresponding documentation in the same task before the task is considered complete.
