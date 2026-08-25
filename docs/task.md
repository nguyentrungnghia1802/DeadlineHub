# DeadlineHub — Full Implementation Task Plan

Complete tasks in order. A parent task can be checked only when every required child item and acceptance criterion is satisfied.

## Phase 0 — Repository and source-of-truth setup

### T000 — Inspect and initialize repository
- [x] Confirm repository root and existing files.
- [x] Preserve any valid existing work; do not overwrite blindly.
- [x] Ensure all project documentation files are present.
- [x] Read all docs and resolve obvious contradictions before implementation.
- [x] Add `.gitignore` suitable for Android Studio/Gradle/local secrets/signing files.
- [x] Record repository/bootstrap decisions in `16_ADR.md` if needed.
- [x] Run baseline Git status and document pre-existing uncommitted changes without destroying them.

**Acceptance:** Repository is safe to develop in; docs are readable and consistent; no private/generated files are intentionally tracked.

### T001 — Bootstrap Android project
- [x] Create Android application project using Kotlin.
- [x] Configure Jetpack Compose + Material 3.
- [x] Select current compile/target/min SDK values based on current official dependency requirements.
- [x] Record SDK decisions in ADR-009.
- [x] Configure Gradle/JDK versions consistently.
- [x] Add debug and release build types.
- [x] Set application ID placeholder/final value and document it.
- [x] Confirm debug app launches on emulator/device.
- [x] Add basic unit-test and instrumentation-test setup.

**Acceptance:** Clean checkout can build the debug APK and launch the empty app.

### T002 — Configure quality tooling
- [x] Choose and configure Kotlin formatting/static analysis approach.
- [x] Configure Android lint.
- [x] Add test commands to README/developer section.
- [x] Ensure build/test/lint commands run locally.
- [x] Do not suppress meaningful warnings merely to obtain green output.

**Acceptance:** Formatting/lint/test commands are deterministic and documented.

### T003 — Choose dependency injection approach
- [x] Evaluate Hilt vs minimal manual DI for MVP.
- [x] Select the simplest maintainable option.
- [x] Record decision in ADR-009.
- [x] Implement application-level dependency wiring.
- [x] Add a smoke test where practical.

**Acceptance:** Repositories/services can be injected without service-locator globals.

---

## Phase 1 — Core domain and persistence

### T010 — Implement core models
- [x] Implement `SourceType`.
- [x] Implement `NormalizedMessage`.
- [x] Implement `DetectionResult`.
- [x] Implement domain `CandidateMessage`.
- [x] Implement source status model.
- [x] Use `Instant`/stable time representation.
- [x] Add unit tests for model invariants/serialization if used.

**Acceptance:** Core models are Android-UI-independent and match architecture docs.

### T011 — Implement time abstraction
- [x] Introduce injectable `Clock`.
- [x] Provide production system clock.
- [x] Provide fake/test clock utilities.
- [x] Ensure retention logic never calls scattered system-now APIs directly.

**Acceptance:** Time-sensitive unit tests can run without sleeping.

### T012 — Configure Room database
- [x] Add Room dependencies.
- [x] Implement `CandidateMessageEntity`.
- [x] Implement source/sync state entities needed by MVP.
- [x] Add DAO queries for insert/upsert, dedup lookup, unexpired messages, grouped ordering, cleanup.
- [x] Add required indexes.
- [x] Implement entity/domain mappers.
- [x] Add in-memory Room tests.

**Acceptance:** DAO tests verify newest-first messages and source grouping foundations.

### T013 — Implement 72-hour retention
- [x] Centralize retention duration = 72 hours.
- [x] Set `expiresAt = capturedAt + retention` on persistence.
- [x] Implement expired-row deletion.
- [x] Recompute source freshness correctly after deleting newest rows.
- [x] Add exact-boundary tests with fake Clock.

**Acceptance:** No candidate older than the retention boundary remains after cleanup; source grouping remains correct.

### T014 — Implement repository layer
- [x] Define repository interface(s) in domain layer.
- [x] Implement Room-backed repository.
- [x] Expose reactive stream/Flow of source groups.
- [x] Sort source groups by `lastContentUpdateAt DESC`.
- [x] Sort messages within group newest-first.
- [x] Ensure empty source groups are excluded.
- [x] Add repository integration tests.

**Acceptance:** A newly inserted candidate from an older source moves that source to the top; a no-op sync cannot affect order.

---

## Phase 2 — Deadline detector

### T020 — Create detector configuration
- [x] Centralize threshold and signal weights.
- [x] Add stable detector version.
- [x] Define stable signal IDs.
- [x] Define strong acceptance-rule IDs.
- [x] Add configuration tests.

**Acceptance:** No detector magic weights are scattered across parser code.

### T021 — Implement text normalization
- [x] Unicode normalization.
- [x] Whitespace normalization.
- [x] Case normalization where safe.
- [x] Preserve digits/date punctuation/mentions/Japanese text.
- [x] Keep original raw text untouched.
- [x] Add Vietnamese/English/Japanese normalization fixtures.

**Acceptance:** Normalization is deterministic and does not remove deadline-relevant information.

### T022 — Implement temporal signal detection
- [x] Explicit numeric dates.
- [x] Common English month dates.
- [x] Japanese month/day patterns.
- [x] Explicit times: `13:00`, `13h`, `13h30`, AM/PM, `13時`.
- [x] Vietnamese relative date/week/day phrases.
- [x] English relative date/week/day phrases.
- [x] Japanese relative date/week/day phrases.
- [x] Add false-positive tests for numeric IDs/OTP-like strings.

**Acceptance:** Fixture suite recognizes supported temporal forms with stable signal IDs.

### T023 — Implement deadline/constraint signal detection
- [x] Vietnamese deadline/constraint dictionary/patterns.
- [x] English dictionary/patterns.
- [x] Japanese `締切`, `期限`, `まで`, `までに`, etc.
- [x] Strong rule detection for highly explicit deadline constructions.
- [x] Add tests for words used in non-deadline contexts.

**Acceptance:** Explicit deadline phrases are accepted reliably without requiring a canonical date parser.

### T024 — Implement action/request/assignment signals
- [x] Vietnamese action verbs.
- [x] English action verbs.
- [x] Japanese action verbs.
- [x] Request/imperative cues.
- [x] `@me`/`@all`/mention cue extraction where present.
- [x] Add mixed-language tests.

**Acceptance:** `@Huy mai trước 13h gửi slide nhé` and equivalent EN/JA fixtures score above threshold.

### T025 — Implement scoring and classifier
- [x] Combine signals deterministically.
- [x] Implement strong acceptance path.
- [x] Implement conservative noise penalties if needed.
- [x] Apply configured threshold.
- [x] Return score, matched signal IDs, rule ID, detector version.
- [x] Add threshold boundary tests.

**Acceptance:** Detector produces stable decisions for the regression corpus.

### T026 — Build regression corpus
- [x] Add at least 25 positive Vietnamese fixtures.
- [x] Add at least 20 negative Vietnamese fixtures.
- [x] Add at least 15 positive English fixtures.
- [x] Add at least 10 negative English fixtures.
- [x] Add at least 15 positive Japanese fixtures.
- [x] Add at least 10 negative Japanese fixtures.
- [x] Add at least 10 mixed-language/long-message fixtures.
- [x] Include date-only announcements, OTP-like numbers, meetings, quoted history, truncated text.
- [x] Make fixtures synthetic/anonymized.

**Acceptance:** Detector corpus is version-controlled and all expected decisions pass.

### T027 — Tune detector baseline
- [x] Measure fixture false negatives and false positives.
- [x] Prioritize reducing false negatives.
- [x] Tune centralized weights/threshold only with corpus evidence.
- [x] Document final baseline weights/threshold in detector doc.
- [x] Bump detector version if behavior changed from initial implementation.

**Acceptance:** No known positive regression fixture fails; negative noise is within agreed fixture expectations.

---

## Phase 3 — Notification ingestion core

### T030 — Implement source registry
- [x] Centralize supported notification sources.
- [x] Add package matcher supporting multiple IDs per source.
- [x] Keep display metadata separate from domain matching.
- [x] Add unit tests for known package mappings.
- [x] Add a safe UNKNOWN fallback.

**Acceptance:** UI/domain code does not contain scattered package-name checks.

### T031 — Add NotificationListenerService
- [x] Declare service correctly in manifest.
- [x] Implement listener connection state.
- [x] Filter unsupported packages immediately.
- [x] Ensure callback never performs heavy blocking work on main thread.
- [x] Add robust exception boundaries.
- [x] Do not cancel or modify source notifications.

**Acceptance:** Supported test notification events enter the ingestion pipeline without crashing the service.

### T032 — Implement generic notification extraction
- [x] Parse title/text.
- [x] Parse big text.
- [x] Parse text lines.
- [x] Parse MessagingStyle messages/persons.
- [x] Parse conversation title where available.
- [x] Preserve full available textual payload.
- [x] Handle missing/null extras.
- [x] Ignore count-only summary notifications.
- [x] Add synthetic fixture tests.

**Acceptance:** Standard, BigText, MessagingStyle, and summary fixtures behave as documented.

### T033 — Implement source-specific notification profiles
- [x] Zalo profile.
- [x] Messenger profile.
- [x] LINE profile.
- [x] Slack profile.
- [x] Webex profile.
- [x] Asana profile.
- [x] Only add source overrides where generic extraction is insufficient.
- [x] Document observed sanitized payload assumptions.

**Acceptance:** Each supported source maps notification fields into a reasonable `NormalizedMessage` using fixtures or validated device samples.

### T034 — Implement notification deduplication
- [x] Define stable fingerprint strategy.
- [x] Use notification key/external metadata when available.
- [x] Hash source + context + normalized body for fallback.
- [x] Prevent updated same notification from creating repeated identical cards.
- [x] Permit genuinely new messages in updated MessagingStyle notifications.
- [x] Keep identical cross-source messages separate.
- [x] Add regression tests.

**Acceptance:** Reposting/updating identical source notification does not create duplicate visible candidates.

### T035 — Connect notification pipeline to detector/repository
- [x] Normalize extracted messages.
- [x] Dedup pre-check.
- [x] Run detector.
- [x] Persist only accepted candidates.
- [x] Store matched signal metadata without raw debug structures.
- [x] Ensure rejected messages do not update source freshness.
- [x] Add integration tests.

**Acceptance:** Deadline-like supported notification appears in Room; negative fixture does not.

---

## Phase 4 — Permission onboarding and settings foundation

### T040 — Implement Notification Access status
- [x] Detect whether listener access is granted.
- [x] Add user-triggered navigation to Android notification access settings.
- [x] Refresh status on resume.
- [x] Explain privacy/coverage accurately.
- [x] Do not nag with automatic repeated settings launches.

**Acceptance:** User can grant/revoke access and app reflects current state safely.

### T041 — Implement Settings screen shell
- [x] Notification access status card.
- [x] Supported source list.
- [x] Local retention explanation (`72 hours`).
- [x] Gmail connection placeholder/state area.
- [x] Build/version info.
- [x] No task/calendar/reminder settings.

**Acceptance:** Settings contains only product-relevant controls/status.

---

## Phase 5 — Inbox UI

### T050 — Implement Inbox ViewModel/state
- [x] Subscribe to repository source-group Flow.
- [x] Model loading/empty/content/permission-banner states.
- [x] Keep source ordering from repository/domain contract.
- [x] Keep message expansion UI state independent from persistence.
- [x] Add ViewModel tests.

**Acceptance:** State updates immediately when repository emits a newly reordered group list.

### T051 — Implement source group header
- [x] Source icon.
- [x] Source name.
- [x] Small `Updated <localized date/time>` line directly below source identity.
- [x] Accessible content descriptions.
- [x] Use latest candidate timestamp, not last sync timestamp.
- [x] Add Compose UI test.

**Acceptance:** Header exactly reflects product ordering/update semantics.

### T052 — Implement candidate message card
- [x] Sender display with fallback when missing.
- [x] Conversation/group display when useful.
- [x] Message/capture timestamp.
- [x] Raw available message content.
- [x] Stable list item key.
- [x] Long content layout that does not break source list performance.

**Acceptance:** Card renders complete stored data fields without inventing missing source info.

### T053 — Implement `View more` / `Show less`
- [x] Choose exact collapsed line count and record in ADR-009.
- [x] Detect overflow.
- [x] Show `View more` only when overflow exists.
- [x] Expand to complete stored text.
- [x] Show `Show less` after expansion.
- [x] Add UI tests for short/long messages.

**Acceptance:** Long text can be fully viewed and collapsed without mutation or duplicate cards.

### T054 — Implement dynamic app ordering UI validation
- [x] Seed candidates for multiple sources.
- [x] Verify newest-source group first.
- [x] Insert new accepted candidate into older group and verify it moves to top.
- [x] Verify rejected message does not change order.
- [x] Verify expiry of newest source message recomputes order.

**Acceptance:** Behavior exactly matches FR-002.

### T055 — Implement empty and setup states
- [x] Empty message state.
- [x] Notification access missing banner/card.
- [x] Gmail disconnected does not block notification usage.
- [x] Ensure large font and dark theme remain readable.

**Acceptance:** App remains understandable with zero data and partial setup.

---

## Phase 6 — Gmail integration

### T060 — Create Google/Gmail configuration
- [x] Create/document Google Cloud project setup steps.
- [x] Enable Gmail API.
- [x] Configure Android OAuth client/package/SHA requirements using current official guidance.
- [x] Use `gmail.readonly` only.
- [x] Ensure no confidential client secret is committed/embedded.
- [x] Record selected current Android authorization approach in ADR-009.

**Acceptance:** Configuration is reproducible without secrets in Git.

### T061 — Implement Gmail authorization
- [x] Connect account action.
- [x] Request read-only Gmail scope.
- [x] Handle consent success/cancel/error.
- [x] Expose connected state safely.
- [x] Handle token expiration/reauthorization path.
- [x] Implement disconnect.
- [x] Unit/integration-test wrapper logic where possible.

**Acceptance:** Physical-device/account validation can authorize and disconnect without requesting write/send scope.

### T062 — Implement Gmail API client boundary
- [x] Abstract list/get operations behind interface.
- [x] Implement current supported API HTTP/client calls.
- [x] Support pagination.
- [x] Handle HTTP/API errors and rate limiting.
- [x] Prevent raw auth token logging.
- [x] Add mocked client tests.

**Acceptance:** Sync logic can be tested without real network/account.

### T063 — Implement Gmail MIME/body parser
- [x] Parse From/Date/Subject headers.
- [x] Decode text/plain body.
- [x] Traverse multipart MIME tree.
- [x] Fallback from HTML to sanitized readable text.
- [x] Preserve meaningful line breaks.
- [x] Do not download arbitrary attachments.
- [x] Add comprehensive MIME fixtures.

**Acceptance:** Representative plain, multipart, HTML-only, and malformed emails produce safe normalized text.

### T064 — Implement incremental Gmail sync
- [x] Decide initial first-sync lookback and record in ADR-009.
- [x] Define overlap window/query boundary.
- [x] List recent/new IDs.
- [x] Skip known processed message IDs/fingerprints.
- [x] Fetch details.
- [x] Normalize + detector + persist accepted candidates.
- [x] Update last successful sync only after successful run.
- [x] Do not delete candidates on sync failure.
- [x] Add sync boundary/pagination/retry tests.

**Acceptance:** Running sync twice over unchanged mailbox creates no duplicates.

### T065 — Add periodic Gmail sync
- [x] Add WorkManager dependency/current stable version.
- [x] Implement unique periodic work around 6-hour interval.
- [x] Require network connectivity.
- [x] Add typed retry behavior.
- [x] Avoid exact-time claims in UI/docs.
- [x] Add worker tests where supported.

**Acceptance:** Only one periodic Gmail sync job is scheduled and it survives app restarts per WorkManager semantics.

### T066 — Add manual Gmail sync
- [x] `Sync now` action in Settings.
- [x] Enqueue unique one-time work or safely reuse current sync.
- [x] Display running/last success/error state.
- [x] Ensure empty successful sync does not move Gmail source group.

**Acceptance:** User can request immediate Gmail check without creating duplicate workers/cards.

---

## Phase 7 — Cleanup, lifecycle, reliability

### T070 — Add periodic/opportunistic cleanup
- [x] Implement CleanupWorker or equivalent.
- [x] Schedule unique maintenance work.
- [x] Also run cheap cleanup opportunistically on app startup/resume if appropriate.
- [x] Add test that expired source groups disappear/reorder correctly.

**Acceptance:** 72-hour promise does not depend solely on the user reopening a specific screen.

### T071 — Process death/restart validation
- [x] Kill and restart app after stored candidates.
- [x] Verify Room data restores correctly.
- [x] Verify source ordering remains correct.
- [x] Verify Gmail/worker state is not duplicated.
- [x] Verify NotificationListener reconnect path is safe.

**Acceptance:** No crash/data corruption/duplicate scheduling after restart.

### T072 — Implement redacted structured logging
- [x] Create logging abstraction or disciplined logger helpers.
- [x] Redact message bodies/senders/tokens by default.
- [x] Add debug event IDs for source ingest/detector/sync failures.
- [x] Ensure release config contains no sensitive payload logs.
- [x] Add tests or static review for known log calls.

**Acceptance:** Common runtime logs cannot reveal raw private messages.

### T073 — Review Android backup behavior
- [x] Inspect current Android backup defaults.
- [x] Configure backup/data extraction rules to avoid unintended private message/token backup.
- [x] Document decision in security docs/ADR if necessary.

**Acceptance:** Backup behavior matches privacy claims.

---

## Phase 8 — Source-specific physical validation

> **BLOCKED_EXTERNAL (2026-08-26):** The repository has no signed-in Zalo, Messenger, LINE,
> Slack, Webex, or Asana installations and no owner-supplied Gmail OAuth test account. The
> emulator, synthetic fixtures, and mocked Gmail client cover project-owned behavior, but the
> device/account-only checks below stay unchecked until the manual runbook in
> `docs/project/17_REFERENCE_MATRIX.md` can be executed. No result is inferred. The exact
> owner-provided inputs are listed in that document's **Owner validation intake** section.

### T080 — Validate Zalo on physical device
- [ ] Grant Notification Access.
- [ ] Test direct/private notification.
- [ ] Test group configured for `@me` notification.
- [ ] Test group configured for `@all` notification.
- [ ] Capture sanitized payload shape for fixture.
- [ ] Verify deadline-like message appears.
- [ ] Verify obvious non-deadline does not appear.
- [ ] Verify updated/grouped notification does not duplicate.

**Acceptance:** Zalo path works under the user's intended notification configuration, with limitations documented.

### T081 — Validate Messenger on physical device
- [ ] Test representative notification.
- [ ] Add sanitized fixture.
- [ ] Verify sender/body mapping.
- [ ] Verify dedup.

**Acceptance:** Representative Messenger candidate ingestion works without source-specific crashes.

### T082 — Validate LINE on physical device
- [ ] Test representative notification.
- [ ] Add sanitized fixture.
- [ ] Verify sender/body mapping.
- [ ] Verify dedup.

**Acceptance:** Representative LINE candidate ingestion works.

### T083 — Validate Slack on physical device
- [ ] Test DM/channel notification available to device.
- [ ] Add sanitized fixture.
- [ ] Verify source and sender/context extraction.
- [ ] Verify dedup/group ordering.

**Acceptance:** Slack notification candidates work in MVP notification mode.

### T084 — Validate Webex on physical device
- [ ] Test room/direct notification.
- [ ] Add sanitized fixture.
- [ ] Verify source and sender/context extraction.
- [ ] Verify dedup/group ordering.

**Acceptance:** Webex notification candidates work in MVP notification mode.

### T085 — Validate Asana on physical device
- [ ] Test task/due-related notification.
- [ ] Add sanitized fixture.
- [ ] Verify useful body extraction.
- [ ] Verify dedup/group ordering.

**Acceptance:** Asana notification candidates work in MVP notification mode.

### T086 — Validate Gmail with real test account
- [ ] Connect test account.
- [ ] Sync known positive email.
- [ ] Sync known negative email.
- [ ] Verify sender/time/body display.
- [ ] Verify repeated sync dedup.
- [ ] Verify disconnect/reauthorization.

**Acceptance:** Gmail end-to-end path works without any write/send scope.

> If the agent environment lacks the required physical device/account, keep the affected checklist items unchecked and provide exact manual test steps. Never fabricate completion.

---

## Phase 9 — UX polish and accessibility

### T090 — Material 3 polish
- [x] Consistent spacing/typography.
- [x] System light/dark theme.
- [x] Source icons sized consistently.
- [x] No unnecessary dashboard elements.
- [x] Keep Inbox information-dense but readable.

**Acceptance:** UI matches `03_UX_UI_SPEC.md` without scope creep.

### T091 — Accessibility pass
- [x] TalkBack labels for interactive controls/icons.
- [x] Large font scale test.
- [x] Touch targets.
- [x] Contrast review.
- [x] Expansion control accessibility state.

**Acceptance:** Core Inbox/Settings flows are usable with accessibility services/font scaling.

### T092 — Performance pass
- [x] Test large but realistic 72-hour candidate set.
- [x] Verify LazyColumn stable keys.
- [x] Ensure long text expansion does not trigger pathological recomposition.
- [x] Profile obvious main-thread I/O.
- [x] Optimize only measured issues.

**Acceptance:** Scrolling and ingestion remain responsive on target physical device.

---

## Phase 10 — Security and release readiness

### T100 — Security review
- [x] Verify least-privilege permissions.
- [x] Verify Gmail scope is read-only.
- [x] Search repository for tokens/secrets/keystores/private messages.
- [x] Verify TLS validation is not weakened.
- [x] Verify no Accessibility/root/private API scraping.
- [x] Verify logging redaction.
- [x] Verify retention behavior.
- [x] Review dependencies for obvious known issues/outdated abandoned packages.

**Acceptance:** `11_SECURITY_PRIVACY.md` accurately describes implementation.

### T101 — Release build configuration
- [x] Configure signing instructions without committing secrets.
- [x] Build release APK.
- [x] Test R8/shrinking configuration if enabled.
- [x] Verify no debug tools/sensitive diagnostics in release.
- [x] Confirm versionName/versionCode.
- [x] Add a neutral adaptive launcher icon with a legacy fallback.

**Acceptance:** Signed/releasable build can be produced from documented steps.

### T102 — Final regression suite
- [x] Run unit tests.
- [x] Run detector regression corpus.
- [x] Run Room/integration tests.
- [x] Run Compose/instrumentation critical tests.
- [x] Run lint/static analysis.
- [x] Build debug APK.
- [x] Build release APK.
- [x] Fix all project-owned failures until green.

**Acceptance:** Required automated quality gates are green.

### T103 — Documentation reconciliation
- [x] Compare every source adapter behavior with docs.
- [x] Compare detector weights/version with docs.
- [x] Compare DB schema/retention with docs.
- [x] Compare Inbox ordering/UI with docs.
- [x] Compare Gmail auth/sync behavior with docs.
- [x] Update README run/build/setup instructions.
- [x] Remove stale TODO text that contradicts implementation.

**Acceptance:** Documentation is an accurate source of truth for the finished codebase.

### T104 — Final MVP acceptance
- [ ] Verify every required task above is complete or explicitly blocked only by external manual validation.
- [ ] Verify Zalo `@me/@all` intended workflow manually when device access exists.
- [x] Verify app group with latest candidate always rises to top.
- [x] Verify `Updated` time beneath app header is latest candidate content time.
- [x] Verify sender/app/time/raw message content are present when source supplies them.
- [x] Verify long-message `View more` works.
- [x] Verify 72-hour deletion.
- [x] Verify Gmail ~6-hour periodic setup + manual sync boundary.
- [x] Verify no backend dependency.
- [x] Verify no task/calendar/reminder functionality accidentally added.
- [x] Tag/version the MVP only after all verifiable criteria pass.

**Acceptance:** DeadlineHub MVP satisfies the PRD and all verifiable project-owned checks; device/account-only validation remains explicitly listed in T080–T086 and is not falsely marked complete.

> The project-owned final gate is green in local unit, lint, debug/release, and connected-emulator
> checks. T080–T086 are the only remaining unchecked items because they require owner-controlled
> source apps, notification payloads, or a Gmail OAuth account; see the runbook in
> `docs/project/17_REFERENCE_MATRIX.md`.
