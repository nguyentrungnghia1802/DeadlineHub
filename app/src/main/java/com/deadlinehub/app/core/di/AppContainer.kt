package com.deadlinehub.app.core.di

import android.content.Context
import com.deadlinehub.app.core.time.AppClock
import com.deadlinehub.app.core.time.SystemAppClock
import com.deadlinehub.app.data.db.DatabaseFactory
import com.deadlinehub.app.data.db.DeadlineHubDatabase
import com.deadlinehub.app.data.repository.RoomCandidateRepository
import com.deadlinehub.app.data.source.notification.NotificationIngestionPipeline
import com.deadlinehub.app.domain.detector.DeadlineDetector
import com.deadlinehub.app.domain.detector.RuleBasedDeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository
import com.deadlinehub.app.worker.DeadlineHubWorkerFactory

interface AppContainer {
    val clock: AppClock
    val database: DeadlineHubDatabase
    val databaseFactory: DatabaseFactory
    val candidateRepository: CandidateRepository
    val deadlineDetector: DeadlineDetector
    val notificationPipeline: NotificationIngestionPipeline
    val workerFactory: DeadlineHubWorkerFactory
}

class DefaultAppContainer private constructor(private val applicationContext: Context) :
    AppContainer {
    override val clock: AppClock = SystemAppClock()

    override val databaseFactory: DatabaseFactory = DatabaseFactory(applicationContext)

    override val database: DeadlineHubDatabase by lazy {
        databaseFactory
            .create(DeadlineHubDatabase::class.java, DeadlineHubDatabase.DATABASE_NAME)
            .build()
    }

    override val candidateRepository: CandidateRepository by lazy {
        RoomCandidateRepository(
            candidateMessageDao = database.candidateMessageDao(),
            clock = clock
        )
    }

    override val deadlineDetector: DeadlineDetector by lazy {
        RuleBasedDeadlineDetector()
    }

    override val notificationPipeline: NotificationIngestionPipeline by lazy {
        NotificationIngestionPipeline(
            candidateRepository = candidateRepository,
            deadlineDetector = deadlineDetector,
            clock = clock
        )
    }

    override val workerFactory: DeadlineHubWorkerFactory = DeadlineHubWorkerFactory()

    companion object {
        fun create(context: Context): DefaultAppContainer =
            DefaultAppContainer(context.applicationContext)
    }
}
