# Scope and Requirements

## 1. In-scope MVP modules

- Android application shell.
- Compose UI.
- Room local database.
- Notification access onboarding.
- Notification listener service.
- Source identification and normalization.
- Deadline-like detector.
- Candidate persistence.
- Home source grouping and dynamic ordering.
- Expand/collapse long messages.
- 72-hour cleanup.
- Gmail read-only integration.
- Periodic Gmail sync around every 6 hours.
- Manual Gmail refresh.
- Basic settings/status page.
- Tests and release build configuration.

## 2. Out of scope

- Custom backend.
- User registration/account system.
- Cross-device synchronization.
- Push notifications from a project server.
- Calendar integration.
- Reminder scheduling.
- Automatic task creation.
- LLM-based classification.
- OCR.
- Accessibility-service scraping of other apps.
- Root-only data extraction.
- Reverse engineering private chat databases.
- Automated source app interaction.
- Full historical import for Zalo/Messenger/LINE.

## 3. Source coverage expectations

### Notification sources

Coverage is event-based, not conversation-history-based. A source message can be captured only if the source app produces a notification Android exposes to the listener.

If the source application:

- suppresses a notification;
- truncates notification text;
- hides preview content;
- uses a work profile Android prevents the listener from observing;
- replaces several messages with a summary;

then DeadlineHub may not receive complete content. This is an expected platform limitation and must be documented in UI help text.

### Gmail

Gmail is treated as an API source because full message details can be fetched using authorized Gmail API calls.

## 4. App-specific source handling

| Source | MVP strategy | Full history? | Realtime? |
|---|---|---:|---:|
| Zalo | Notification listener | No | When notification is posted |
| Messenger | Notification listener | No | When notification is posted |
| LINE | Notification listener | No | When notification is posted |
| Slack | Notification listener | No in MVP | When notification is posted |
| Webex | Notification listener | No in MVP | When notification is posted |
| Asana | Notification listener | No in MVP | When notification is posted |
| Gmail | Gmail API | Incremental mail access within scope | Periodic/manual |

## 5. Priority order

1. Correct source capture.
2. Low false-negative deadline detection.
3. No duplicate cards.
4. Correct app-group ordering.
5. Privacy and retention.
6. Gmail full-content synchronization.
7. Polish.

## 6. Future-compatible extension points

The source adapter contract shall permit later adapters for:

- Slack Conversations API;
- Webex Messaging API;
- Asana Tasks API;
- other email providers;
- other notification apps.

Future adapters must not require changes to the detector or home UI domain contracts.
