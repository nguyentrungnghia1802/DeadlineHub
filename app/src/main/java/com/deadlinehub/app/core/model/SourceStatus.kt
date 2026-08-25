package com.deadlinehub.app.core.model

import java.time.Instant

/**
 * Status representation of a source for settings and diagnostics.
 *
 * Note: Only [lastContentUpdateAt] drives Inbox source ordering; sync timestamps do not.
 */
data class SourceStatus(
    val sourceType: SourceType,
    val isEnabled: Boolean = true,
    val lastContentUpdateAt: Instant? = null,
    val lastSuccessfulSyncAt: Instant? = null,
    val lastFailedSyncAt: Instant? = null,
    val lastErrorCode: String? = null
)
