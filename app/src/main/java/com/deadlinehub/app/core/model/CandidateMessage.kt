package com.deadlinehub.app.core.model

import java.time.Instant

/**
 * Domain candidate message that passed deadline detection and is persisted.
 *
 * Preserves raw message content and tracks expiration time (default: 72 hours from capturedAt).
 */
data class CandidateMessage(
    val id: Long = 0,
    val sourceType: SourceType,
    val sourcePackage: String? = null,
    val externalMessageId: String? = null,
    val notificationKey: String? = null,
    val sender: String? = null,
    val conversation: String? = null,
    val messageTimestamp: Instant? = null,
    val capturedAt: Instant,
    val rawText: String,
    val contentHash: String,
    val deadlineScore: Int,
    val detectorVersion: String,
    val matchedSignalIds: List<String> = emptyList(),
    val strongRuleId: String? = null,
    val expiresAt: Instant
) {
    init {
        require(!expiresAt.isBefore(capturedAt)) {
            "expiresAt ($expiresAt) must not be before capturedAt ($capturedAt)"
        }
        require(contentHash.isNotBlank()) { "contentHash must not be blank" }
    }

    /**
     * Timestamp used for ordering candidates and source groups.
     * Prefers messageTimestamp if available, falls back to capturedAt.
     */
    val contentTimestamp: Instant
        get() = messageTimestamp ?: capturedAt

    fun isExpired(currentTime: Instant): Boolean = !currentTime.isBefore(expiresAt)
}
