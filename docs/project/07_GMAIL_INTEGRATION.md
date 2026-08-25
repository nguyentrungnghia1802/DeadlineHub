# Gmail Integration

## 1. Goal

Use Gmail API to obtain richer/full email content than a notification snippet can provide, while keeping the app backendless and read-only.

## 2. Authorization

Request the minimum Gmail scope required for reading message content:

`https://www.googleapis.com/auth/gmail.readonly`

Do not request compose/send/modify scopes in MVP.

Use the current supported Google Android authorization approach selected during implementation. Do not use deprecated APIs when a current supported API is available.

Do not embed a confidential server client secret in the APK.

## 3. Sync model

Maintain local sync state:

- connected account identifier;
- lastSuccessfulSyncAt;
- safe overlap window / last query boundary;
- IDs of recently processed Gmail messages as needed for dedup.

Periodic target: approximately every 6 hours using WorkManager.

Manual `Sync now` should enqueue unique one-time work and reuse the same synchronization logic.

## 4. Fetch algorithm

Recommended baseline:

1. Determine query boundary with a small overlap to handle clock/order edge cases.
2. Call `users.messages.list` for candidate IDs.
3. Page results as needed.
4. For each unprocessed ID, call `users.messages.get` to retrieve details.
5. Extract headers: From, Date, Subject.
6. Parse MIME tree for body content.
7. Normalize to plain readable text.
8. Build `NormalizedMessage`.
9. Deduplicate.
10. Run deadline detector.
11. Persist accepted candidates.
12. Update last successful sync only after a successful logical run.

## 5. MIME handling

Support:

- `text/plain`;
- multipart containers;
- `text/html` fallback converted to text;
- base64url decoding;
- quoted-printable or relevant transfer encodings when encountered through decoded API payload handling;
- empty bodies;
- messages with attachments but no relevant body.

Do not download arbitrary attachments in MVP.

## 6. Body normalization

- preserve meaningful line breaks;
- remove excessive whitespace;
- do not strip dates/times;
- optionally remove obvious repeated quoted reply history only if robustly tested; default MVP behavior may keep the full readable body to avoid false negatives.

## 7. Subject handling

Detector input may combine subject + body using a stable delimiter, while the UI should display the actual body and optionally subject separately if later required.

Do not overwrite body with subject.

## 8. Errors

Handle:

- expired/revoked authorization;
- network unavailable;
- rate limiting;
- malformed MIME;
- API partial failures.

A failed sync must not delete existing candidates or advance the sync boundary incorrectly.

## 9. Disconnect

Disconnect must clear local auth/account association and Gmail-specific sync metadata. Existing candidate messages may remain until their normal 72-hour expiry unless explicitly defined otherwise in a future product decision.
