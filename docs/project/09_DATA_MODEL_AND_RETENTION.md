# Data Model and Retention

## 1. Storage

Use Room over SQLite.

## 2. Core entity: CandidateMessageEntity

Recommended fields:

```text
id: Long / UUID
sourceType: String
sourcePackage: String?
externalMessageId: String?
notificationKey: String?
sender: String?
conversation: String?
messageTimestamp: Instant?
capturedAt: Instant
rawText: String
contentHash: String
deadlineScore: Int
detectorVersion: String
matchedSignalIds: serialized stable list
expiresAt: Instant
```

Do not store raw platform objects or opaque serialized Notification instances.

## 3. SourceStateEntity

```text
sourceType
isEnabled
lastContentUpdateAt
lastSuccessfulSyncAt
lastFailedSyncAt
lastErrorCode
```

`lastContentUpdateAt` may also be computed from candidates. If denormalized for performance, repository code must keep it consistent and recompute after expiry/deletion.

## 4. GmailSyncStateEntity

```text
accountId
authenticated
lastSuccessfulSyncAt
queryBoundary
```

Avoid persisting unnecessary profile data.

## 5. Ordering query

The repository should expose domain groups equivalent to:

```sql
SELECT sourceType, MAX(COALESCE(messageTimestamp, capturedAt)) AS lastContentUpdateAt
FROM candidate_messages
WHERE expiresAt > :now
GROUP BY sourceType
ORDER BY lastContentUpdateAt DESC;
```

Within each source group, messages should be newest first.

## 6. Retention

Default:

```text
expiresAt = capturedAt + 72 hours
```

Why use `capturedAt`:

- always available;
- avoids old email timestamps immediately expiring after first capture;
- precisely matches local data retention from time of collection.

Changing this decision requires an ADR.

## 7. Cleanup

Cleanup must run:

- as part of periodic maintenance work;
- at application startup/resume opportunistically;
- after schema migrations if needed.

Delete where `expiresAt <= now`.

Operation must be idempotent.

## 8. Database indexes

At minimum consider indexes for:

- `expiresAt`;
- `(sourceType, capturedAt)`;
- `contentHash`;
- `externalMessageId` where applicable.

Final index plan should be validated with query patterns.

## 9. Migrations

Never use destructive migration in production builds unless explicitly accepted in an ADR.

Every schema version bump requires a tested migration or a documented pre-release-only reset policy before first production release.
