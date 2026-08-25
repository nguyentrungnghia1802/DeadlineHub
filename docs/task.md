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
- [ ] Centralize threshold and signal weights.
- [ ] Add stable detector version.
- [ ] Define stable signal IDs.
- [ ] Define strong acceptance-rule IDs.
- [ ] Add configuration tests.

**Acceptance:** No detector magic weights are scattered across parser code.

### T021 — Implement text normalization
- [ ] Unicode normalization.
- [ ] Whitespace normalization.
- [ ] Case normalization where safe.
- [ ] Preserve digits/date punctuation/mentions/Japanese text.
- [ ] Keep original raw text untouched.
- [ ] Add Vietnamese/English/Japanese normalization fixtures.

**Acceptance:** Normalization is deterministic and does not remove deadline-relevant information.

### T022 — Implement temporal signal detection
- [ ] Explicit numeric dates.
- [ ] Common English month dates.
- [ ] Japanese month/day patterns.
- [ ] Explicit times: `13:00`, `13h`, `13h30`, AM/PM, `13時`.
- [ ] Vietnamese relative date/week/day phrases.
- [ ] English relative date/week/day phrases.
- [ ] Japanese relative date/week/day phrases.
- [ ] Add false-positive tests for numeric IDs/OTP-like strings.

**Acceptance:** Fixture suite recognizes supported temporal forms with stable signal IDs.

### T023 — Implement deadline/constraint signal detection
- [ ] Vietnamese deadline/constraint dictionary/patterns.
- [ ] English dictionary/patterns.
- [ ] Japanese `締切`, `期限`, `まで`, `までに`, etc.
- [ ] Strong rule detection for highly explicit deadline constructions.
- [ ] Add tests for words used in non-deadline contexts.

**Acceptance:** Explicit deadline phrases are accepted reliably without requiring a canonical date parser.

### T024 — Implement action/request/assignment signals
- [ ] Vietnamese action verbs.
- [ ] English action verbs.
- [ ] Japanese action verbs.
- [ ] Request/imperative cues.
- [ ] `@me`/`@all`/mention cue extraction where present.
- [ ] Add mixed-language tests.

**Acceptance:** `@Huy mai trước 13h gửi slide nhé` and equivalent EN/JA fixtures score above threshold.

### T025 — Implement scoring and classifier
- [ ] Combine signals deterministically.
- [ ] Implement strong acceptance path.
- [ ] Implement conservative noise penalties if needed.
- [ ] Apply configured threshold.
- [ ] Return score, matched signal IDs, rule ID, detector version.
- [ ] Add threshold boundary tests.

**Acceptance:** Detector produces stable decisions for the regression corpus.

### T026 — Build regression corpus
- [ ] Add at least 25 positive Vietnamese fixtures.
- [ ] Add at least 20 negative Vietnamese fixtures.
- [ ] Add at least 15 positive English fixtures.
- [ ] Add at least 10 negative English fixtures.
- [ ] Add at least 15 positive Japanese fixtures.
- [ ] Add at least 10 negative Japanese fixtures.
- [ ] Add at least 10 mixed-language/long-message fixtures.
- [ ] Include date-only announcements, OTP-like numbers, meetings, quoted history, truncated text.
- [ ] Make fixtures synthetic/anonymized.

**Acceptance:** Detector corpus is version-controlled and all expected decisions pass.

### T027 — Tune detector baseline
- [ ] Measure fixture false negatives and false positives.
- [ ] Prioritize reducing false negatives.
- [ ] Tune centralized weights/threshold only with corpus evidence.
- [ ] Document final baseline weights/threshold in detector doc.
- [ ] Bump detector version if behavior changed from initial implementation.

**Acceptance:** No known positive regression fixture fails; negative noise is within agreed fixture expectations.

---

## Phase 3 — Notification ingestion core

### T030 — Implement source registry
- [ ] Centralize supported notification sources.
- [ ] Add package matcher supporting multiple IDs per source.
- [ ] Keep display metadata separate from domain matching.
- [ ] Add unit tests for known package mappings.
- [ ] Add a safe UNKNOWN fallback.

**Acceptance:** UI/domain code does not contain scattered package-name checks.

### T031 — Add NotificationListenerService
- [ ] Declare service correctly in manifest.
- [ ] Implement listener connection state.
- [ ] Filter unsupported packages immediately.
- [ ] Ensure callback never performs heavy blocking work on main thread.
- [ ] Add robust exception boundaries.
- [ ] Do not cancel or modify source notifications.

**Acceptance:** Supported test notification events enter the ingestion pipeline without crashing the service.

### T032 — Implement generic notification extraction
- [ ] Parse title/text.
- [ ] Parse big text.
- [ ] Parse text lines.
- [ ] Parse MessagingStyle messages/persons.
- [ ] Parse conversation title where available.
- [ ] Preserve full available textual payload.
- [ ] Handle missing/null extras.
- [ ] Ignore count-only summary notifications.
- [ ] Add synthetic fixture tests.

**Acceptance:** Standard, BigText, MessagingStyle, and summary fixtures behave as documented.

### T033 — Implement source-specific notification profiles
- [ ] Zalo profile.
- [ ] Messenger profile.
- [ ] LINE profile.
- [ ] Slack profile.
- [ ] Webex profile.
- [ ] Asana profile.
- [ ] Only add source overrides where generic extraction is insufficient.
- [ ] Document observed sanitized payload assumptions.

**Acceptance:** Each supported source maps notification fields into a reasonable `NormalizedMessage` using fixtures or validated device samples.

### T034 — Implement notification deduplication
- [ ] Define stable fingerprint strategy.
- [ ] Use notification key/external metadata when available.
- [ ] Hash source + context + normalized body for fallback.
- [ ] Prevent updated same notification from creating repeated identical cards.
- [ ] Permit genuinely new messages in updated MessagingStyle notifications.
- [ ] Keep identical cross-source messages separate.
- [ ] Add regression tests.

**Acceptance:** Reposting/updating identical source notification does not create duplicate visible candidates.

### T035 — Connect notification pipeline to detector/repository
- [ ] Normalize extracted messages.
- [ ] Dedup pre-check.
- [ ] Run detector.
- [ ] Persist only accepted candidates.
- [ ] Store matched signal metadata without raw debug structures.
- [ ] Ensure rejected messages do not update source freshness.
- [ ] Add integration tests.

**Acceptance:** Deadline-like supported notification appears in Room; negative fixture does not.

---

## Phase 4 — Permission onboarding and settings foundation

### T040 — Implement Notification Access status
- [ ] Detect whether listener access is granted.
- [ ] Add user-triggered navigation to Android notification access settings.
- [ ] Refresh status on resume.
- [ ] Explain privacy/coverage accurately.
- [ ] Do not nag with automatic repeated settings launches.

**Acceptance:** User can grant/revoke access and app reflects current state safely.

### T041 — Implement Settings screen shell
- [ ] Notification access status card.
- [ ] Supported source list.
- [ ] Local retention explanation (`72 hours`).
- [ ] Gmail connection placeholder/state area.
- [ ] Build/version info.
- [ ] No task/calendar/reminder settings.

**Acceptance:** Settings contains only product-relevant controls/status.

---

## Phase 5 — Inbox UI

### T050 — Implement Inbox ViewModel/state
- [ ] Subscribe to repository source-group Flow.
- [ ] Model loading/empty/content/permission-banner states.
- [ ] Keep source ordering from repository/domain contract.
- [ ] Keep message expansion UI state independent from persistence.
- [ ] Add ViewModel tests.

**Acceptance:** State updates immediately when repository emits a newly reordered group list.

### T051 — Implement source group header
- [ ] Source icon.
- [ ] Source name.
- [ ] Small `Updated <localized date/time>` line directly below source identity.
- [ ] Accessible content descriptions.
- [ ] Use latest candidate timestamp, not last sync timestamp.
- [ ] Add Compose UI test.

**Acceptance:** Header exactly reflects product ordering/update semantics.

### T052 — Implement candidate message card
- [ ] Sender display with fallback when missing.
- [ ] Conversation/group display when useful.
- [ ] Message/capture timestamp.
- [ ] Raw available message content.
- [ ] Stable list item key.
- [ ] Long content layout that does not break source list performance.

**Acceptance:** Card renders complete stored data fields without inventing missing source info.

### T053 — Implement `View more` / `Show less`
- [ ] Choose exact collapsed line count and record in ADR-009.
- [ ] Detect overflow.
- [ ] Show `View more` only when overflow exists.
- [ ] Expand to complete stored text.
- [ ] Show `Show less` after expansion.
- [ ] Add UI tests for short/long messages.

**Acceptance:** Long text can be fully viewed and collapsed without mutation or duplicate cards.

### T054 — Implement dynamic app ordering UI validation
- [ ] Seed candidates for multiple sources.
- [ ] Verify newest-source group first.
- [ ] Insert new accepted candidate into older group and verify it moves to top.
- [ ] Verify rejected message does not change order.
- [ ] Verify expiry of newest source message recomputes order.

**Acceptance:** Behavior exactly matches FR-002.

### T055 — Implement empty and setup states
- [ ] Empty message state.
- [ ] Notification access missing banner/card.
- [ ] Gmail disconnected does not block notification usage.
- [ ] Ensure large font and dark theme remain readable.

**Acceptance:** App remains understandable with zero data and partial setup.

---

## Phase 6 — Gmail integration

### T060 — Create Google/Gmail configuration
- [ ] Create/document Google Cloud project setup steps.
- [ ] Enable Gmail API.
- [ ] Configure Android OAuth client/package/SHA requirements using current official guidance.
- [ ] Use `gmail.readonly` only.
- [ ] Ensure no confidential client secret is committed/embedded.
- [ ] Record selected current Android authorization approach in ADR-009.

**Acceptance:** Configuration is reproducible without secrets in Git.

### T061 — Implement Gmail authorization
- [ ] Connect account action.
- [ ] Request read-only Gmail scope.
- [ ] Handle consent success/cancel/error.
- [ ] Expose connected state safely.
- [ ] Handle token expiration/reauthorization path.
- [ ] Implement disconnect.
- [ ] Unit/integration-test wrapper logic where possible.

**Acceptance:** Physical-device/account validation can authorize and disconnect without requesting write/send scope.

### T062 — Implement Gmail API client boundary
- [ ] Abstract list/get operations behind interface.
- [ ] Implement current supported API HTTP/client calls.
- [ ] Support pagination.
- [ ] Handle HTTP/API errors and rate limiting.
- [ ] Prevent raw auth token logging.
- [ ] Add mocked client tests.

**Acceptance:** Sync logic can be tested without real network/account.

### T063 — Implement Gmail MIME/body parser
- [ ] Parse From/Date/Subject headers.
- [ ] Decode text/plain body.
- [ ] Traverse multipart MIME tree.
- [ ] Fallback from HTML to sanitized readable text.
- [ ] Preserve meaningful line breaks.
- [ ] Do not download arbitrary attachments.
- [ ] Add comprehensive MIME fixtures.

**Acceptance:** Representative plain, multipart, HTML-only, and malformed emails produce safe normalized text.

### T064 — Implement incremental Gmail sync
- [ ] Decide initial first-sync lookback and record in ADR-009.
- [ ] Define overlap window/query boundary.
- [ ] List recent/new IDs.
- [ ] Skip known processed message IDs/fingerprints.
- [ ] Fetch details.
- [ ] Normalize + detector + persist accepted candidates.
- [ ] Update last successful sync only after successful run.
- [ ] Do not delete candidates on sync failure.
- [ ] Add sync boundary/pagination/retry tests.

**Acceptance:** Running sync twice over unchanged mailbox creates no duplicates.

### T065 — Add periodic Gmail sync
- [ ] Add WorkManager dependency/current stable version.
- [ ] Implement unique periodic work around 6-hour interval.
- [ ] Require network connectivity.
- [ ] Add typed retry behavior.
- [ ] Avoid exact-time claims in UI/docs.
- [ ] Add worker tests where supported.

**Acceptance:** Only one periodic Gmail sync job is scheduled and it survives app restarts per WorkManager semantics.

### T066 — Add manual Gmail sync
- [ ] `Sync now` action in Settings.
- [ ] Enqueue unique one-time work or safely reuse current sync.
- [ ] Display running/last success/error state.
- [ ] Ensure empty successful sync does not move Gmail source group.

**Acceptance:** User can request immediate Gmail check without creating duplicate workers/cards.

---

## Phase 7 — Cleanup, lifecycle, reliability

### T070 — Add periodic/opportunistic cleanup
- [ ] Implement CleanupWorker or equivalent.
- [ ] Schedule unique maintenance work.
- [ ] Also run cheap cleanup opportunistically on app startup/resume if appropriate.
- [ ] Add test that expired source groups disappear/reorder correctly.

**Acceptance:** 72-hour promise does not depend solely on the user reopening a specific screen.

### T071 — Process death/restart validation
- [ ] Kill and restart app after stored candidates.
- [ ] Verify Room data restores correctly.
- [ ] Verify source ordering remains correct.
- [ ] Verify Gmail/worker state is not duplicated.
- [ ] Verify NotificationListener reconnect path is safe.

**Acceptance:** No crash/data corruption/duplicate scheduling after restart.

### T072 — Implement redacted structured logging
- [ ] Create logging abstraction or disciplined logger helpers.
- [ ] Redact message bodies/senders/tokens by default.
- [ ] Add debug event IDs for source ingest/detector/sync failures.
- [ ] Ensure release config contains no sensitive payload logs.
- [ ] Add tests or static review for known log calls.

**Acceptance:** Common runtime logs cannot reveal raw private messages.

### T073 — Review Android backup behavior
- [ ] Inspect current Android backup defaults.
- [ ] Configure backup/data extraction rules to avoid unintended private message/token backup.
- [ ] Document decision in security docs/ADR if necessary.

**Acceptance:** Backup behavior matches privacy claims.

---

## Phase 8 — Source-specific physical validation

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
- [ ] Consistent spacing/typography.
- [ ] System light/dark theme.
- [ ] Source icons sized consistently.
- [ ] No unnecessary dashboard elements.
- [ ] Keep Inbox information-dense but readable.

**Acceptance:** UI matches `03_UX_UI_SPEC.md` without scope creep.

### T091 — Accessibility pass
- [ ] TalkBack labels for interactive controls/icons.
- [ ] Large font scale test.
- [ ] Touch targets.
- [ ] Contrast review.
- [ ] Expansion control accessibility state.

**Acceptance:** Core Inbox/Settings flows are usable with accessibility services/font scaling.

### T092 — Performance pass
- [ ] Test large but realistic 72-hour candidate set.
- [ ] Verify LazyColumn stable keys.
- [ ] Ensure long text expansion does not trigger pathological recomposition.
- [ ] Profile obvious main-thread I/O.
- [ ] Optimize only measured issues.

**Acceptance:** Scrolling and ingestion remain responsive on target physical device.

---

## Phase 10 — Security and release readiness

### T100 — Security review
- [ ] Verify least-privilege permissions.
- [ ] Verify Gmail scope is read-only.
- [ ] Search repository for tokens/secrets/keystores/private messages.
- [ ] Verify TLS validation is not weakened.
- [ ] Verify no Accessibility/root/private API scraping.
- [ ] Verify logging redaction.
- [ ] Verify retention behavior.
- [ ] Review dependencies for obvious known issues/outdated abandoned packages.

**Acceptance:** `11_SECURITY_PRIVACY.md` accurately describes implementation.

### T101 — Release build configuration
- [ ] Configure signing instructions without committing secrets.
- [ ] Build release APK.
- [ ] Test R8/shrinking configuration if enabled.
- [ ] Verify no debug tools/sensitive diagnostics in release.
- [ ] Confirm versionName/versionCode.

**Acceptance:** Signed/releasable build can be produced from documented steps.

### T102 — Final regression suite
- [ ] Run unit tests.
- [ ] Run detector regression corpus.
- [ ] Run Room/integration tests.
- [ ] Run Compose/instrumentation critical tests.
- [ ] Run lint/static analysis.
- [ ] Build debug APK.
- [ ] Build release APK.
- [ ] Fix all project-owned failures until green.

**Acceptance:** Required automated quality gates are green.

### T103 — Documentation reconciliation
- [ ] Compare every source adapter behavior with docs.
- [ ] Compare detector weights/version with docs.
- [ ] Compare DB schema/retention with docs.
- [ ] Compare Inbox ordering/UI with docs.
- [ ] Compare Gmail auth/sync behavior with docs.
- [ ] Update README run/build/setup instructions.
- [ ] Remove stale TODO text that contradicts implementation.

**Acceptance:** Documentation is an accurate source of truth for the finished codebase.

### T104 — Final MVP acceptance
- [ ] Verify every required task above is complete or explicitly blocked only by external manual validation.
- [ ] Verify Zalo `@me/@all` intended workflow manually when device access exists.
- [ ] Verify app group with latest candidate always rises to top.
- [ ] Verify `Updated` time beneath app header is latest candidate content time.
- [ ] Verify sender/app/time/raw message content are present when source supplies them.
- [ ] Verify long-message `View more` works.
- [ ] Verify 72-hour deletion.
- [ ] Verify Gmail ~6-hour periodic setup + manual sync.
- [ ] Verify no backend dependency.
- [ ] Verify no task/calendar/reminder functionality accidentally added.
- [ ] Tag/version the MVP only after all verifiable criteria pass.

**Acceptance:** DeadlineHub MVP satisfies the PRD and all verifiable project-owned checks; any device/account-only validation still pending is explicitly listed and not falsely marked complete.
