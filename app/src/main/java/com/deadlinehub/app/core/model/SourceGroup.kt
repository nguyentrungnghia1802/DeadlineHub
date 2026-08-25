package com.deadlinehub.app.core.model

import java.time.Instant

/**
 * Domain group representing all unexpired candidate messages for a specific source.
 *
 * Ordered by [lastContentUpdateAt] DESC (the newest candidate message's content timestamp).
 */
data class SourceGroup(
    val sourceType: SourceType,
    val lastContentUpdateAt: Instant,
    val messages: List<CandidateMessage>
) {
    init {
        require(messages.isNotEmpty()) { "SourceGroup must contain at least one candidate message" }
    }
}
