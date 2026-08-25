package com.deadlinehub.app.domain.detector

/**
 * Detects deadline, constraint cues and checks for strong acceptance rules.
 */
object ConstraintSignalDetector {
    fun detectSignals(normalizedText: String): Set<String> {
        val signals = mutableSetOf<String>()

        // 1. Vietnamese constraint keywords
        if (VN_CONSTRAINT_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_CONSTRAINT_VN)
        }

        // 2. English constraint keywords
        if (EN_CONSTRAINT_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_CONSTRAINT_EN)
        }

        // 3. Japanese constraint keywords
        if (JA_CONSTRAINT_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_CONSTRAINT_JA)
        }

        return signals
    }

    /**
     * Checks whether the message matches a strong acceptance rule.
     * Strong rules accept immediately (subject to noise checks) even if raw score is borderline.
     */
    fun detectStrongRule(normalizedText: String, matchedSignals: Set<String>): String? {
        val hasTemporalSignal =
            matchedSignals.any {
                it.startsWith("SIG_DATE_") || it.startsWith("SIG_TIME_") ||
                    it.startsWith("SIG_REL_TIME_")
            }

        // 1. Explicit deadline keyword with temporal signal
        if (hasTemporalSignal && EXPLICIT_DEADLINE_KEYWORD_REGEX.containsMatchIn(normalizedText)) {
            return DetectorConfig.StrongRuleIds.RULE_DEADLINE_KEYWORD_WITH_TEMPORAL
        }

        // 2. Vietnamese "chậm nhất / hạn chót / trước" + temporal
        if (hasTemporalSignal && VN_STRONG_CONSTRAINT_REGEX.containsMatchIn(normalizedText)) {
            return DetectorConfig.StrongRuleIds.RULE_VN_CHAM_NHAT_TEMPORAL
        }

        // 3. English "due by / no later than / submit by" + temporal
        if (hasTemporalSignal && EN_STRONG_CONSTRAINT_REGEX.containsMatchIn(normalizedText)) {
            return DetectorConfig.StrongRuleIds.RULE_EN_DUE_BY_TEMPORAL
        }

        // 4. Japanese "までに" + action/request
        if (JA_MADE_NI_REGEX.containsMatchIn(normalizedText) &&
            (
                matchedSignals.contains(DetectorConfig.SignalIds.SIG_ACTION_JA) ||
                    matchedSignals.contains(DetectorConfig.SignalIds.SIG_REQUEST_JA) ||
                    matchedSignals.contains(DetectorConfig.SignalIds.SIG_REL_TIME_JA)
                )
        ) {
            return DetectorConfig.StrongRuleIds.RULE_JA_MADE_NI_ACTION
        }

        return null
    }

    private val VN_CONSTRAINT_REGEX =
        listOf(
            "deadline", "deal\\s*line", "dl", "hạn\\s+chót", "hạn\\s+nộp",
            "hạn\\s+cuối", "chậm\\s+nhất", "trước\\s+khi", "trước\\s+lúc",
            "đến\\s+hạn", "kịp\\s+hạn", "nộp\\s+trước", "gửi\\s+trước",
            "hoàn\\s+thành\\s+trước", "chốt\\s+trước",
            "trước\\s+(?:ngày|thứ|buổi|hôm|mai|chiều|tối|sáng|trưa|cuối|\\d|eod|eow|cob)"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val EN_CONSTRAINT_REGEX =
        listOf(
            "deadline", "due\\s+by", "due\\s+on", "due\\s+date", "due",
            "no\\s+later\\s+than", "before", "by\\s+end\\s+of", "submit\\s+by",
            "send\\s+by", "finish\\s+by", "complete\\s+by", "turn\\s+in\\s+by",
            "deliver\\s+by", "target\\s+date"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val JA_CONSTRAINT_REGEX =
        "締切|締め切り|期限|提出期限|納期|まで|までに|必着|厳守|中に".toRegex()

    private val EXPLICIT_DEADLINE_KEYWORD_REGEX =
        (
            listOf(
                "deadline", "deal\\s*line", "dl", "hạn\\s+chót",
                "hạn\\s+nộp", "hạn\\s+cuối", "due\\s+date", "due\\s+by", "no\\s+later\\s+than"
            ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b") +
                "|締切|締め切り|提出期限|納期"
            ).toRegex()

    private val VN_STRONG_CONSTRAINT_REGEX =
        listOf(
            "chậm\\s+nhất",
            "hạn\\s+chót",
            "nộp\\s+trước",
            "gửi\\s+trước",
            "xong\\s+trước",
            "hoàn\\s+thành\\s+trước"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val EN_STRONG_CONSTRAINT_REGEX =
        listOf(
            "due\\s+by",
            "no\\s+later\\s+than",
            "submit\\s+by",
            "send\\s+by",
            "finish\\s+by",
            "turn\\s+in\\s+by"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val JA_MADE_NI_REGEX =
        "までに|必着|厳守".toRegex()
}
