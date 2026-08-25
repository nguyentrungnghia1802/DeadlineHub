# Edge Cases and Failure Modes

## 1. Notification limitations

### Muted or disabled notification

If the source app does not post a notification, DeadlineHub cannot capture that message through NotificationListenerService.

### Hidden preview

If Android/source settings hide message content, store nothing or only the available non-sensitive payload; do not infer missing content.

### Group summary

A source may replace several messages with one summary notification. Avoid creating fake messages from counts only.

### Notification edits

The same notification may be updated. Dedup/upsert logic must prevent repeated cards.

### Work profile

Device policy/work-profile behavior may prevent listener access. Surface a diagnostic status, do not bypass policy.

## 2. Message content edge cases

- Very long text.
- URLs containing dates.
- Numeric IDs that resemble dates.
- Japanese era/full-width digits if encountered.
- Emoji between time components.
- Multiple deadlines in one message.
- A quoted past deadline inside a new email.
- Forwarded email containing many historical dates.
- `Friday` with no action.
- `before meeting` without a date/time.
- `ASAP` with no explicit date.

The detector only decides whether to surface the message; it does not need to resolve a single canonical deadline.

## 3. Multiple deadlines

Store one message card, not one card per date. This product surfaces source messages, not normalized deadline entities.

## 4. Source ambiguity

If sender/conversation cannot be confidently parsed, leave fields empty rather than inventing them.

## 5. Duplicate cross-posts

Identical text posted separately in Zalo and Gmail should remain two cards because source/context differs.

## 6. Retention race

If cleanup runs while Inbox is open, UI should update via Room Flow without crashing or showing stale references.

## 7. Clock/timezone changes

Expiry uses absolute captured instant. UI formatting uses current device timezone.

## 8. Gmail backlog

On first connection, avoid unintentionally importing years of email. Define a first-sync lookback window during implementation (recommended small window such as 72 hours or a limited recent range) and record the final decision in `16_ADR.md`.

## 9. API rate/network issues

A Gmail sync error must not remove existing local candidates. Provide last sync/error status in Settings.

## 10. Unsupported source package version

If a source changes package/notification format, capture diagnostics without raw content and add sanitized fixture + parser update.
