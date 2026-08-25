package com.deadlinehub.app.data.source

import com.deadlinehub.app.core.model.SourceType

/**
 * Metadata for UI presentation and integration properties of a source.
 */
data class SourceMetadata(
    val sourceType: SourceType,
    val displayName: String,
    val isNotificationBacked: Boolean,
    val isApiBacked: Boolean
)

/**
 * Centralized registry for supported application package mappings and source metadata.
 *
 * Avoids hardcoding package identifiers across UI and domain logic.
 */
object SourceRegistry {
    private val PACKAGE_TO_SOURCE: Map<String, SourceType> =
        mapOf(
            // Zalo
            "com.zing.zalo" to SourceType.ZALO,

            // Messenger
            "com.facebook.orca" to SourceType.MESSENGER,
            "com.facebook.mlite" to SourceType.MESSENGER,

            // LINE
            "jp.naver.line.android" to SourceType.LINE,

            // Slack
            "com.Slack" to SourceType.SLACK,
            "com.slack" to SourceType.SLACK,

            // Webex
            "com.cisco.wx2.android" to SourceType.WEBEX,

            // Asana
            "com.asana.app" to SourceType.ASANA,

            // Gmail (Notification and API backed)
            "com.google.android.gm" to SourceType.GMAIL
        )

    private val SOURCE_METADATA: Map<SourceType, SourceMetadata> =
        mapOf(
            SourceType.ZALO to
                SourceMetadata(
                    sourceType = SourceType.ZALO,
                    displayName = "Zalo",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.MESSENGER to
                SourceMetadata(
                    sourceType = SourceType.MESSENGER,
                    displayName = "Messenger",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.LINE to
                SourceMetadata(
                    sourceType = SourceType.LINE,
                    displayName = "LINE",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.SLACK to
                SourceMetadata(
                    sourceType = SourceType.SLACK,
                    displayName = "Slack",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.WEBEX to
                SourceMetadata(
                    sourceType = SourceType.WEBEX,
                    displayName = "Webex",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.ASANA to
                SourceMetadata(
                    sourceType = SourceType.ASANA,
                    displayName = "Asana",
                    isNotificationBacked = true,
                    isApiBacked = false
                ),
            SourceType.GMAIL to
                SourceMetadata(
                    sourceType = SourceType.GMAIL,
                    displayName = "Gmail",
                    isNotificationBacked = false,
                    isApiBacked = true
                ),
            SourceType.UNKNOWN to
                SourceMetadata(
                    sourceType = SourceType.UNKNOWN,
                    displayName = "Unknown",
                    isNotificationBacked = false,
                    isApiBacked = false
                )
        )

    fun getSourceTypeForPackage(packageName: String?): SourceType {
        if (packageName == null) return SourceType.UNKNOWN
        return PACKAGE_TO_SOURCE[packageName] ?: SourceType.UNKNOWN
    }

    fun isSupportedPackage(packageName: String?): Boolean {
        val type = getSourceTypeForPackage(packageName)
        return type != SourceType.UNKNOWN && type.isSupported
    }

    fun getSupportedPackages(): Set<String> = PACKAGE_TO_SOURCE.keys

    fun getMetadata(sourceType: SourceType): SourceMetadata =
        SOURCE_METADATA[sourceType] ?: SourceMetadata(
            sourceType = sourceType,
            displayName = sourceType.name,
            isNotificationBacked = sourceType.isNotificationBacked,
            isApiBacked = sourceType.isApiBacked
        )
}
