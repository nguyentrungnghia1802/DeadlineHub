package com.deadlinehub.app.core.model

/**
 * Enumeration of all message source providers recognized by DeadlineHub.
 */
enum class SourceType(val displayName: String) {
    ZALO("Zalo"),
    MESSENGER("Messenger"),
    LINE("LINE"),
    SLACK("Slack"),
    WEBEX("Webex"),
    ASANA("Asana"),
    GMAIL("Gmail"),
    UNKNOWN("Unknown");

    val isSupported: Boolean
        get() = this != UNKNOWN

    val isNotificationBacked: Boolean
        get() = this in NOTIFICATION_BACKED_SOURCES

    val isApiBacked: Boolean
        get() = this == GMAIL

    companion object {
        val NOTIFICATION_BACKED_SOURCES: Set<SourceType> =
            setOf(ZALO, MESSENGER, LINE, SLACK, WEBEX, ASANA)

        val ALL_SUPPORTED: Set<SourceType> =
            setOf(ZALO, MESSENGER, LINE, SLACK, WEBEX, ASANA, GMAIL)

        val SUPPORTED_IN_DISPLAY_ORDER: List<SourceType> =
            listOf(ZALO, MESSENGER, LINE, SLACK, WEBEX, ASANA, GMAIL)
    }
}
