# Testing Strategy

## 1. Testing pyramid

Prioritize fast unit tests for detector/normalization/dedup logic, then repository integration tests, then Compose/instrumentation tests and physical-device source tests.

## 2. Unit tests

### Detector

Must cover:

- Vietnamese patterns;
- English patterns;
- Japanese patterns;
- mixed-language content;
- date/time formats;
- strong deadline cues;
- action/request cues;
- false positives;
- threshold boundaries;
- detector version output.

### Normalizer

- Unicode normalization;
- whitespace;
- line breaks;
- empty text;
- large text;
- emoji;
- Japanese full-width punctuation.

### Dedup

- exact duplicates;
- same notification updated with extra text;
- same body from different source apps should remain separate;
- repeated Gmail fetch of same message ID;
- timestamps within dedup bucket.

### Retention

Use injected/fake Clock. Never sleep in tests.

- exactly before 72h => exists;
- at/after expiry boundary => deleted;
- source ordering recomputes correctly.

## 3. Notification parser fixtures

Create fixture builders representing:

- Standard notification;
- BigText;
- MessagingStyle single message;
- MessagingStyle multiple messages;
- grouped summary;
- missing title;
- truncated body;
- source-specific sample layouts.

Do not depend only on live apps for automated tests.

## 4. Gmail tests

Mock API/client boundary and test:

- pagination;
- duplicate IDs;
- MIME multipart;
- text/plain;
- HTML fallback;
- malformed body;
- auth failure;
- rate limit/retry classification;
- sync boundary not advanced on failed run.

## 5. Room tests

Use in-memory Room for DAO/repository tests:

- insert/query;
- grouping/order;
- source disappears when last message expires;
- migration tests after schema changes.

## 6. Compose tests

- source groups appear in expected order;
- `Updated` timestamp is correct source candidate timestamp;
- long message expands/collapses;
- app with new candidate moves to top;
- empty state;
- missing permission state;
- large font behavior where testable.

## 7. Physical device test matrix

At least one modern physical Android device before MVP completion.

Manual source checklist:

- Zalo private mention notification;
- Zalo group `@me`/`@all` notification;
- Messenger notification;
- LINE notification;
- Slack notification;
- Webex notification;
- Asana notification;
- Gmail OAuth and sync.

Record actual payload shapes in sanitized developer notes/fixtures without committing personal content.

The 2026-08-26 emulator gate completed 18 instrumentation tests on
`Medium_Phone_API_36.1`, covering the Compose shell, Settings navigation, source header
timestamp semantics, long-message expansion/collapse semantics (including 1.5x font scale),
a 120-message synthetic candidate set, Room persistence after a database reopen, and
application graph startup. The same run installed and launched the debug APK successfully;
the UI dump showed the notification-access setup state, 72-hour empty state, Inbox/Settings
navigation, and Gmail status card. Physical source-app and Gmail-account checks remain an
explicit owner gate in T080–T086.

## 8. Regression corpus

Maintain version-controlled files containing synthetic/anonymized deadline and non-deadline messages.

Any detector bug fix must add a regression fixture before or with the fix.

## 9. Definition of done for a task

A task is not done if:

- relevant tests fail;
- lint/build fails;
- the implementation contradicts docs;
- known errors introduced by the task remain unfixed;
- acceptance criteria are not demonstrated.
