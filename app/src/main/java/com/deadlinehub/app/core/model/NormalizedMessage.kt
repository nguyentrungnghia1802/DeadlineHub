package com.deadlinehub.app.core.model

import java.time.Instant

/**
 * Source-agnostic normalized representation of an incoming message event.
 *
 * Preserves the full available text payload without modifying the original content,
 * while extracting standardized metadata needed for deduplication and classification.
 */
data class NormalizedMessage(
    val sourceType: SourceType,
    val sourcePackage: String? = null,
    val externalMessageId: String? = null,
    val notificationKey: String? = null,
    val sender: String? = null,
    val conversation: String? = null,
    val sentAt: Instant? = null,
    val capturedAt: Instant,
    val rawText: String,
    val payloadFingerprint: String,
    val metadata: Map<String, String> = emptyMap()
) {
    init {
        require(payloadFingerprint.isNotBlank()) { "payloadFingerprint must not be blank" }
    }
}
