# Source Adapter Specification

## 1. Purpose

Every source must produce the same `NormalizedMessage` contract. The deadline detector must not contain source-specific Android/API parsing.

## 2. SourceAdapter interface concept

```kotlin
interface SourceAdapter {
    val sourceType: SourceType
    suspend fun ingest(input: SourceInput): List<NormalizedMessage>
}
```

Exact signatures may differ, but the separation must remain.

## 3. SourceType

MVP enum/sealed identifiers:

- ZALO
- MESSENGER
- LINE
- SLACK
- WEBEX
- ASANA
- GMAIL
- UNKNOWN

Unknown notifications are ignored by default unless development diagnostics are enabled.

## 4. Notification-backed adapter family

Notification-backed apps should share a common extractor and source-specific profile:

```text
NotificationEnvelope
    ↓
GenericNotificationExtractor
    ↓
SourceProfile(package matcher + parsing hints)
    ↓
NormalizedMessage
```

Do not copy/paste six independent notification parsers unless source behavior requires an override.

## 5. Package mapping

Package names can change by distribution/variant. Therefore:

- keep known package identifiers in a centralized source registry;
- support multiple package IDs per SourceType;
- never hard-code package IDs throughout UI/domain code;
- add fixture-based tests for each configured package;
- document any production package changes in this file.

## 6. Extractable notification fields

Attempt in priority order:

- package name;
- notification key/id/tag;
- post time;
- `EXTRA_TITLE`;
- `EXTRA_TEXT`;
- `EXTRA_BIG_TEXT`;
- `EXTRA_TEXT_LINES`;
- MessagingStyle messages when available;
- conversation title when available.

The extractor must tolerate missing fields and source-specific formatting.

## 7. Sender/conversation heuristics

Because notification layouts differ:

- prefer structured MessagingStyle sender/person data;
- otherwise use title/subtext/text based on source profile;
- never infer a sender if evidence is insufficient; nullable is better than wrong data;
- preserve the complete available body separately from parsed sender/conversation fields.

## 8. Gmail adapter

Gmail is an API-backed adapter in MVP.

It must:

- authenticate with read-only scope;
- query messages newer than the last successful cursor/time boundary;
- fetch message details before classification;
- decode MIME text safely;
- prefer text/plain when semantically complete;
- convert sanitized HTML to readable text when no usable text/plain body exists;
- never execute remote HTML/scripts;
- create stable external IDs from Gmail message IDs.

## 9. Future official API adapters

Potential future adapters:

- Slack Conversations API;
- Webex Messages API;
- Asana Tasks API.

They must implement the same normalized contract and dedup semantics.

## 10. Source status model

For settings/debugging only, maintain:

- enabled;
- permission/auth state;
- lastSuccessfulSyncAt;
- lastFailedSyncAt;
- lastErrorCode;
- lastContentUpdateAt.

Only `lastContentUpdateAt` affects Inbox source ordering.
