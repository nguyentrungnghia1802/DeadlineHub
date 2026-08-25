# Sync and Scheduling

## 1. Two ingestion modes

### Event-driven

Notification-backed sources are handled when Android posts notifications.

Sources:

- Zalo;
- Messenger;
- LINE;
- Slack;
- Webex;
- Asana.

### Periodic/manual

Gmail is checked using API synchronization.

## 2. Periodic interval

Default target: **6 hours**.

Use WorkManager periodic work. Treat the interval as approximate/deferrable rather than an exact wall-clock schedule.

Do not claim exact 00:00/06:00/12:00/18:00 execution.

## 3. Unique work

Use unique WorkManager names so only one periodic Gmail sync and one maintenance cleanup chain are active.

Manual refresh should not create unbounded duplicate work.

## 4. Constraints

Gmail sync should require network connectivity.

Do not require charging unless real-world battery measurements justify it.

The implementation registers unique `gmail-periodic-sync` work at approximately six-hour
intervals with a connected-network constraint and unique `gmail-manual-sync` work for the
Settings action. WorkManager's normal deferrable semantics apply; the UI makes no exact-time
claim. A separate unique `retention-cleanup` periodic worker runs daily, and app resume also
enqueues a deduplicated opportunistic cleanup.

## 5. Worker responsibilities

### GmailSyncWorker

- validate auth;
- fetch incremental messages;
- classify/store candidates;
- update sync state;
- return retry/failure/success appropriately.

### CleanupWorker

- delete expired candidates;
- recompute affected source update state if denormalized;
- keep operation idempotent.

These may be separate workers for clarity.

## 6. Manual sync

Settings `Sync now`:

- enqueues unique one-time Gmail sync;
- exposes running/completed/error state;
- does not block UI;
- does not change source ordering unless a new candidate is stored.

## 7. Retry

Use WorkManager backoff for transient network/API failures.

Do not retry authentication errors indefinitely; mark Gmail as requiring reauthorization.

## 8. Clock handling

Store timestamps as `Instant`/epoch-based UTC values. Format in device locale/timezone in UI.

Detector may inspect local language date expressions, but the MVP does not need to resolve them into final deadline timestamps.
