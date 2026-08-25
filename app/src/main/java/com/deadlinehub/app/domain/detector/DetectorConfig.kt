package com.deadlinehub.app.domain.detector

/**
 * Centralized configuration for the rule-based deadline detector.
 *
 * All weights, thresholds, signal IDs, and strong rule IDs are defined here
 * to avoid magic numbers and ensure deterministic, tunable scoring.
 */
object DetectorConfig {
    const val DETECTOR_VERSION = "rules-1.0.0"
    const val ACCEPTANCE_THRESHOLD = 5

    object SignalIds {
        // Temporal signals
        const val SIG_DATE_NUMERIC = "SIG_DATE_NUMERIC"
        const val SIG_DATE_EN_MONTH = "SIG_DATE_EN_MONTH"
        const val SIG_DATE_JA = "SIG_DATE_JA"
        const val SIG_TIME_EXPLICIT = "SIG_TIME_EXPLICIT"
        const val SIG_TIME_JA = "SIG_TIME_JA"
        const val SIG_REL_TIME_VN = "SIG_REL_TIME_VN"
        const val SIG_REL_TIME_EN = "SIG_REL_TIME_EN"
        const val SIG_REL_TIME_JA = "SIG_REL_TIME_JA"

        // Constraint cues
        const val SIG_CONSTRAINT_VN = "SIG_CONSTRAINT_VN"
        const val SIG_CONSTRAINT_EN = "SIG_CONSTRAINT_EN"
        const val SIG_CONSTRAINT_JA = "SIG_CONSTRAINT_JA"

        // Action verbs
        const val SIG_ACTION_VN = "SIG_ACTION_VN"
        const val SIG_ACTION_EN = "SIG_ACTION_EN"
        const val SIG_ACTION_JA = "SIG_ACTION_JA"

        // Request / Imperative language
        const val SIG_REQUEST_VN = "SIG_REQUEST_VN"
        const val SIG_REQUEST_EN = "SIG_REQUEST_EN"
        const val SIG_REQUEST_JA = "SIG_REQUEST_JA"

        // Direct mention / assignment
        const val SIG_MENTION_DIRECT = "SIG_MENTION_DIRECT"

        // Noise penalties
        const val SIG_NOISE_OTP = "SIG_NOISE_OTP"
        const val SIG_NOISE_ANNOUNCEMENT_ONLY = "SIG_NOISE_ANNOUNCEMENT_ONLY"
    }

    object StrongRuleIds {
        const val RULE_DEADLINE_KEYWORD_WITH_TEMPORAL = "RULE_DEADLINE_KEYWORD_WITH_TEMPORAL"
        const val RULE_VN_CHAM_NHAT_TEMPORAL = "RULE_VN_CHAM_NHAT_TEMPORAL"
        const val RULE_EN_DUE_BY_TEMPORAL = "RULE_EN_DUE_BY_TEMPORAL"
        const val RULE_JA_MADE_NI_ACTION = "RULE_JA_MADE_NI_ACTION"
    }

    val SIGNAL_WEIGHTS: Map<String, Int> =
        mapOf(
            // Explicit dates (+3)
            SignalIds.SIG_DATE_NUMERIC to 3,
            SignalIds.SIG_DATE_EN_MONTH to 3,
            SignalIds.SIG_DATE_JA to 3,

            // Explicit times (+2)
            SignalIds.SIG_TIME_EXPLICIT to 2,
            SignalIds.SIG_TIME_JA to 2,

            // Relative temporal (+2)
            SignalIds.SIG_REL_TIME_VN to 2,
            SignalIds.SIG_REL_TIME_EN to 2,
            SignalIds.SIG_REL_TIME_JA to 2,

            // Deadline / constraint (+4)
            SignalIds.SIG_CONSTRAINT_VN to 4,
            SignalIds.SIG_CONSTRAINT_EN to 4,
            SignalIds.SIG_CONSTRAINT_JA to 4,

            // Action verbs (+2)
            SignalIds.SIG_ACTION_VN to 2,
            SignalIds.SIG_ACTION_EN to 2,
            SignalIds.SIG_ACTION_JA to 2,

            // Request / imperative (+1)
            SignalIds.SIG_REQUEST_VN to 1,
            SignalIds.SIG_REQUEST_EN to 1,
            SignalIds.SIG_REQUEST_JA to 1,

            // Direct mention (+1)
            SignalIds.SIG_MENTION_DIRECT to 1,

            // Noise penalties
            SignalIds.SIG_NOISE_OTP to -5,
            SignalIds.SIG_NOISE_ANNOUNCEMENT_ONLY to -2
        )

    fun getWeight(signalId: String): Int = SIGNAL_WEIGHTS[signalId] ?: 0
}
