# Deadline Detection Engine

## 1. Objective

Classify whether a message **looks sufficiently like a deadline-related message to be worth showing**.

The detector is not required to compute a final deadline date. The user will manually transfer the information elsewhere.

## 2. Design objective

Optimize for **high recall** while keeping obvious noise manageable.

False positive cost: user skips a card.
False negative cost: user misses a deadline.

Therefore the detector should err modestly toward inclusion.

## 3. MVP approach

Deterministic multilingual scoring:

1. normalize text;
2. detect temporal signals;
3. detect deadline/constraint signals;
4. detect action/request signals;
5. detect direct assignment/mention signals;
6. detect negative/noise patterns;
7. calculate score;
8. accept if threshold is met.

No LLM required.

## 4. Text normalization

Preserve original raw text for storage/UI.

Create a separate normalized form for detection:

- Unicode normalization;
- lowercase where language-safe;
- normalize common full-width punctuation;
- collapse repeated whitespace;
- retain `@mentions`, digits, `/`, `-`, `:`, Japanese characters;
- do not remove accents from Vietnamese raw matching unless using a secondary accent-insensitive variant.

## 5. Signal groups

### 5.1 Explicit date

Examples:

- `25/8`, `25/08/2026`, `25-08`;
- `August 25`, `25 Aug`;
- `8月25日`.

Suggested score: +3.

### 5.2 Explicit time

Examples:

- `13:00`, `13h`, `13h30`, `5pm`;
- `13時`, `13時30分`.

Suggested score: +2.

### 5.3 Relative temporal phrase

Vietnamese:

- hôm nay, mai, ngày mai, chiều mai, sáng mai;
- thứ hai...chủ nhật;
- tuần này, tuần sau, cuối tuần;
- trong 2 ngày, trong vòng 3 ngày.

English:

- today, tomorrow, tonight;
- Monday...Sunday;
- this week, next week, by end of week;
- within 2 days.

Japanese:

- 今日, 明日, 明後日;
- 月曜日...日曜日;
- 今週, 来週, 今週中;
- まで, までに.

Suggested score: +2.

### 5.4 Strong deadline/constraint cue

Vietnamese:

- deadline, hạn, hạn chót, trước, chậm nhất, đến hạn, nộp trước.

English:

- deadline, due, due by, before, by, no later than, submit by.

Japanese:

- 締切, 期限, まで, までに, 提出期限.

Suggested score: +4 to +6 depending on strength.

### 5.5 Action verbs

Vietnamese examples:

- gửi, nộp, hoàn thành, sửa, chuẩn bị, phản hồi, xác nhận, submit.

English:

- send, submit, finish, complete, revise, prepare, reply, confirm.

Japanese:

- 送る, 送って, 提出, 完了, 修正, 準備, 返信, 確認.

Suggested score: +2.

### 5.6 Request/imperative language

Examples:

- nhé, giúp, vui lòng, cần, phải;
- please, need to, must, can you;
- お願いします, してください, 必要.

Suggested score: +1 or +2.

### 5.7 Assignment/mention

Examples:

- `@Huy`, `@all`, direct name + action;
- direct recipient phrasing.

Suggested score: +1.

## 6. Strong acceptance rules

Before generic scoring, accept immediately (subject to duplicate/noise checks) when patterns strongly encode a deadline, for example:

- explicit deadline keyword + date/time;
- `までに` + action;
- `due by` + date/time;
- `chậm nhất` + temporal expression.

Record the matched rule ID.

## 7. Suggested baseline threshold

Initial baseline:

```text
score >= 5 => candidate
```

Threshold is a configuration constant, not scattered magic numbers.

Tune only against a versioned fixture corpus.

## 8. Negative/noise handling

Potential penalties should be conservative.

Examples:

- historical/quoted context clearly describing a past deadline;
- generic date-only announcements with no action;
- automated marketing messages;
- OTP/security codes;
- delivery status without an action request.

Do not over-penalize meeting/event messages because they may still contain actionable time constraints.

## 9. Multi-language mixed messages

A single message may mix Vietnamese/Japanese/English. Run signal matchers across all supported dictionaries and merge signal IDs.

## 10. Detector output

```text
DetectionResult
- accepted
- score
- matchedSignalIds[]
- strongRuleId?
- detectorVersion
```

Never persist raw regex internals.

## 11. Detector versioning

Use semantic/simple version string such as `rules-1.0.0`.

Changing thresholds/dictionaries in a way that materially changes decisions requires:

- fixture updates;
- regression tests;
- version bump;
- documentation update.

## 12. Required fixture categories

At minimum:

- Vietnamese explicit deadlines;
- Vietnamese relative deadlines;
- English explicit/relative deadlines;
- Japanese `まで/までに/締切/期限` cases;
- mixed-language work messages;
- date-only false positives;
- chat/noise false positives;
- long messages with one deadline sentence;
- quoted email threads;
- malformed/truncated notification snippets.

## 13. Example decisions

### Accept

`@Huy mai trước 13h gửi anh slide nhé.`

Signals: mention + relative date + constraint + explicit time + action + request.

### Accept

`Please submit the report by Friday.`

Signals: request + action + strong constraint + relative weekday.

### Accept

`明日の13時までに資料を修正してください。`

Signals: relative date + time + `までに` + action/request.

### Usually reject

`Công ty tổ chức picnic ngày 28/8.`

Signals: date only; no deadline/action constraint.

### Usually reject

`Mã xác thực của bạn là 250826.`

Signal-like digits must not be mistaken for a date without supporting structure/context.
