package com.deadlinehub.app.core.di

import android.content.Context
import com.deadlinehub.app.data.db.DatabaseFactory
import com.deadlinehub.app.worker.DeadlineHubWorkerFactory

interface AppContainer {
    val databaseFactory: DatabaseFactory
    val workerFactory: DeadlineHubWorkerFactory
}

class DefaultAppContainer private constructor(private val applicationContext: Context) :
    AppContainer {
    override val databaseFactory: DatabaseFactory = DatabaseFactory(applicationContext)

    override val workerFactory: DeadlineHubWorkerFactory = DeadlineHubWorkerFactory()

    companion object {
        fun create(context: Context): DefaultAppContainer =
            DefaultAppContainer(context.applicationContext)
    }
}
