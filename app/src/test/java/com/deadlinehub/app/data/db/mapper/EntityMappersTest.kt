package com.deadlinehub.app.data.db.mapper

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceStatus
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import com.deadlinehub.app.data.db.entity.SourceStateEntity
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityMappersTest {
    @Test
    fun `CandidateMessage round-trip mapping preserves all fields`() {
        val capturedAt = Instant.parse("2026-08-25T10:00:00Z")
        val sentAt = Instant.parse("2026-08-25T09:58:00Z")
        val expiresAt = capturedAt.plusSeconds(72 * 3600)

        val domain =
            CandidateMessage(
                id = 42L,
                sourceType = SourceType.MESSENGER,
                sourcePackage = "com.facebook.orca",
                externalMessageId = "ext-99",
                notificationKey = "notif-key-88",
                sender = "Charlie",
                conversation = "Project Group",
                messageTimestamp = sentAt,
                capturedAt = capturedAt,
                rawText = "Please send the files by 2pm",
                contentHash = "hash-abc",
                deadlineScore = 6,
                detectorVersion = "rules-1.0.0",
                matchedSignalIds = listOf("SIG_ACTION", "SIG_TIME"),
                strongRuleId = "RULE_DUE_BY",
                expiresAt = expiresAt
            )

        val entity = domain.toEntity()
        assertEquals(domain.id, entity.id)
        assertEquals("MESSENGER", entity.sourceType)
        assertEquals(domain.sourcePackage, entity.sourcePackage)
        assertEquals(domain.externalMessageId, entity.externalMessageId)
        assertEquals(domain.notificationKey, entity.notificationKey)
        assertEquals(domain.sender, entity.sender)
        assertEquals(domain.conversation, entity.conversation)
        assertEquals(domain.messageTimestamp, entity.messageTimestamp)
        assertEquals(domain.capturedAt, entity.capturedAt)
        assertEquals(domain.rawText, entity.rawText)
        assertEquals(domain.contentHash, entity.contentHash)
        assertEquals(domain.deadlineScore, entity.deadlineScore)
        assertEquals(domain.detectorVersion, entity.detectorVersion)
        assertEquals(domain.matchedSignalIds, entity.matchedSignalIds)
        assertEquals(domain.strongRuleId, entity.strongRuleId)
        assertEquals(domain.expiresAt, entity.expiresAt)

        val restored = entity.toDomainModel()
        assertEquals(domain, restored)
    }

    @Test
    fun `CandidateMessageEntity with unrecognized sourceType maps safely to UNKNOWN`() {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val entity =
            CandidateMessageEntity(
                id = 1L,
                sourceType = "FUTURE_APP",
                sourcePackage = null,
                externalMessageId = null,
                notificationKey = null,
                sender = null,
                conversation = null,
                messageTimestamp = null,
                capturedAt = now,
                rawText = "Some deadline message",
                contentHash = "hash-123",
                deadlineScore = 5,
                detectorVersion = "rules-1.0.0",
                matchedSignalIds = emptyList(),
                strongRuleId = null,
                expiresAt = now.plusSeconds(72 * 3600)
            )

        val domain = entity.toDomainModel()
        assertEquals(SourceType.UNKNOWN, domain.sourceType)
    }

    @Test
    fun `SourceStatus round-trip mapping preserves state`() {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val status =
            SourceStatus(
                sourceType = SourceType.ZALO,
                isEnabled = true,
                lastContentUpdateAt = now,
                lastSuccessfulSyncAt = now.minusSeconds(300),
                lastFailedSyncAt = null,
                lastErrorCode = null
            )

        val entity = status.toEntity()
        assertEquals("ZALO", entity.sourceType)
        assertEquals(status.isEnabled, entity.isEnabled)
        assertEquals(status.lastContentUpdateAt, entity.lastContentUpdateAt)

        val restored = entity.toDomainModel()
        assertEquals(status, restored)
    }

    @Test
    fun `SourceStateEntity with unrecognized sourceType maps safely to UNKNOWN`() {
        val entity =
            SourceStateEntity(
                sourceType = "CUSTOM_API",
                isEnabled = false,
                lastContentUpdateAt = null,
                lastSuccessfulSyncAt = null,
                lastFailedSyncAt = null,
                lastErrorCode = "ERR_401"
            )

        val domain = entity.toDomainModel()
        assertEquals(SourceType.UNKNOWN, domain.sourceType)
        assertEquals(false, domain.isEnabled)
        assertEquals("ERR_401", domain.lastErrorCode)
    }
}
