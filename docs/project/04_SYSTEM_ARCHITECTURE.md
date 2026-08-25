# System Architecture

## 1. Architectural style

Use a small modular Android architecture with explicit source boundaries and domain logic independent from Android notification/API payloads.

Recommended layers:

```text
UI (Compose)
    ↓
ViewModel / presentation state
    ↓
Use cases / domain services
    ↓
Repository interfaces
    ↓
Data layer
    ├── Room
    ├── Notification source adapters
    └── Gmail API adapter
```

## 2. Main modules/packages

A single Gradle app module is acceptable for MVP if package boundaries are enforced. Multi-module Gradle structure is optional and should not be introduced unless complexity justifies it.

Recommended package tree:

```text
app/
  core/
    model/
    time/
    logging/
  domain/
    detector/
    repository/
    usecase/
  data/
    db/
    repository/
    source/
      notification/
      gmail/
  feature/
    inbox/
    settings/
    onboarding/
  worker/
```

## 3. Core data flow

```text
External source event
    ↓
SourceAdapter
    ↓
NormalizedMessage
    ↓
Dedup pre-check
    ↓
DeadlineDetector
    ↓
Candidate decision
    ↓
CandidateRepository
    ↓
Room
    ↓
Flow<List<AppGroup>>
    ↓
Compose Inbox
```

## 4. Domain contracts

### NormalizedMessage

Must be source-agnostic and contain enough information for classification and UI:

- sourceType;
- sourcePackage/sourceExternalId when available;
- externalMessageId when available;
- sender;
- conversation;
- sentAt nullable;
- capturedAt;
- rawText;
- payloadFingerprint;
- metadata map limited to non-sensitive technical fields.

### DetectionResult

- accepted: Boolean;
- score: Int;
- matchedSignals: stable identifiers, not raw regex objects;
- detectorVersion: String.

### CandidateMessage

Persist only after acceptance. Include normalized display fields, hash/fingerprint, score, timestamps, and expiry timestamp.

## 5. Concurrency

- Notification callback should extract payload quickly.
- Dispatch normalization/classification/persistence using coroutines on an appropriate dispatcher.
- Database operations must never block the main thread.
- Use structured concurrency and lifecycle-safe scopes.

## 6. Error handling

Source adapters return typed failures:

- PermissionMissing;
- AuthenticationRequired;
- RateLimited;
- NetworkUnavailable;
- ParseFailure;
- UnsupportedPayload;
- Unknown.

Notification ingestion failures should be logged locally in redacted form and must not crash the listener service.

## 7. Dependency injection

Use Hilt or a minimal manual DI approach. Choose one during project bootstrap and record the choice in `16_ADR.md`.

Do not introduce a service locator.

## 8. No backend boundary

MVP architecture contains no project-owned server. OAuth flows must use supported public/native application patterns. Do not embed client secrets that are intended to remain confidential.
