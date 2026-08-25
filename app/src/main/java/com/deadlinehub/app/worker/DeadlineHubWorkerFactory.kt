package com.deadlinehub.app.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters

fun interface AssistedWorkerFactory {
    fun create(applicationContext: Context, workerParameters: WorkerParameters): ListenableWorker
}

class DeadlineHubWorkerFactory(factories: Map<String, AssistedWorkerFactory> = emptyMap()) :
    WorkerFactory() {
    private val factoriesByClassName = factories.toMap()

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? =
        factoriesByClassName[workerClassName]?.create(appContext, workerParameters)

    internal fun hasFactory(workerClassName: String): Boolean =
        workerClassName in factoriesByClassName
}
