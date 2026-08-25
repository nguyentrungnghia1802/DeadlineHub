package com.deadlinehub.app.domain.detector

/**
 * Detects action verbs, request/imperative phrasing, and direct mentions/assignments.
 */
object ActionSignalDetector {
    fun detectSignals(normalizedText: String): Set<String> {
        val signals = mutableSetOf<String>()

        // 1. Action verbs (VN)
        if (VN_ACTION_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_ACTION_VN)
        }

        // 2. Action verbs (EN)
        if (EN_ACTION_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_ACTION_EN)
        }

        // 3. Action verbs (JA)
        if (JA_ACTION_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_ACTION_JA)
        }

        // 4. Request / Imperative language (VN)
        if (VN_REQUEST_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REQUEST_VN)
        }

        // 5. Request / Imperative language (EN)
        if (EN_REQUEST_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REQUEST_EN)
        }

        // 6. Request / Imperative language (JA)
        if (JA_REQUEST_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_REQUEST_JA)
        }

        // 7. Direct mentions / assignment cues
        if (MENTION_REGEX.containsMatchIn(normalizedText)) {
            signals.add(DetectorConfig.SignalIds.SIG_MENTION_DIRECT)
        }

        return signals
    }

    private val VN_ACTION_REGEX =
        listOf(
            "gửi", "nộp", "hoàn\\s+thành", "sửa", "chỉnh\\s+sửa", "chuẩn\\s+bị",
            "phản\\s+hồi", "xác\\s+nhận", "submit", "chốt", "báo\\s+cáo", "giao",
            "update", "làm\\s+xong", "push", "check"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val EN_ACTION_REGEX =
        listOf(
            "send", "submit", "finish", "complete", "revise", "prepare", "reply",
            "confirm", "deliver", "review", "update", "finalize", "hand\\s+in",
            "push", "post", "turn\\s+in"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val JA_ACTION_REGEX =
        "送る|送って|送付|送信|提出|完了|修正|準備|返信|確認|納品|共有|作成|対応|連絡|報告".toRegex()

    private val VN_REQUEST_REGEX =
        listOf(
            "nhé", "nha", "giúp", "vui\\s+lòng", "cần", "phải",
            "yêu\\s+cầu", "nhờ", "ạ", "nhớ"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val EN_REQUEST_REGEX =
        listOf(
            "please", "\\bpls\\b", "need\\s+to", "must", "can\\s+you",
            "could\\s+you", "kindly", "request", "make\\s+sure", "remember\\s+to"
        ).joinToString(separator = "|", prefix = "(?U)\\b(?:", postfix = ")\\b").toRegex()

    private val JA_REQUEST_REGEX =
        "お願い(?:します|いたします|申しあげます)?|してください|ください|必要|頼む|よろしく|願います|幸いです".toRegex()

    private val MENTION_REGEX =
        (
            "@[a-zA-Z0-9_\\u00C0-\\u024F\\p{IsHiragana}\\p{IsKatakana}\\p{IsHan}]+" +
                "|\\b(?:anh|chị|em|bác)\\s+[a-zA-Z\\u00C0-\\u024F]+\\b"
            ).toRegex()
}
