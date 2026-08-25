# Product Overview

## 1. Product name

Working name: **DeadlineHub**.

The name is a working codename and may be changed before release without changing architectural identifiers until a dedicated rename task is executed.

## 2. Problem

Important deadline-like information is scattered across Zalo, Messenger, LINE, Slack, Webex, Asana, and Gmail. The user does not want a second task manager. The user only needs a compact place that surfaces messages likely to contain due dates, time constraints, submission requests, or similar deadline signals.

## 3. Product statement

> DeadlineHub collects likely deadline-related messages from selected sources, preserves the source context, and shows them grouped by app so the user can manually act on them elsewhere.

## 4. Non-goals

DeadlineHub does **not**:

- create calendar events;
- create tasks automatically;
- notify the sender;
- reply to messages;
- modify source applications;
- archive all conversations;
- provide a universal chat client;
- require a proprietary cloud account;
- keep message history indefinitely;
- claim full synchronization when only notification content is available.

## 5. Product principles

### 5.1 Local first

Message content and classification results are stored locally on the device. No custom backend is required in MVP.

### 5.2 Minimal collection

Collect only fields needed to display and classify a candidate message.

### 5.3 Short retention

Raw captured content expires after 72 hours. Cleanup is automatic and idempotent.

### 5.4 Favor recall over precision

Missing a real deadline is worse than showing a small number of false positives. Thresholds should therefore be conservative enough to surface ambiguous but plausible deadline messages.

### 5.5 Source honesty

For notification-based sources, the app must clearly treat notification text as the available message payload; it must not imply it has read the full conversation if Android did not expose it.

### 5.6 Deterministic first

Use rule-based date/time/deadline detection first. AI/LLM use is explicitly out of MVP unless a future ADR changes this decision.

## 6. Primary user flow

1. User grants notification access.
2. User optionally connects Gmail with read-only scope.
3. New supported notifications arrive or Gmail sync runs.
4. Raw content is normalized.
5. Deadline detector scores the content.
6. Messages meeting threshold are stored.
7. Home screen groups stored messages by source app.
8. App group with newest accepted message appears first.
9. User reads the message and manually transfers the deadline elsewhere.
10. Stored content expires automatically after 72 hours.

## 7. Key vocabulary

- **Source**: Zalo, Messenger, LINE, Slack, Webex, Asana, Gmail.
- **Raw message**: the exact textual payload available from the source adapter.
- **Candidate**: a message that passes the deadline-like detection threshold.
- **App group**: all visible candidates from one source application.
- **Last content update**: timestamp of the newest candidate captured for a source; this drives source ordering.
- **Last sync**: timestamp when an adapter last checked a remote API; this does **not** drive the main source ordering.
- **Preview**: UI-only collapsed rendering of raw message content. Preview generation must not mutate the stored raw message.
