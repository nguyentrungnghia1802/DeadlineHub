package com.deadlinehub.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.deadlinehub.app.DeadlineHubApplication

class CleanupWorker(appContext: Context, workerParameters: WorkerParameters) :
    CoroutineWorker(appContext, workerParameters) {
    override suspend fun doWork(): Result {
        (applicationContext as DeadlineHubApplication).container.candidateRepository
            .deleteExpiredCandidates()
        return Result.success()
    }
}
