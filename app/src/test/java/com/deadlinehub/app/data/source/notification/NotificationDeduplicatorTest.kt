package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.core.model.RetentionPolicy
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationDeduplicatorTest {
    @Test
    fun `fingerprint is deterministic and identical for same content`() {
        val fp1 =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = "ZALO",
                conversation = "Group 1",
                sender = "Alice",
                rawText = "Please send by 5pm"
            )
        val fp2 =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = "ZALO",
                conversation = "Group 1",
                sender = "Alice",
                rawText = "  Please send by 5pm  "
            )
        assertEquals(fp1, fp2)
    }

    @Test
    fun `different sources produce distinct fingerprints for same text`() {
        val fpZalo =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = "ZALO",
                conversation = "Group",
                sender = "Alice",
                rawText = "Due tomorrow"
            )
        val fpSlack =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = "SLACK",
                conversation = "Group",
                sender = "Alice",
                rawText = "Due tomorrow"
            )
        assertNotEquals(fpZalo, fpSlack)
    }

    @Test
    fun `isDuplicate returns true when contentHash already exists in repository`() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val fakeRepo = FakeCandidateRepository()

        val msg =
            NormalizedMessage(
                sourceType = SourceType.ZALO,
                sourcePackage = "com.zing.zalo",
                externalMessageId = null,
                notificationKey = "key-1",
                sender = "Bob",
                conversation = "Team",
                sentAt = now,
                capturedAt = now,
                rawText = "Deadline mai lúc 12h",
                payloadFingerprint = "hash-12345"
            )

        assertFalse(NotificationDeduplicator.isDuplicate(msg, fakeRepo))

        fakeRepo.saveCandidate(
            CandidateMessage(
                sourceType = SourceType.ZALO,
                capturedAt = now,
                rawText = "Deadline mai lúc 12h",
                contentHash = "hash-12345",
                deadlineScore = 6,
                detectorVersion = "rules-1.0.0",
                expiresAt = RetentionPolicy.computeExpiry(now)
            )
        )

        assertTrue(NotificationDeduplicator.isDuplicate(msg, fakeRepo))
    }

    private class FakeCandidateRepository : CandidateRepository {
        private val list = mutableListOf<CandidateMessage>()

        override fun getSourceGroups(): Flow<List<SourceGroup>> = emptyFlow()

        override fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>> =
            emptyFlow()

        override suspend fun saveCandidate(candidate: CandidateMessage): Long {
            list.add(candidate)
            return list.size.toLong()
        }

        override suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long> {
            list.addAll(candidates)
            return candidates.map { list.size.toLong() }
        }

        override suspend fun findByContentHash(contentHash: String): CandidateMessage? =
            list.firstOrNull { it.contentHash == contentHash }

        override suspend fun findByExternalMessageId(
            sourceType: SourceType,
            externalMessageId: String
        ): CandidateMessage? = list.firstOrNull {
            it.sourceType == sourceType &&
                it.externalMessageId == externalMessageId
        }

        override suspend fun findByNotificationKey(
            sourceType: SourceType,
            notificationKey: String
        ): CandidateMessage? = list.firstOrNull {
            it.sourceType == sourceType && it.notificationKey == notificationKey
        }

        override suspend fun deleteExpiredCandidates(): Int = 0

        override suspend fun deleteCandidateById(id: Long): Boolean = true
    }
}
