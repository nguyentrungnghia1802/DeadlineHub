package com.deadlinehub.app.data.db.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deadlinehub.app.data.db.DeadlineHubDatabase
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CandidateMessageDaoTest {
    private lateinit var database: DeadlineHubDatabase
    private lateinit var dao: CandidateMessageDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room.inMemoryDatabaseBuilder(context, DeadlineHubDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.candidateMessageDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndRetrieveUnexpiredMessagesInNewestFirstOrder() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val expiresAt = now.plusSeconds(72 * 3600)

        val msgOlder =
            createEntity(
                sourceType = "ZALO",
                contentHash = "hash-1",
                capturedAt = now.minusSeconds(100),
                messageTimestamp = now.minusSeconds(100),
                expiresAt = expiresAt,
                rawText = "Older message"
            )
        val msgNewer =
            createEntity(
                sourceType = "MESSENGER",
                contentHash = "hash-2",
                capturedAt = now.minusSeconds(10),
                messageTimestamp = now.minusSeconds(10),
                expiresAt = expiresAt,
                rawText = "Newer message"
            )

        dao.insert(msgOlder)
        dao.insert(msgNewer)

        val unexpired = dao.getUnexpiredMessages(now).first()
        assertEquals(2, unexpired.size)
        assertEquals("Newer message", unexpired[0].rawText)
        assertEquals("Older message", unexpired[1].rawText)
    }

    @Test
    fun sourceOrderReflectsLatestCandidateContentTimestamp() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val expiresAt = now.plusSeconds(72 * 3600)

        // Zalo has an older message
        dao.insert(
            createEntity(
                sourceType = "ZALO",
                contentHash = "zalo-1",
                capturedAt = now.minusSeconds(200),
                messageTimestamp = now.minusSeconds(200),
                expiresAt = expiresAt,
                rawText = "Zalo initial"
            )
        )

        // Slack has a message at t - 100
        dao.insert(
            createEntity(
                sourceType = "SLACK",
                contentHash = "slack-1",
                capturedAt = now.minusSeconds(100),
                messageTimestamp = now.minusSeconds(100),
                expiresAt = expiresAt,
                rawText = "Slack message"
            )
        )

        var sourceOrder = dao.getSourceOrder(now).first()
        assertEquals(2, sourceOrder.size)
        assertEquals("SLACK", sourceOrder[0].sourceType)
        assertEquals("ZALO", sourceOrder[1].sourceType)

        // Insert a brand new message into Zalo at t - 10
        dao.insert(
            createEntity(
                sourceType = "ZALO",
                contentHash = "zalo-2",
                capturedAt = now.minusSeconds(10),
                messageTimestamp = now.minusSeconds(10),
                expiresAt = expiresAt,
                rawText = "Zalo newest"
            )
        )

        // Zalo should now be on top!
        sourceOrder = dao.getSourceOrder(now).first()
        assertEquals(2, sourceOrder.size)
        assertEquals("ZALO", sourceOrder[0].sourceType)
        assertEquals("SLACK", sourceOrder[1].sourceType)
    }

    @Test
    fun deleteExpiredRemovesOnlyExpiredMessages() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")

        val expiredMsg =
            createEntity(
                sourceType = "LINE",
                contentHash = "hash-exp",
                capturedAt = now.minusSeconds(80 * 3600),
                expiresAt = now.minusSeconds(1),
                rawText = "Already expired"
            )
        val validMsg =
            createEntity(
                sourceType = "LINE",
                contentHash = "hash-valid",
                capturedAt = now.minusSeconds(10 * 3600),
                expiresAt = now.plusSeconds(62 * 3600),
                rawText = "Still valid"
            )

        dao.insert(expiredMsg)
        dao.insert(validMsg)

        assertEquals(1, dao.countUnexpired(now))

        val deletedCount = dao.deleteExpired(now)
        assertEquals(1, deletedCount)

        val remaining = dao.getUnexpiredMessages(now).first()
        assertEquals(1, remaining.size)
        assertEquals("Still valid", remaining[0].rawText)
    }

    @Test
    fun deduplicationLookupsFindExpectedEntities() = runTest {
        val now = Instant.parse("2026-08-25T10:00:00Z")
        val entity =
            createEntity(
                sourceType = "GMAIL",
                sourcePackage = "com.google.android.gm",
                externalMessageId = "gmail-msg-001",
                notificationKey = "notif-001",
                contentHash = "content-hash-001",
                capturedAt = now,
                expiresAt = now.plusSeconds(72 * 3600),
                rawText = "Gmail deadline"
            )

        dao.insert(entity)

        assertNotNull(dao.findByContentHash("content-hash-001"))
        assertNull(dao.findByContentHash("unknown-hash"))

        assertNotNull(dao.findByExternalMessageId("GMAIL", "gmail-msg-001"))
        assertNull(dao.findByExternalMessageId("SLACK", "gmail-msg-001"))

        assertNotNull(dao.findByNotificationKey("GMAIL", "notif-001"))
        assertNull(dao.findByNotificationKey("ZALO", "notif-001"))
    }

    private fun createEntity(
        sourceType: String,
        contentHash: String,
        capturedAt: Instant,
        expiresAt: Instant,
        rawText: String,
        messageTimestamp: Instant? = null,
        sourcePackage: String? = null,
        externalMessageId: String? = null,
        notificationKey: String? = null
    ): CandidateMessageEntity = CandidateMessageEntity(
        id = 0,
        sourceType = sourceType,
        sourcePackage = sourcePackage,
        externalMessageId = externalMessageId,
        notificationKey = notificationKey,
        sender = "Test Sender",
        conversation = "Test Conversation",
        messageTimestamp = messageTimestamp,
        capturedAt = capturedAt,
        rawText = rawText,
        contentHash = contentHash,
        deadlineScore = 5,
        detectorVersion = "rules-1.0.0",
        matchedSignalIds = listOf("SIG_TEST"),
        strongRuleId = null,
        expiresAt = expiresAt
    )
}
