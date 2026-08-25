package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.security.MessageDigest

/**
 * Computes deterministic fingerprints and checks for duplicate candidate messages across ingestion events.
 */
object NotificationDeduplicator {
    fun computeFingerprint(
        sourceTypeName: String,
        conversation: String?,
        sender: String?,
        rawText: String
    ): String {
        val payload = "$sourceTypeName|${conversation ?: ""}|${sender ?: ""}|${rawText.trim()}"
        val digest = MessageDigest.getInstance(
            "SHA-256"
        ).digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun isDuplicate(message: NormalizedMessage, repository: CandidateRepository): Boolean {
        // 1. Exact content hash lookup
        if (repository.findByContentHash(message.payloadFingerprint) != null) {
            return true
        }

        // 2. External message ID lookup if present
        if (!message.externalMessageId.isNullOrBlank()) {
            val existing =
                repository.findByExternalMessageId(
                    sourceType = message.sourceType,
                    externalMessageId = message.externalMessageId
                )
            if (existing != null) {
                return true
            }
        }

        // 3. Notification key lookup if present with identical raw text
        if (!message.notificationKey.isNullOrBlank()) {
            val existing =
                repository.findByNotificationKey(
                    sourceType = message.sourceType,
                    notificationKey = message.notificationKey
                )
            if (existing != null && existing.contentHash == message.payloadFingerprint) {
                return true
            }
        }

        return false
    }
}
