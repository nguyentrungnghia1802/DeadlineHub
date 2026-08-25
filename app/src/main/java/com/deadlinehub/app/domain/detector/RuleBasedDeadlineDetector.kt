package com.deadlinehub.app.domain.detector

import com.deadlinehub.app.core.model.DetectionResult

/**
 * Deterministic rule-based multilingual deadline detector.
 *
 * Combines signals across Vietnamese, English, and Japanese dictionaries,
 * applies strong acceptance fast-paths, checks noise penalties, and evaluates
 * against the centralized acceptance threshold.
 */
class RuleBasedDeadlineDetector : DeadlineDetector {
    override fun detect(rawText: String): DetectionResult {
        if (rawText.isBlank()) {
            return DetectionResult.rejected(
                score = 0,
                detectorVersion = DetectorConfig.DETECTOR_VERSION
            )
        }

        // 1. Text Normalization (Unicode NFKC, lowercase, punctuation standardizing)
        val normalized = TextNormalizer.normalize(rawText)

        // 2. Extract Signals
        val temporalSignals = TemporalSignalDetector.detectSignals(normalized)
        val constraintSignals = ConstraintSignalDetector.detectSignals(normalized)
        val actionSignals = ActionSignalDetector.detectSignals(normalized)

        val matchedSignals = (temporalSignals + constraintSignals + actionSignals).toMutableSet()

        // 3. Noise penalty analysis: Check if this is a date-only announcement with no action/constraint/request
        val hasTemporal =
            matchedSignals.any {
                it.startsWith("SIG_DATE_") || it.startsWith("SIG_TIME_") ||
                    it.startsWith("SIG_REL_TIME_")
            }
        val hasConstraint = matchedSignals.any { it.startsWith("SIG_CONSTRAINT_") }
        val hasAction = matchedSignals.any { it.startsWith("SIG_ACTION_") }
        val hasRequest = matchedSignals.any { it.startsWith("SIG_REQUEST_") }

        if (hasTemporal && !hasConstraint && !hasAction && !hasRequest) {
            matchedSignals.add(DetectorConfig.SignalIds.SIG_NOISE_ANNOUNCEMENT_ONLY)
        }

        // 4. Strong Rule Fast-Path Check
        val strongRuleId = ConstraintSignalDetector.detectStrongRule(normalized, matchedSignals)

        // 5. Calculate Score
        var totalScore = 0
        for (signal in matchedSignals) {
            totalScore += DetectorConfig.getWeight(signal)
        }

        // 6. Final Acceptance Decision
        val hasOtpNoise = matchedSignals.contains(DetectorConfig.SignalIds.SIG_NOISE_OTP)
        val accepted =
            if (hasOtpNoise && strongRuleId == null) {
                false
            } else if (strongRuleId != null) {
                true
            } else {
                totalScore >= DetectorConfig.ACCEPTANCE_THRESHOLD
            }

        return DetectionResult(
            accepted = accepted,
            score = totalScore,
            matchedSignalIds = matchedSignals.toList().sorted(),
            strongRuleId = strongRuleId,
            detectorVersion = DetectorConfig.DETECTOR_VERSION
        )
    }
}
