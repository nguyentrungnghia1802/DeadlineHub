package com.deadlinehub.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.deadlinehub.app.DeadlineHubApplication
import com.deadlinehub.app.data.source.gmail.GmailSyncOutcome

class GmailSyncWorker(appContext: Context, workerParameters: WorkerParameters) :
    CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        val controller =
            (applicationContext as DeadlineHubApplication).container.gmailAccountController
        val logger = (applicationContext as DeadlineHubApplication).container.logger
        return when (controller.syncNow()) {
            is GmailSyncOutcome.Success,
            is GmailSyncOutcome.RequiresAuthentication,
            is GmailSyncOutcome.Failure -> {
                logger.debug("gmail_sync_finished")
                Result.success()
            }

            is GmailSyncOutcome.Retry -> {
                logger.debug("gmail_sync_retry")
                Result.retry()
            }
        }
    }
}
