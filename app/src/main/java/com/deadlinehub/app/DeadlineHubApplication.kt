package com.deadlinehub.app

import android.app.Application
import androidx.work.Configuration
import com.deadlinehub.app.core.di.AppContainer
import com.deadlinehub.app.core.di.DefaultAppContainer

class DeadlineHubApplication :
    Application(),
    Configuration.Provider {
    val container: AppContainer by lazy {
        DefaultAppContainer.create(applicationContext)
    }

    override val workManagerConfiguration: Configuration
        get() =
            Configuration
                .Builder()
                .setWorkerFactory(container.workerFactory)
                .build()
}
