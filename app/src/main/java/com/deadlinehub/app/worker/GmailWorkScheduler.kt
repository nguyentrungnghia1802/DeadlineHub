package com.deadlinehub.app.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object GmailWorkScheduler {
    const val PERIODIC_WORK_NAME = "gmail-periodic-sync"
    const val MANUAL_WORK_NAME = "gmail-manual-sync"

    fun schedulePeriodic(context: Context) {
        val request =
            PeriodicWorkRequestBuilder<GmailSyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(networkConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun enqueueManual(context: Context) {
        val request =
            OneTimeWorkRequestBuilder<GmailSyncWorker>()
                .setConstraints(networkConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            MANUAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(PERIODIC_WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(MANUAL_WORK_NAME)
    }

    private fun networkConstraints(): Constraints =
        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
}

object CleanupScheduler {
    const val PERIODIC_WORK_NAME = "retention-cleanup"
    const val OPPORTUNISTIC_WORK_NAME = "retention-cleanup-opportunistic"

    fun schedulePeriodic(context: Context) {
        val request =
            PeriodicWorkRequestBuilder<CleanupWorker>(24, TimeUnit.HOURS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun enqueueOpportunistic(context: Context) {
        val request =
            OneTimeWorkRequestBuilder<CleanupWorker>()
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            OPPORTUNISTIC_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }
}
