# Notification Ingestion

## 1. Android mechanism

Use `NotificationListenerService` to receive callbacks when supported application notifications are posted.

The service must be declared with Android's notification listener binding permission and appropriate service intent filter.

## 2. Permission onboarding

The app cannot silently grant notification access.

UX sequence:

1. Explain what is read and why.
2. Explain that only selected supported source packages are processed.
3. Open Android Notification Access settings on explicit user action.
4. Re-check access when returning to the app.

## 3. Filter early

Before expensive work:

1. Read source package name.
2. Map to supported `SourceType`.
3. Ignore unsupported packages.
4. Ignore known non-message notification categories when identifiable.
5. Extract candidate textual content.
6. If no useful text exists, stop.

## 4. Notification styles

Support common payload patterns:

- standard title/text;
- BigTextStyle;
- InboxStyle/text lines;
- MessagingStyle;
- grouped summary notifications.

MessagingStyle may contain multiple message entries. Convert each new logical message to its own `NormalizedMessage` when stable differentiation is possible.

## 5. Notification updates

Many chat apps update the same notification as messages arrive. Treat `onNotificationPosted` as an upsert-like event, not proof of a new logical message.

Dedup strategy is mandatory before persistence.

## 6. Summary notifications

If a payload is clearly a summary such as "5 new messages" with no actual text:

- do not classify as a deadline;
- do not create a candidate;
- optionally record redacted diagnostic metadata in debug builds.

If text lines contain distinct message snippets, extract them cautiously and deduplicate.

## 7. Truncation

Notification text may be truncated by the source app or Android presentation.

Rules:

- store exactly what is available;
- never append invented missing text;
- UI may label the source as notification-derived in details/help;
- `View more` displays the full stored notification payload, not inaccessible chat history.

## 8. Timing

Use source message timestamp when structured payload provides it. Otherwise use notification post time. Always store `capturedAt` separately.

## 9. Privacy logging

Release logs must never include title/text/body/sender names.

Debug logs should use message IDs/hashes and signal identifiers unless a developer explicitly opts into local sensitive diagnostics.

## 10. Platform limitations

Notification listeners can be limited by Android/device policy, low-RAM legacy devices, managed/work profiles, source app settings, and hidden notification previews. These are expected limitations and should be handled gracefully rather than bypassed with Accessibility scraping.

## 11. Implemented MVP boundary

`DeadlineHubNotificationListenerService` performs only package filtering and lightweight
payload extraction on the callback path. The normalized pipeline runs in a supervised
background scope, catches source failures, and never cancels or edits the originating
notification. `NotificationAccessHelper` is the single permission/status boundary used by
Inbox and Settings; both screens refresh it when the activity resumes. Release logging is
redacted and does not include notification body, sender, or extras.
