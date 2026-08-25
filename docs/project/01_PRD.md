# Product Requirements Document

## 1. Goal

Build a simple Android app that surfaces messages likely to contain deadlines from multiple source applications and groups results by app.

## 2. Target platform

- Android native.
- Kotlin.
- Jetpack Compose.
- Minimum SDK must be selected during bootstrap after checking current dependency requirements; document the chosen value in `16_ADR.md`.

## 3. Core functional requirements

### FR-001 Source grouping

The home screen shall render one group per source app that currently has at least one unexpired candidate.

### FR-002 Dynamic ordering

Source groups shall be sorted by `lastContentUpdateAt DESC`.

When a new candidate is accepted for a source, that source shall move to the top on the next observable UI state update.

A sync attempt with zero accepted candidates must **not** move the source to the top.

### FR-003 Source header

Every source group shall display:

- official/approved local app icon asset or a neutral project-owned icon if trademark usage is unsuitable;
- source display name;
- small secondary text: `Updated <localized date/time>` based on the newest accepted candidate for that source.

### FR-004 Message card

Every candidate card shall display:

- sender name when available;
- conversation/group name when available and not redundant;
- source message timestamp when available, otherwise captured timestamp;
- raw message content;
- collapsed preview for long content;
- `View more` / `Show less` for expandable content.

### FR-005 Full-content guarantee wording

For Gmail/API adapters, full content should be fetched when permitted and technically available.

For notification-based adapters, "full content" means the full text exposed by the Android notification payload. The app must not fabricate or scrape missing text.

### FR-006 Deadline-like detection

Every ingested message shall be evaluated by the deterministic detection engine defined in `08_DEADLINE_DETECTION_ENGINE.md`.

Only messages that meet the configured candidate threshold shall be persisted as visible candidates.

### FR-007 Supported languages

MVP detection dictionaries and tests shall support:

- Vietnamese;
- English;
- Japanese.

### FR-008 Retention

Candidate message content shall expire after 72 hours from `capturedAt`, unless a future ADR changes the retention anchor.

Expired records must be deleted locally.

### FR-009 Notification sources

MVP shall support notification ingestion for:

- Zalo;
- Messenger;
- LINE;
- Slack;
- Webex;
- Asana.

### FR-010 Gmail

MVP shall support Gmail read-only authorization and incremental checking of new messages.

Default periodic Gmail sync target: approximately every 6 hours, subject to Android background scheduling behavior.

### FR-011 Manual refresh

The user shall be able to trigger a manual refresh of polling adapters such as Gmail.

Notification adapters do not need manual backfill.

### FR-012 Deduplication

Repeated updates of the same Android notification or repeated API responses must not create duplicate visible cards for the same logical message.

### FR-013 Settings

A minimal settings screen shall provide:

- notification access status and shortcut to Android settings;
- Gmail connect/disconnect state;
- enable/disable source filtering where practical;
- retention explanation;
- detector diagnostic mode for development builds only.

## 4. Non-functional requirements

### NFR-001 Privacy

No custom backend in MVP. No source message content shall be sent to a project-controlled server.

### NFR-002 Performance

Notification processing must return quickly and move parsing/database work off the main thread.

### NFR-003 Battery

Do not poll notification sources. Use Android callbacks. Use WorkManager for deferrable periodic API synchronization.

### NFR-004 Reliability

All ingestion paths and cleanup operations must be idempotent.

### NFR-005 Observability

Debug builds should expose structured local logs with redacted content by default. Release builds must not log raw message bodies.

### NFR-006 Accessibility

UI must support dynamic font scaling, TalkBack labels, sufficient touch targets, and dark/light theme behavior.

## 5. MVP acceptance criteria

The MVP is complete only when all of the following are true:

- A Zalo notification containing deadline-like text creates a candidate card.
- A non-deadline Zalo notification in the negative fixture set does not create a card.
- A newly accepted Zalo candidate moves Zalo above older app groups.
- Each app header shows source name and latest candidate timestamp.
- Long message UI can expand/collapse without data loss.
- Notification duplicates do not create duplicate cards.
- Gmail authorization succeeds on a physical test device using the configured OAuth project.
- Gmail sync fetches new mail and retrieves message details before classification.
- Stored candidates older than 72 hours are deleted.
- App survives process death/restart without corrupting state.
- All critical unit and instrumentation tests pass.
- Documentation matches actual behavior.
