# Source Capability Matrix and Official References

This document records verified platform assumptions. Re-check official documentation before implementing or upgrading integrations because external APIs and Android behavior change.

## 1. Android NotificationListenerService

Official reference:

https://developer.android.com/reference/android/service/notification/NotificationListenerService

Key verified behavior:

- Receives callbacks when new notifications are posted/removed or ranking changes.
- Requires a manifest-declared notification listener service and system-granted notification access.
- `StatusBarNotification` identifies the source package and carries the Notification object.
- Managed/work-profile and device-policy limitations can apply.

## 2. Android WorkManager

Official reference:

https://developer.android.com/reference/androidx/work/WorkManager

Release notes:

https://developer.android.com/jetpack/androidx/releases/work

Key verified behavior:

- Recommended for persistent/deferrable background work.
- Supports periodic and one-time work.
- Scheduled execution occurs after constraints are satisfied and is not an exact clock scheduler.
- Unique periodic work can prevent duplicate periodic jobs.

## 3. Gmail API

List messages:

https://developers.google.com/workspace/gmail/api/guides/list-messages

OAuth scopes:

https://developers.google.com/identity/protocols/oauth2/scopes

Key verified behavior:

- `messages.list` returns message IDs/thread IDs and supports query filters/pagination.
- Full message details require `messages.get`.
- `gmail.readonly` permits reading messages/settings without send/modify capability.

## 4. Slack (future API adapter)

Official `conversations.history`:

https://api.slack.com/methods/conversations.history

Key verified behavior:

- Fetches conversation history with scope requirements based on conversation type.
- Access depends on token type, scopes, and conversation membership/permissions.
- Rate limits apply and can change; re-check before implementation.

MVP does not depend on this API.

## 5. Webex (future API adapter)

Messaging docs:

https://developer.webex.com/messaging/docs/api/v1/messages

Webhook guide:

https://developer.webex.com/messaging/docs/api/guides/webhooks

MVP does not require a webhook because there is no backend. Notification ingestion is used first.

## 6. Asana (future API adapter)

Tasks API:

https://developers.asana.com/reference/tasks

MVP uses notification ingestion first. An official Tasks adapter can be added later if needed.

## 7. Zalo / Messenger / LINE

MVP intentionally does not depend on unofficial personal-chat scraping APIs.

Use Android notification ingestion only. Any future official API integration must be separately researched and documented before code changes.

## 8. Reference maintenance rule

When an external API/platform integration is modified:

1. verify current official documentation;
2. update this matrix;
3. record any new permission/scope/rate-limit assumptions;
4. add tests/fixtures;
5. update ADR if architecture materially changes.

## 9. Manual validation runbook and current evidence

The checked-in automated suite uses synthetic/anonymized payloads and the API emulator. A
real source-app/device validation must be performed by the owner because this environment has
no signed-in Zalo, Messenger, LINE, Slack, Webex, or Asana accounts and no Gmail OAuth test
account. For each source:

1. Install the debug APK and grant Notification Access explicitly in Android Settings.
2. Configure that source to show message previews (including Zalo `@me` and `@all` where
   applicable), then post one deadline-like and one ordinary message.
3. Confirm only the accepted message appears, the sender/conversation fields reflect the
   visible notification payload, and reposting/updating the same notification does not create
   a duplicate.
4. Revoke access, return to DeadlineHub, and confirm the non-blocking setup banner refreshes.
5. For Gmail, configure the owner-supplied OAuth gateway, connect a test account with
   `gmail.readonly`, sync a known positive/negative message, repeat `Sync now`, and disconnect.

Until those accounts and source apps are supplied, T080–T086 remain intentionally unchecked;
no physical or account result is inferred from the emulator/unit-test evidence.
