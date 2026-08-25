package com.deadlinehub.app.data.source.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.deadlinehub.app.DeadlineHubApplication
import com.deadlinehub.app.data.source.SourceRegistry
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android NotificationListenerService that listens for notifications from supported sources.
 *
 * Runs non-blocking background processing via coroutines, catches all errors safely,
 * and never cancels or alters incoming notifications.
 */
class DeadlineHubNotificationListenerService : NotificationListenerService() {
    private val serviceScope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Default +
                CoroutineExceptionHandler { _, throwable ->
                    logger.error("notification_listener_scope_failure", throwable)
                }
        )

    private val logger by lazy {
        (application as DeadlineHubApplication).container.logger
    }

    private val pipeline: NotificationIngestionPipeline by lazy {
        (application as DeadlineHubApplication).container.notificationPipeline
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return

        val packageName = sbn.packageName
        if (!SourceRegistry.isSupportedPackage(packageName)) {
            return
        }

        val rawData =
            runCatching {
                GenericNotificationExtractor.fromStatusBarNotification(sbn)
            }.getOrNull() ?: return

        serviceScope.launch {
            runCatching {
                pipeline.processNotification(rawData)
            }.onFailure { throwable ->
                logger.error("notification_ingest_failure", throwable)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // No-op: active notification dismissals do not delete persisted candidates
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        @Volatile
        var isConnected: Boolean = false
            private set
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        isConnected = false
    }
}
