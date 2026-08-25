# Security and Privacy

## 1. Threat model summary

The app processes private communications. The main risks are:

- over-collection;
- leaking raw text through logs/crash reports;
- insecure token storage;
- unintended network transmission;
- retaining content longer than promised;
- overly broad OAuth scopes;
- malicious notification payloads causing crashes or UI injection-like issues.

## 2. Privacy rules

- No custom backend in MVP.
- Do not upload raw messages to analytics/crash services.
- Do not use an LLM/cloud classifier in MVP.
- Retain candidate content for at most 72 hours.
- Ignore unsupported app notifications.
- Do not collect attachments.
- Do not scrape source app databases or screens.

## 3. Gmail authorization

- Request `gmail.readonly` only.
- Never request send/compose/modify scope.
- Use supported Android OAuth/authorization flow.
- Do not place confidential client secrets in source code or APK.
- Store sensitive tokens through platform-supported secure mechanisms/library behavior; never plain SharedPreferences.

## 4. Database protection

MVP may rely on Android app sandbox. If encryption-at-rest is introduced, choose a maintained library and document key lifecycle.

Do not invent custom cryptography.

## 5. Logging

Release:

- no raw message bodies;
- no email addresses unless redacted;
- no sender names;
- no OAuth tokens;
- no full notification extras dump.

Debug:

- same defaults;
- explicit temporary sensitive diagnostics only during development and never committed enabled.

The checked-in `AndroidRedactedLogger` hashes diagnostic values and replaces throwable details
with their class name. Notification and Gmail worker failures therefore retain event IDs for
debugging without logging message bodies, sender addresses, response bodies, or bearer tokens.

## 6. Export/backup

Do not implement message export or cloud backup in MVP.

Review Android backup behavior so private database/token material is not unintentionally exported. Configure backup rules appropriately.

The manifest disables backup and both legacy/cloud backup rule files exclude the application
root for cloud backup and device transfer. This keeps the Room database and any future
credential material out of automatic export; candidate expiry remains an independent 72-hour
local retention guarantee.

## 7. Network security

- HTTPS only for Google APIs.
- Do not bypass TLS validation.
- Do not install permissive trust managers.

The Gmail HTTP adapter uses `https://gmail.googleapis.com` with the platform URL connection,
sets only the bearer authorization header, and maps auth/network/rate-limit failures without
including tokens or response bodies in logs.

## 8. Dependency security

- pin/track dependency versions;
- avoid abandoned libraries;
- run dependency/security checks in CI where feasible;
- document any critical vulnerability remediation.

## 9. Permission transparency

Onboarding must explain Notification Access clearly and accurately:

- DeadlineHub can see notifications from apps while access is granted;
- it filters supported source packages;
- notification-derived content may be incomplete;
- access can be revoked in Android settings.
