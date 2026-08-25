# UX/UI Specification

## 1. Navigation

MVP uses two top-level destinations:

1. **Inbox**
2. **Settings**

Avoid unnecessary tabs and nested navigation.

## 2. Inbox structure

The Inbox is a vertically scrolling list of **source app sections**.

Example:

```text
DeadlineHub

[Zalo icon] Zalo
Updated 25/08/2026 22:10

  Nguyễn Văn A · Project Group
  25/08 22:09
  @Huy mai trước 13h gửi anh bản slide...
  View more

  Yamada · Internship
  25/08 20:34
  ...

[ Gmail icon ] Gmail
Updated 25/08/2026 18:02

  HR Department
  25/08 18:01
  Please submit the document by...
```

## 3. Source ordering

Use the newest accepted candidate timestamp:

```text
ORDER BY source.lastContentUpdateAt DESC
```

Important rules:

- A source with a newly accepted candidate moves to the top.
- A background sync that finds nothing does not alter ordering.
- A rejected/non-deadline message does not alter ordering.
- Deleting the newest candidate due to expiry recomputes the group's `lastContentUpdateAt` from the newest remaining candidate.
- If a group has zero candidates after cleanup, remove it from Inbox.

## 4. Source header

Header hierarchy:

- icon: 32–40dp visual target;
- app name: primary typography;
- `Updated …`: smaller secondary typography directly beneath app name;
- optional message count may be added only if it does not clutter the design.

Do not put `lastSyncAt` in the main header. This header communicates **latest useful captured content**, not technical sync health.

## 5. Candidate card

### Required visual fields

- Sender: first line, emphasized.
- Conversation/group: secondary inline/second line when available.
- Message timestamp: small secondary text.
- Message body: selectable if practical, but selection is not required for MVP.

### Long-message behavior

Default collapsed state:

- use a line limit chosen during implementation (recommended 4 lines);
- apply ellipsis;
- show `View more` only when the text actually overflows;
- after expansion show complete stored content and `Show less`.

Expansion is UI state and does not alter persistence.

## 6. Empty state

If there are no candidates:

```text
No deadline-like messages in the last 72 hours.
DeadlineHub will collect new messages from enabled sources.
```

Show setup action if Notification Access is disabled.

## 7. Permission state

If Notification Access is missing, show a non-blocking but prominent setup card at the top of Inbox.

Do not repeatedly open system settings automatically.

## 8. Gmail state

Settings shows:

- `Not connected` + Connect;
- `Connected as <account>` if available;
- Last successful sync time;
- `Sync now` action;
- Disconnect action.

## 9. Theme and accessibility

- Material 3.
- Follow system theme by default.
- Do not encode source state using color alone.
- Support TalkBack descriptions for app icons and buttons.
- Long content must remain readable at large font scales.

## 10. UI exclusions

Do not add:

- dashboard charts;
- task checkboxes;
- deadline editing;
- calendar controls;
- reminder configuration;
- AI chat;
- source-specific complex pages unless required by future scope.
