package com.deadlinehub.app.data.source.notification

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Helper to query notification listener access status and build intent to system settings.
 */
object NotificationAccessHelper {
    fun isNotificationAccessGranted(context: Context): Boolean {
        val enabledPackages = NotificationManagerCompat.getEnabledListenerPackages(context)
        return enabledPackages.contains(context.packageName)
    }

    fun isListenerConnected(): Boolean = DeadlineHubNotificationListenerService.isConnected

    fun getSettingsIntent(context: Context): Intent {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        // Highlight specific component if supported on newer Android versions
        val componentName =
            ComponentName(
                context,
                DeadlineHubNotificationListenerService::class.java
            ).flattenToString()
        intent.putExtra(":settings:fragment_args_key", componentName)
        return intent
    }
}
