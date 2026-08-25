package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.SourceType
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenericNotificationExtractorTest {
    private val now = Instant.parse("2026-08-25T10:00:00Z")

    @Test
    fun `ignores unsupported package names`() {
        val data =
            RawNotificationData(
                packageName = "com.unsupported.game",
                postTime = now,
                title = "Reminder",
                text = "Deadline 5pm"
            )
        val extracted = GenericNotificationExtractor.extract(data)
        assertTrue(extracted.isEmpty())
    }

    @Test
    fun `ignores count-only summary notifications`() {
        val summary1 =
            RawNotificationData(
                packageName = "com.zing.zalo",
                postTime = now,
                title = "Zalo",
                text = "5 tin nhắn mới"
            )
        assertTrue(GenericNotificationExtractor.extract(summary1).isEmpty())

        val summary2 =
            RawNotificationData(
                packageName = "com.facebook.orca",
                postTime = now,
                title = "Messenger",
                text = "3 new messages",
                isSummary = true
            )
        assertTrue(GenericNotificationExtractor.extract(summary2).isEmpty())
    }

    @Test
    fun `extracts Zalo group title pattern`() {
        val data =
            RawNotificationData(
                packageName = "com.zing.zalo",
                notificationKey = "zalo-notif-1",
                postTime = now,
                title = "Huy > Team Android",
                text = "Mọi người nộp báo cáo trước 17h nhé."
            )
        val extracted = GenericNotificationExtractor.extract(data)
        assertEquals(1, extracted.size)
        val msg = extracted.first()
        assertEquals(SourceType.ZALO, msg.sourceType)
        assertEquals("Huy", msg.sender)
        assertEquals("Team Android", msg.conversation)
        assertEquals("Mọi người nộp báo cáo trước 17h nhé.", msg.rawText)
    }

    @Test
    fun `extracts MessagingStyle multiple messages`() {
        val data =
            RawNotificationData(
                packageName = "com.facebook.orca",
                notificationKey = "messenger-notif-1",
                postTime = now,
                conversationTitle = "Project X",
                messagingMessages =
                    listOf(
                        MessagingEntry(
                            sender = "Alice",
                            text = "Hello team",
                            timestamp = now.minusSeconds(60)
                        ),
                        MessagingEntry(
                            sender = "Bob",
                            text = "Please review before 5pm today",
                            timestamp = now
                        )
                    )
            )
        val extracted = GenericNotificationExtractor.extract(data)
        assertEquals(2, extracted.size)

        assertEquals("Alice", extracted[0].sender)
        assertEquals("Hello team", extracted[0].rawText)
        assertEquals("Project X", extracted[0].conversation)

        assertEquals("Bob", extracted[1].sender)
        assertEquals("Please review before 5pm today", extracted[1].rawText)
    }

    @Test
    fun `extracts BigTextStyle when available over standard text`() {
        val data =
            RawNotificationData(
                packageName = "com.Slack",
                notificationKey = "slack-notif-1",
                postTime = now,
                title = "Alice (Channel #general)",
                text = "Short text",
                bigText = "Long expanded text: Due date is tomorrow at noon."
            )
        val extracted = GenericNotificationExtractor.extract(data)
        assertEquals(1, extracted.size)
        assertEquals(
            "Long expanded text: Due date is tomorrow at noon.",
            extracted.first().rawText
        )
    }
}
