package com.deadlinehub.app.domain.detector

/**
 * Detects temporal signals (dates, times, relative days) and temporal noise from normalized text.
 */
object TemporalSignalDetector {
    fun detectSignals(normalizedText: String): Set<String> {
        val signals = mutableSetOf<String>()

        // 1. Explicit Numeric Dates (e.g. 25/8, 25/08/2026, 25-08-2026, 2026/08/25)
        if (NUMERIC_DATE_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_DATE_NUMERIC)
        }

        // 2. English Month Dates (e.g. August 25, 25 Aug, Aug 25th)
        if (EN_MONTH_DATE_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_DATE_EN_MONTH)
        }

        // 3. Japanese Dates (e.g. 8月25日)
        if (JA_DATE_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_DATE_JA)
        }

        // 4. Explicit Times (General / VN / EN: 13:00, 5pm, 13h, 13h30, 8h tối)
        if (EXPLICIT_TIME_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_TIME_EXPLICIT)
        }

        // 5. Japanese Explicit Times (e.g. 13時, 13時30分)
        if (JA_TIME_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_TIME_JA)
        }

        // 6. Relative Temporal Phrases (Vietnamese)
        if (VN_RELATIVE_TIME_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REL_TIME_VN)
        }

        // 7. Relative Temporal Phrases (English)
        if (EN_RELATIVE_TIME_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REL_TIME_EN)
        }

        // 8. Relative Temporal Phrases (Japanese)
        if (JA_RELATIVE_TIME_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REL_TIME_JA)
        }

        // 9. Noise: OTP / verification codes
        if (OTP_NOISE_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_NOISE_OTP)
        }

        return signals
    }

    private val NUMERIC_DATE_REGEX =
        (
            "(?U)(?:\\b\\d{1,2}[/-]\\d{1,2}(?:[/-]\\d{2,4})?\\b" +
                "|\\b\\d{4}[/-]\\d{1,2}[/-]\\d{1,2}\\b" +
                "|ngày\\s+\\d{1,2}(?:\\s*tháng\\s*\\d{1,2})?)"
            ).toRegex()

    private val EN_MONTH_DATE_REGEX =
        (
            "(?U)\\b(?:jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|" +
                "aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)" +
                "\\s+\\d{1,2}(?:st|nd|rd|th)?\\b|" +
                "\\b\\d{1,2}(?:st|nd|rd|th)?\\s+(?:of\\s+)?" +
                "(?:jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|" +
                "aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)\\b"
            ).toRegex()

    private val JA_DATE_REGEX =
        "\\d{1,2}月\\d{1,2}日".toRegex()

    private val EXPLICIT_TIME_REGEX =
        (
            "(?U)\\b\\d{1,2}:\\d{2}(?::\\d{2})?(?:\\s*(?:am|pm))?\\b|" +
                "\\b\\d{1,2}\\s*(?:am|pm)\\b|" +
                "\\b\\d{1,2}h(?:\\d{2})?(?:\\s*(?:sáng|trưa|chiều|tối|đêm))?\\b"
            ).toRegex()

    private val JA_TIME_REGEX =
        "\\d{1,2}時(?:\\d{1,2}分)?".toRegex()

    private val VN_RELATIVE_TIME_REGEX =
        listOf(
            "hôm\\s+nay", "tối\\s+nay", "sáng\\s+nay", "chiều\\s+nay", "mai",
            "ngày\\s+mai", "sáng\\s+mai", "chiều\\s+mai", "tối\\s+mai", "ngày\\s+kia",
            "hôm\\s+sau", "thứ\\s+[2-7]", "thứ\\s+hai", "thứ\\s+ba", "thứ\\s+tư",
            "thứ\\s+năm", "thứ\\s+sáu", "thứ\\s+bảy", "chủ\\s+nhật", "cn",
            "tuần\\s+này", "tuần\\s+sau", "tuần\\s+tới", "cuối\\s+tuần", "đầu\\s+tuần",
            "trong\\s+ngày", "trong\\s+(?:vòng\\s+)?\\d+\\s+ngày"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val EN_RELATIVE_TIME_REGEX =
        listOf(
            "today", "tonight", "tomorrow", "this\\s+morning", "this\\s+afternoon",
            "this\\s+evening", "monday", "tuesday", "wednesday", "thursday", "friday",
            "saturday", "sunday", "this\\s+week", "next\\s+week", "by\\s+end\\s+of\\s+week",
            "\\beod\\b", "\\beow\\b", "\\bcob\\b", "within\\s+\\d+\\s+days?", "in\\s+\\d+\\s+days?"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val JA_RELATIVE_TIME_REGEX =
        "今日|明日|明後日|今夜|今朝|今夕|本日|月曜日|火曜日|水曜日|木曜日|金曜日|土曜日|日曜日|今週|来週|今週中|来週中|今月中".toRegex()

    private val OTP_NOISE_REGEX =
        listOf(
            "mã\\s+xác\\s+thực",
            "mã\\s+otp",
            "mã\\s+xác\\s+minh",
            "otp",
            "verification\\s+code",
            "security\\s+code",
            "auth\\s+code",
            "passcode"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()
}
