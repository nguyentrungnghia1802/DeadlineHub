package com.deadlinehub.app.core.model

import java.time.Duration
import java.time.Instant

/**
 * Centralized retention policy enforcing 72-hour candidate message lifecycle.
 */
object RetentionPolicy {
    val RETENTION_DURATION: Duration = Duration.ofHours(72)

    fun computeExpiry(capturedAt: Instant): Instant = capturedAt.plus(RETENTION_DURATION)
}
