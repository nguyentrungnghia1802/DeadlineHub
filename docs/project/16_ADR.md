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

## ADR-009 — Decisions to finalize during bootstrap

**Status:** Pending

Record final choices for:

- minimum SDK;
- target/compile SDK;
- dependency injection approach;
- Room/database library versions;
- Kotlin/Compose BOM versions;
- Gmail Android authorization client approach;
- initial Gmail first-sync lookback window;
- exact message preview line limit.
