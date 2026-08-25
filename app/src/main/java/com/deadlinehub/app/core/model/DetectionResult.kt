package com.deadlinehub.app.core.model

/**
 * Result produced by the deadline detection engine.
 *
 * Contains score, matched stable signal IDs, optional strong rule ID,
 * and detector version for auditing and regression tracking.
 */
data class DetectionResult(
    val accepted: Boolean,
    val score: Int,
    val matchedSignalIds: List<String> = emptyList(),
    val strongRuleId: String? = null,
    val detectorVersion: String
) {
    companion object {
        fun rejected(
            score: Int = 0,
            detectorVersion: String,
            matchedSignalIds: List<String> = emptyList()
        ): DetectionResult = DetectionResult(
            accepted = false,
            score = score,
            matchedSignalIds = matchedSignalIds,
            strongRuleId = null,
            detectorVersion = detectorVersion
        )
    }
}
