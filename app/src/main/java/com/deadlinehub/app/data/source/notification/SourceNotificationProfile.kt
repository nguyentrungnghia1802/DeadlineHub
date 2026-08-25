package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.SourceType

/**
 * Extracted sender and conversation labels.
 */
data class ExtractedContext(val sender: String?, val conversation: String?)

/**
 * Source-specific parsing profile to handle idiosyncratic notification formats.
 */
interface SourceNotificationProfile {
    fun extractContext(data: RawNotificationData): ExtractedContext

    fun isCountOnlySummary(data: RawNotificationData): Boolean {
        if (data.isSummary) return true
        val combined = "${data.title ?: ""} ${data.text ?: ""}".trim().lowercase()
        return SUMMARY_COUNT_REGEX.containsMatchIn(combined)
    }

    companion object {
        private val SUMMARY_COUNT_REGEX =
            (
                "(?:\\b\\d+\\s+(?:tin\\s+nhắn\\s+mới|tin\\s+nhắn|new\\s+messages?|messages?)\\b|" +
                    "^\\d+\\s+new\\s+messages$)"
                ).toRegex()

        fun forSourceType(sourceType: SourceType): SourceNotificationProfile = when (sourceType) {
            SourceType.ZALO -> ZaloNotificationProfile
            SourceType.MESSENGER -> MessengerNotificationProfile
            SourceType.LINE -> LineNotificationProfile
            SourceType.SLACK -> SlackNotificationProfile
            SourceType.WEBEX -> WebexNotificationProfile
            SourceType.ASANA -> AsanaNotificationProfile
            else -> GenericNotificationProfile
        }
    }
}

object GenericNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText
    )
}

object ZaloNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext {
        val title = data.title?.trim()
        // Zalo group format: "Sender > GroupName" or "GroupName (Sender)"
        if (title != null && title.contains(" > ")) {
            val parts = title.split(" > ", limit = 2)
            return ExtractedContext(sender = parts[0].trim(), conversation = parts[1].trim())
        }
        return ExtractedContext(
            sender = title,
            conversation = data.conversationTitle ?: data.subText
        )
    }
}

object MessengerNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText
    )
}

object LineNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText
    )
}

object SlackNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText
    )
}

object WebexNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText
    )
}

object AsanaNotificationProfile : SourceNotificationProfile {
    override fun extractContext(data: RawNotificationData): ExtractedContext = ExtractedContext(
        sender = data.title,
        conversation = data.conversationTitle ?: data.subText ?: "Asana"
    )
}
