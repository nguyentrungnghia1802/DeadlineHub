package com.deadlinehub.app.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.RetentionPolicy
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.core.time.FakeAppClock
import com.deadlinehub.app.data.db.DeadlineHubDatabase
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomCandidateRepositoryTest {
    private lateinit var database: DeadlineHubDatabase
    private lateinit var clock: FakeAppClock
    private lateinit var repository: RoomCandidateRepository

    private val baseTime = Instant.parse("2026-08-25T12:00:00Z")

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room.inMemoryDatabaseBuilder(context, DeadlineHubDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        clock = FakeAppClock(initialTime = baseTime)
        repository = RoomCandidateRepository(database.candidateMessageDao(), clock)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun getSourceGroupsOrdersByLastContentUpdateAtDescAndMessagesNewestFirst() = runTest {
        val zaloMsg1 =
            createCandidate(
                sourceType = SourceType.ZALO,
                capturedAt = baseTime.minusSeconds(300),
                rawText = "Zalo first"
            )
        val zaloMsg2 =
            createCandidate(
                sourceType = SourceType.ZALO,
                capturedAt = baseTime.minusSeconds(100),
                rawText = "Zalo second (newer)"
            )
        val slackMsg =
            createCandidate(
                sourceType = SourceType.SLACK,
                capturedAt = baseTime.minusSeconds(200),
                rawText = "Slack message"
            )

        repository.saveCandidates(listOf(zaloMsg1, zaloMsg2, slackMsg))

        val groups = repository.getSourceGroups().first()
        assertEquals(2, groups.size)

        // Zalo newest is at -100s, Slack newest is at -200s => Zalo first
        assertEquals(SourceType.ZALO, groups[0].sourceType)
        assertEquals(baseTime.minusSeconds(100), groups[0].lastContentUpdateAt)
        assertEquals(2, groups[0].messages.size)
        assertEquals("Zalo second (newer)", groups[0].messages[0].rawText)
        assertEquals("Zalo first", groups[0].messages[1].rawText)

        assertEquals(SourceType.SLACK, groups[1].sourceType)
        assertEquals(baseTime.minusSeconds(200), groups[1].lastContentUpdateAt)
        assertEquals(1, groups[1].messages.size)
    }

    @Test
    fun newCandidateInOlderSourceMovesSourceToTop() = runTest {
        val slackMsg =
            createCandidate(
                sourceType = SourceType.SLACK,
                capturedAt = baseTime.minusSeconds(100),
                rawText = "Slack initial"
            )
        val lineMsg =
            createCandidate(
                sourceType = SourceType.LINE,
                capturedAt = baseTime.minusSeconds(200),
                rawText = "Line older"
            )

        repository.saveCandidates(listOf(slackMsg, lineMsg))

        var groups = repository.getSourceGroups().first()
        assertEquals(SourceType.SLACK, groups[0].sourceType)
        assertEquals(SourceType.LINE, groups[1].sourceType)

        // Now LINE receives a new candidate at baseTime
        val newLineMsg =
            createCandidate(
                sourceType = SourceType.LINE,
                capturedAt = baseTime,
                rawText = "Line newest"
            )
        repository.saveCandidate(newLineMsg)

        groups = repository.getSourceGroups().first()
        assertEquals(SourceType.LINE, groups[0].sourceType)
        assertEquals(baseTime, groups[0].lastContentUpdateAt)
        assertEquals(SourceType.SLACK, groups[1].sourceType)
    }

    @Test
    fun expiredCandidatesAreCleanedUpAndRecomputeSourceOrder() = runTest {
        val earlyTime = baseTime
        val zaloOldCandidate =
            createCandidate(
                sourceType = SourceType.ZALO,
                capturedAt = earlyTime,
                rawText = "Zalo expiring soon"
            )
        val slackLaterCandidate =
            createCandidate(
                sourceType = SourceType.SLACK,
                capturedAt = earlyTime.plusSeconds(3600),
                rawText = "Slack survives longer"
            )

        repository.saveCandidates(listOf(zaloOldCandidate, slackLaterCandidate))

        // Advance clock by 72 hours and 1 second from earlyTime
        clock.setTime(earlyTime.plusSeconds(72 * 3600 + 1))

        val deleted = repository.deleteExpiredCandidates()
        assertEquals(1, deleted)

        val groups = repository.getSourceGroups().first()
        assertEquals(1, groups.size)
        assertEquals(SourceType.SLACK, groups[0].sourceType)
    }

    @Test
    fun lookupMethodsFindSavedCandidates() = runTest {
        val candidate =
            CandidateMessage(
                sourceType = SourceType.GMAIL,
                externalMessageId = "gmail-ext-1",
                notificationKey = "gmail-notif-1",
                capturedAt = baseTime,
                rawText = "Grant proposal deadline tomorrow",
                contentHash = "hash-gmail-unique",
                deadlineScore = 9,
                detectorVersion = "rules-1.0.0",
                expiresAt = RetentionPolicy.computeExpiry(baseTime)
            )

        repository.saveCandidate(candidate)

        val byHash = repository.findByContentHash("hash-gmail-unique")
        assertNotNull(byHash)
        assertEquals("Grant proposal deadline tomorrow", byHash?.rawText)

        val byExtId = repository.findByExternalMessageId(SourceType.GMAIL, "gmail-ext-1")
        assertNotNull(byExtId)

        val byNotifKey = repository.findByNotificationKey(SourceType.GMAIL, "gmail-notif-1")
        assertNotNull(byNotifKey)

        assertNull(repository.findByExternalMessageId(SourceType.ZALO, "gmail-ext-1"))
    }

    private fun createCandidate(
        sourceType: SourceType,
        capturedAt: Instant,
        rawText: String,
        messageTimestamp: Instant? = null
    ): CandidateMessage = CandidateMessage(
        sourceType = sourceType,
        capturedAt = capturedAt,
        messageTimestamp = messageTimestamp,
        rawText = rawText,
        contentHash = "hash-${sourceType.name}-${capturedAt.toEpochMilli()}-${rawText.hashCode()}",
        deadlineScore = 6,
        detectorVersion = "rules-1.0.0",
        expiresAt = RetentionPolicy.computeExpiry(capturedAt)
    )
}
