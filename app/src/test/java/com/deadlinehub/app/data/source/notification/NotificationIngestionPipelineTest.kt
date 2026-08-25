package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.core.time.FakeAppClock
import com.deadlinehub.app.domain.detector.RuleBasedDeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationIngestionPipelineTest {
    private lateinit var clock: FakeAppClock
    private lateinit var repository: FakeCandidateRepository
    private lateinit var pipeline: NotificationIngestionPipeline

    private val baseTime = Instant.parse("2026-08-25T12:00:00Z")

    @Before
    fun setup() {
        clock = FakeAppClock(initialTime = baseTime)
        repository = FakeCandidateRepository()
        pipeline =
            NotificationIngestionPipeline(
                candidateRepository = repository,
                deadlineDetector = RuleBasedDeadlineDetector(),
                clock = clock
            )
    }

    @Test
    fun `processes positive deadline notification and saves candidate with 72h expiry`() = runTest {
        val data =
            RawNotificationData(
                packageName = "com.zing.zalo",
                notificationKey = "zalo-notif-100",
                postTime = baseTime,
                title = "Huy > Team Project",
                text = "Deadline nộp tài liệu trước 17h ngày mai nhé."
            )

        val saved = pipeline.processNotification(data)
        assertEquals(1, saved.size)
        val candidate = saved.first()

        assertEquals(SourceType.ZALO, candidate.sourceType)
        assertEquals("Huy", candidate.sender)
        assertEquals("Team Project", candidate.conversation)
        assertEquals("Deadline nộp tài liệu trước 17h ngày mai nhé.", candidate.rawText)
        assertEquals(baseTime.plusSeconds(72 * 3600), candidate.expiresAt)
        assertTrue(candidate.deadlineScore >= 5)

        // Verify stored in repository
        assertEquals(1, repository.allCandidates.size)
    }

    @Test
    fun `rejects non-deadline notification and does not save`() = runTest {
        val data =
            RawNotificationData(
                packageName = "com.facebook.orca",
                notificationKey = "fb-notif-200",
                postTime = baseTime,
                title = "Friend",
                text = "Chúc mừng sinh nhật bạn nhé!"
            )

        val saved = pipeline.processNotification(data)
        assertTrue(saved.isEmpty())
        assertTrue(repository.allCandidates.isEmpty())
    }

    @Test
    fun `ignores duplicate identical notification on update`() = runTest {
        val data =
            RawNotificationData(
                packageName = "com.Slack",
                notificationKey = "slack-notif-300",
                postTime = baseTime,
                title = "General",
                text = "Please submit the report by Friday 5pm."
            )

        val firstIngest = pipeline.processNotification(data)
        assertEquals(1, firstIngest.size)
        assertEquals(1, repository.allCandidates.size)

        // Second identical notification arrives (e.g. notification update)
        val secondIngest = pipeline.processNotification(data)
        assertEquals(0, secondIngest.size)
        assertEquals(1, repository.allCandidates.size)
    }

    private class FakeCandidateRepository : CandidateRepository {
        val allCandidates = mutableListOf<CandidateMessage>()

        override fun getSourceGroups(): Flow<List<SourceGroup>> = emptyFlow()

        override fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>> =
            emptyFlow()

        override suspend fun saveCandidate(candidate: CandidateMessage): Long {
            allCandidates.add(candidate)
            return allCandidates.size.toLong()
        }

        override suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long> {
            allCandidates.addAll(candidates)
            return candidates.map { allCandidates.size.toLong() }
        }

        override suspend fun findByContentHash(contentHash: String): CandidateMessage? =
            allCandidates.firstOrNull { it.contentHash == contentHash }

        override suspend fun findByExternalMessageId(
            sourceType: SourceType,
            externalMessageId: String
        ): CandidateMessage? = allCandidates.firstOrNull {
            it.sourceType == sourceType && it.externalMessageId == externalMessageId
        }

        override suspend fun findByNotificationKey(
            sourceType: SourceType,
            notificationKey: String
        ): CandidateMessage? = allCandidates.firstOrNull {
            it.sourceType == sourceType && it.notificationKey == notificationKey
        }

        override suspend fun deleteExpiredCandidates(): Int = 0

        override suspend fun deleteCandidateById(id: Long): Boolean = true
    }
}
