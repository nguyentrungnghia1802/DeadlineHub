package com.deadlinehub.app.data.source.notification

import java.time.Instant

/**
 * Structured entry extracted from a MessagingStyle notification.
 */
data class MessagingEntry(val sender: String?, val text: String?, val timestamp: Instant?)

/**
 * An abstraction of incoming notification data, decoupling Android's StatusBarNotification
 * from extraction logic so the entire ingestion pipeline is testable with synthetic fixtures.
 */
data class RawNotificationData(
    val packageName: String,
    val notificationKey: String? = null,
    val postTime: Instant,
    val title: String? = null,
    val text: String? = null,
    val bigText: String? = null,
    val textLines: List<String> = emptyList(),
    val subText: String? = null,
    val conversationTitle: String? = null,
    val messagingMessages: List<MessagingEntry> = emptyList(),
    val isSummary: Boolean = false
)
