package com.deadlinehub.app

import android.app.Application
import androidx.work.Configuration
import com.deadlinehub.app.core.di.AppContainer
import com.deadlinehub.app.core.di.DefaultAppContainer
import com.deadlinehub.app.worker.CleanupScheduler
import com.deadlinehub.app.worker.GmailWorkScheduler

class DeadlineHubApplication :
    Application(),
    Configuration.Provider {
    val container: AppContainer by lazy {
        DefaultAppContainer.create(applicationContext)
    }

    override fun onCreate() {
        super.onCreate()
        runCatching {
            GmailWorkScheduler.schedulePeriodic(this)
            CleanupScheduler.schedulePeriodic(this)
        }
    }

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(container.workerFactory)
                .build()
}
