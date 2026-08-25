# Architecture Decision Record

This file tracks decisions that materially affect implementation. New decisions should be appended, not silently rewritten, unless correcting an error before implementation begins.

---

## ADR-001 — Android native

**Status:** Accepted

**Decision:** Kotlin + Jetpack Compose.

**Reason:** Direct access to NotificationListenerService and modern Android platform APIs with minimal bridge complexity.

---

## ADR-002 — No project backend in MVP

**Status:** Accepted

**Decision:** All project-owned processing/storage remains on-device. External official APIs may be called directly using supported native authorization flows.

**Reason:** Product only collects short-lived candidate messages for one user/device. Backend adds privacy, operational, and cost complexity without core value.

---

## ADR-003 — 72-hour candidate retention

**Status:** Accepted

**Decision:** Candidate raw content expires 72 hours after local capture.

**Reason:** User only needs a short review window and wants minimal stored history.

---

## ADR-004 — Group Inbox by source and order by content freshness

**Status:** Accepted

**Decision:** Each source app is a separate group. Groups are ordered by newest accepted candidate, not by sync attempt.

**Reason:** User explicitly wants the app with new deadline-like content to rise to the top.

---

## ADR-005 — Notification-first for chat/work apps

**Status:** Accepted

**Decision:** Zalo, Messenger, LINE, Slack, Webex, and Asana use NotificationListenerService in MVP.

**Reason:** Simple, local, no backend, common pipeline. Accept limitation that only posted notification content is visible.

---

## ADR-006 — Gmail API for email

**Status:** Accepted

**Decision:** Gmail uses read-only Gmail API synchronization and fetches message details.

**Reason:** Email notification snippets may be insufficient; official API supports message listing and retrieval.

---

## ADR-007 — Deterministic deadline detector

**Status:** Accepted

**Decision:** Rule/date-time/action scoring for Vietnamese, English, and Japanese; no LLM in MVP.

**Reason:** Easier to test, private, cheap, deterministic, sufficient for "deadline-like" surfacing.

---

## ADR-008 — Candidate model, not Deadline model

**Status:** Accepted

**Decision:** Persist source messages that look like deadlines. Do not parse/store a canonical due date entity.

**Reason:** User manually manages actual deadlines elsewhere.

---

## ADR-009 — Bootstrap platform and dependency decisions

**Status:** Accepted

**Decision (2026-08-25):**

- `minSdk = 23`, matching the current AndroidX default and Room 2.8 minimum while retaining broad device coverage.
- `compileSdk = 37` and `targetSdk = 37` so current stable Compose/AndroidX artifacts can compile without pinning an obsolete platform contract.
- Android Gradle Plugin 9.3.2, Gradle 9.7.1, JDK 17 bytecode/toolchain baseline, and Kotlin 2.4.10 Compose compiler plugin.
- Compose BOM 2026.08.00, Room 2.8.4 with KSP 2.3.10, and WorkManager 2.11.2.
- Single Gradle `app` module and application ID `com.deadlinehub.app` (`.debug` suffix for debug builds).
- Minimal manual dependency injection through an application-owned `AppContainer`; Hilt is not justified for the current graph and would add code generation/annotation overhead.
- Room is wired through a `DatabaseFactory`, but no production placeholder table is created. T012 owns the first real schema, DAOs, and schema tests.
- WorkManager uses a custom `WorkerFactory`; concrete workers are added only by their ordered tasks.
- ktlint 1.8.0 via Gradle plugin 14.2.0 plus strict Android lint is the formatting/static-analysis stack.
- Candidate previews collapse to four lines; expansion is presentation-only and never mutates stored text.

**Reason:** These are current stable, mutually compatible versions verified against official release guidance. API 23 is the lowest level supported by the selected Room release. Manual DI keeps the MVP graph explicit and testable without introducing Hilt before it provides value.

**Open decisions owned by later tasks:**

- The concrete Google Android authorization client remains an owner-supplied build
  configuration; the app boundary is `GmailAuthorizationGateway` and the default build is
  explicitly unconfigured rather than embedding credentials.

---

## ADR-010 — Gmail sync boundary and lookback

**Status:** Accepted

**Decision (2026-08-26):** Gmail authorization is injected through
`GmailAuthorizationGateway` and requests `gmail.readonly` only. The first sync searches the
last 72 hours; subsequent queries overlap the last successful boundary by 10 minutes. The
sync cursor is advanced only after pagination, MIME parsing, detection, and persistence finish
successfully. The default repository build deliberately returns an explicit authentication
configuration error until a real OAuth client is provided outside Git.

**Reason:** The lookback matches the retention promise and the overlap prevents clock/order
edge misses, while the gateway keeps account credentials out of the project and preserves a
fully testable sync engine.
