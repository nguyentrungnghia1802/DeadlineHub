package com.deadlinehub.app.core.model

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreModelsTest {
    @Test
    fun `SourceType properties accurately classify sources`() {
        assertTrue(SourceType.ZALO.isSupported)
        assertTrue(SourceType.ZALO.isNotificationBacked)
        assertFalse(SourceType.ZALO.isApiBacked)

        assertTrue(SourceType.GMAIL.isSupported)
        assertFalse(SourceType.GMAIL.isNotificationBacked)
        assertTrue(SourceType.GMAIL.isApiBacked)

        assertFalse(SourceType.UNKNOWN.isSupported)
        assertFalse(SourceType.UNKNOWN.isNotificationBacked)
        assertFalse(SourceType.UNKNOWN.isApiBacked)

        assertEquals(6, SourceType.NOTIFICATION_BACKED_SOURCES.size)
        assertEquals(7, SourceType.ALL_SUPPORTED.size)
        assertEquals("Messenger", SourceType.MESSENGER.displayName)
    }

    @Test
    fun `NormalizedMessage retains complete payload and enforces invariant`() {
        val capturedAt = Instant.parse("2026-08-25T12:00:00Z")
        val sentAt = Instant.parse("2026-08-25T11:59:00Z")

        val message =
            NormalizedMessage(
                sourceType = SourceType.SLACK,
                sourcePackage = "com.Slack",
                externalMessageId = "msg-123",
                notificationKey = "key-abc",
                sender = "Alice",
                conversation = "engineering",
                sentAt = sentAt,
                capturedAt = capturedAt,
                rawText = "Please submit the review by 5pm",
                payloadFingerprint = "fingerprint-123",
                metadata = mapOf("channelId" to "C12345")
            )

        assertEquals(SourceType.SLACK, message.sourceType)
        assertEquals("Alice", message.sender)
        assertEquals("engineering", message.conversation)
        assertEquals(sentAt, message.sentAt)
        assertEquals(capturedAt, message.capturedAt)
        assertEquals("Please submit the review by 5pm", message.rawText)
        assertEquals("fingerprint-123", message.payloadFingerprint)
        assertEquals("C12345", message.metadata["channelId"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `NormalizedMessage throws on blank payloadFingerprint`() {
        NormalizedMessage(
            sourceType = SourceType.LINE,
            capturedAt = Instant.now(),
            rawText = "Hello",
            payloadFingerprint = "   "
        )
    }

    @Test
    fun `DetectionResult rejected factory produces consistent defaults`() {
        val rejected =
            DetectionResult.rejected(
                score = 2,
                detectorVersion = "rules-1.0.0",
                matchedSignalIds = listOf("SIG_TIME")
            )

        assertFalse(rejected.accepted)
        assertEquals(2, rejected.score)
        assertNull(rejected.strongRuleId)
        assertEquals("rules-1.0.0", rejected.detectorVersion)
        assertEquals(listOf("SIG_TIME"), rejected.matchedSignalIds)
    }

    @Test
    fun `CandidateMessage handles contentTimestamp and expiration correctly`() {
        val sentAt = Instant.parse("2026-08-25T10:00:00Z")
        val capturedAt = Instant.parse("2026-08-25T10:05:00Z")
        val expiresAt = capturedAt.plusSeconds(72 * 3600)

        val candidate =
            CandidateMessage(
                id = 1L,
                sourceType = SourceType.ZALO,
                sender = "Bob",
                messageTimestamp = sentAt,
                capturedAt = capturedAt,
                rawText = "Nộp báo cáo trước 17h hôm nay",
                contentHash = "hash-123",
                deadlineScore = 8,
                detectorVersion = "rules-1.0.0",
                matchedSignalIds = listOf("SIG_ACTION_VN", "SIG_TIME_EXPLICIT"),
                expiresAt = expiresAt
            )

        assertEquals(sentAt, candidate.contentTimestamp)
        assertFalse(candidate.isExpired(capturedAt.plusSeconds(24 * 3600)))
        assertTrue(candidate.isExpired(expiresAt))
        assertTrue(candidate.isExpired(expiresAt.plusSeconds(1)))
    }

    @Test
    fun `CandidateMessage contentTimestamp falls back to capturedAt`() {
        val capturedAt = Instant.parse("2026-08-25T10:05:00Z")
        val expiresAt = capturedAt.plusSeconds(72 * 3600)

        val candidate =
            CandidateMessage(
                sourceType = SourceType.WEBEX,
                messageTimestamp = null,
                capturedAt = capturedAt,
                rawText = "Please join review by tomorrow",
                contentHash = "hash-456",
                deadlineScore = 6,
                detectorVersion = "rules-1.0.0",
                expiresAt = expiresAt
            )

        assertEquals(capturedAt, candidate.contentTimestamp)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `CandidateMessage rejects expiresAt before capturedAt`() {
        val capturedAt = Instant.parse("2026-08-25T10:00:00Z")
        CandidateMessage(
            sourceType = SourceType.ASANA,
            capturedAt = capturedAt,
            rawText = "Task due yesterday",
            contentHash = "hash-789",
            deadlineScore = 5,
            detectorVersion = "rules-1.0.0",
            expiresAt = capturedAt.minusSeconds(10)
        )
    }

    @Test
    fun `SourceGroup requires non-empty candidate list`() {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val candidate =
            CandidateMessage(
                sourceType = SourceType.GMAIL,
                capturedAt = now,
                rawText = "Submit grant application by Friday",
                contentHash = "hash-gmail",
                deadlineScore = 7,
                detectorVersion = "rules-1.0.0",
                expiresAt = now.plusSeconds(72 * 3600)
            )

        val group =
            SourceGroup(
                sourceType = SourceType.GMAIL,
                lastContentUpdateAt = now,
                messages = listOf(candidate)
            )

        assertEquals(SourceType.GMAIL, group.sourceType)
        assertEquals(1, group.messages.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `SourceGroup throws on empty candidate list`() {
        SourceGroup(
            sourceType = SourceType.GMAIL,
            lastContentUpdateAt = Instant.now(),
            messages = emptyList()
        )
    }

    @Test
    fun `SourceStatus preserves diagnostics state`() {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val status =
            SourceStatus(
                sourceType = SourceType.GMAIL,
                isEnabled = true,
                lastContentUpdateAt = now,
                lastSuccessfulSyncAt = now,
                lastFailedSyncAt = null,
                lastErrorCode = null
            )

        assertTrue(status.isEnabled)
        assertEquals(now, status.lastContentUpdateAt)
        assertEquals(now, status.lastSuccessfulSyncAt)
        assertNull(status.lastFailedSyncAt)
    }

    @Test
    fun `SourceError hierarchy provides typed variants and preserves causes`() {
        val cause = RuntimeException("network timeout")
        val error: SourceError = SourceError.NetworkUnavailable("Connection lost", cause)

        assertEquals("Connection lost", error.message)
        assertEquals(cause, error.cause)
        assertTrue(error is SourceError.NetworkUnavailable)
    }
}
