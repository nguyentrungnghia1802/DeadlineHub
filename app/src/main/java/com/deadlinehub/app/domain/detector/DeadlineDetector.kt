package com.deadlinehub.app.domain.detector

import com.deadlinehub.app.core.model.DetectionResult

/**
 * Domain interface for deadline classification.
 *
 * Deterministically evaluates whether a given message payload looks like a deadline.
 */
interface DeadlineDetector {
    fun detect(rawText: String): DetectionResult
}
