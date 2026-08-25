package com.deadlinehub.app.core.model

import com.deadlinehub.app.core.time.FakeAppClock
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetentionPolicyTest {
    @Test
    fun `retention duration is exactly 72 hours`() {
        assertEquals(Duration.ofHours(72), RetentionPolicy.RETENTION_DURATION)
    }

    @Test
    fun `computeExpiry sets expiresAt to exactly capturedAt plus 72 hours`() {
        val capturedAt = Instant.parse("2026-08-25T12:00:00Z")
        val expectedExpiry = Instant.parse("2026-08-28T12:00:00Z")

        val actualExpiry = RetentionPolicy.computeExpiry(capturedAt)
        assertEquals(expectedExpiry, actualExpiry)
    }

    @Test
    fun `exact boundary check with FakeAppClock identifies expiration state`() {
        val capturedAt = Instant.parse("2026-08-25T10:00:00Z")
        val clock = FakeAppClock(initialTime = capturedAt)
        val expiresAt = RetentionPolicy.computeExpiry(capturedAt)

        val candidate =
            CandidateMessage(
                sourceType = SourceType.ZALO,
                capturedAt = capturedAt,
                rawText = "Hạn chót thứ 6",
                contentHash = "hash-123",
                deadlineScore = 6,
                detectorVersion = "rules-1.0.0",
                expiresAt = expiresAt
            )

        // At 71h 59m 59s -> NOT expired
        clock.advanceByHours(71)
        clock.advanceBySeconds(3599)
        assertFalse(candidate.isExpired(clock.now()))

        // At 72h 00m 00s -> EXPIRED
        clock.advanceBySeconds(1)
        assertTrue(candidate.isExpired(clock.now()))

        // After 72h -> EXPIRED
        clock.advanceByHours(1)
        assertTrue(candidate.isExpired(clock.now()))
    }
}
