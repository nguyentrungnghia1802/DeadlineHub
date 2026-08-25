package com.deadlinehub.app.data.source.notification

import android.app.Notification
import android.os.Build
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.deadlinehub.app.core.model.NormalizedMessage
import com.deadlinehub.app.data.source.SourceRegistry
import java.time.Instant

/**
 * Extracts source-agnostic NormalizedMessages from RawNotificationData or StatusBarNotification.
 */
object GenericNotificationExtractor {
    fun extract(data: RawNotificationData): List<NormalizedMessage> {
        val sourceType = SourceRegistry.getSourceTypeForPackage(data.packageName)
        if (!sourceType.isSupported || !sourceType.isNotificationBacked) {
            return emptyList()
        }

        val profile = SourceNotificationProfile.forSourceType(sourceType)
        if (profile.isCountOnlySummary(data)) {
            return emptyList()
        }

        // 1. MessagingStyle entries
        if (data.messagingMessages.isNotEmpty()) {
            return data.messagingMessages.mapNotNull { entry ->
                val rawText = entry.text?.trim()
                if (rawText.isNullOrBlank()) {
                    null
                } else {
                    val fingerprint =
                        NotificationDeduplicator.computeFingerprint(
                            sourceTypeName = sourceType.name,
                            conversation = data.conversationTitle ?: data.subText,
                            sender = entry.sender ?: data.title,
                            rawText = rawText
                        )

                    NormalizedMessage(
                        sourceType = sourceType,
                        sourcePackage = data.packageName,
                        externalMessageId = null,
                        notificationKey = data.notificationKey,
                        sender = entry.sender ?: data.title,
                        conversation = data.conversationTitle ?: data.subText,
                        sentAt = entry.timestamp ?: data.postTime,
                        capturedAt = data.postTime,
                        rawText = rawText,
                        payloadFingerprint = fingerprint
                    )
                }
            }
        }

        // 2. Standard / BigText / TextLines extraction
        val rawText =
            when {
                !data.bigText.isNullOrBlank() -> data.bigText.trim()
                !data.text.isNullOrBlank() -> data.text.trim()
                data.textLines.isNotEmpty() -> data.textLines.joinToString("\n").trim()
                else -> null
            }

        if (rawText.isNullOrBlank()) {
            return emptyList()
        }

        val context = profile.extractContext(data)
        val fingerprint =
            NotificationDeduplicator.computeFingerprint(
                sourceTypeName = sourceType.name,
                conversation = context.conversation,
                sender = context.sender,
                rawText = rawText
            )

        val message =
            NormalizedMessage(
                sourceType = sourceType,
                sourcePackage = data.packageName,
                externalMessageId = null,
                notificationKey = data.notificationKey,
                sender = context.sender,
                conversation = context.conversation,
                sentAt = data.postTime,
                capturedAt = data.postTime,
                rawText = rawText,
                payloadFingerprint = fingerprint
            )

        return listOf(message)
    }

    fun fromStatusBarNotification(sbn: StatusBarNotification): RawNotificationData {
        val notification = sbn.notification
        val extras = notification.extras

        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()
        val conversationTitle =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                extras?.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
            } else {
                null
            }

        val textLines =
            extras?.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
                ?.mapNotNull { it?.toString() }
                ?: emptyList()

        val messagingStyle =
            NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(
                notification
            )
        val messagingEntries =
            messagingStyle?.messages?.map { msg ->
                MessagingEntry(
                    sender = msg.person?.name?.toString(),
                    text = msg.text?.toString(),
                    timestamp = Instant.ofEpochMilli(msg.timestamp)
                )
            } ?: emptyList()

        val isSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0

        return RawNotificationData(
            packageName = sbn.packageName,
            notificationKey = sbn.key,
            postTime = Instant.ofEpochMilli(sbn.postTime),
            title = title,
            text = text,
            bigText = bigText,
            textLines = textLines,
            subText = subText,
            conversationTitle = conversationTitle,
            messagingMessages = messagingEntries,
            isSummary = isSummary
        )
    }
}
