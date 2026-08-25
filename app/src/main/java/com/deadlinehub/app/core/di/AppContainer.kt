package com.deadlinehub.app.core.di

import android.content.Context
import com.deadlinehub.app.core.logging.AndroidRedactedLogger
import com.deadlinehub.app.core.logging.RedactedLogger
import com.deadlinehub.app.core.time.AppClock
import com.deadlinehub.app.core.time.SystemAppClock
import com.deadlinehub.app.data.db.DatabaseFactory
import com.deadlinehub.app.data.db.DeadlineHubDatabase
import com.deadlinehub.app.data.repository.RoomCandidateRepository
import com.deadlinehub.app.data.source.gmail.GmailAccountController
import com.deadlinehub.app.data.source.gmail.GmailAuthorizationGateway
import com.deadlinehub.app.data.source.gmail.GmailSyncEngine
import com.deadlinehub.app.data.source.gmail.HttpGmailApiClient
import com.deadlinehub.app.data.source.gmail.UnconfiguredGmailAuthorizationGateway
import com.deadlinehub.app.data.source.notification.NotificationIngestionPipeline
import com.deadlinehub.app.domain.detector.DeadlineDetector
import com.deadlinehub.app.domain.detector.RuleBasedDeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository
import com.deadlinehub.app.worker.AssistedWorkerFactory
import com.deadlinehub.app.worker.CleanupWorker
import com.deadlinehub.app.worker.DeadlineHubWorkerFactory
import com.deadlinehub.app.worker.GmailSyncWorker

interface AppContainer {
    val logger: RedactedLogger
    val clock: AppClock
    val database: DeadlineHubDatabase
    val databaseFactory: DatabaseFactory
    val candidateRepository: CandidateRepository
    val deadlineDetector: DeadlineDetector
    val notificationPipeline: NotificationIngestionPipeline
    val gmailAuthorizationGateway: GmailAuthorizationGateway
    val gmailSyncEngine: GmailSyncEngine
    val gmailAccountController: GmailAccountController
    val workerFactory: DeadlineHubWorkerFactory
}

class DefaultAppContainer private constructor(private val applicationContext: Context) :
    AppContainer {
    override val logger: RedactedLogger = AndroidRedactedLogger()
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

    override val gmailAuthorizationGateway: GmailAuthorizationGateway by lazy {
        UnconfiguredGmailAuthorizationGateway()
    }

    override val gmailSyncEngine: GmailSyncEngine by lazy {
        GmailSyncEngine(
            authorizationGateway = gmailAuthorizationGateway,
            apiClient = HttpGmailApiClient(),
            syncStateDao = database.gmailSyncStateDao(),
            candidateRepository = candidateRepository,
            deadlineDetector = deadlineDetector,
            clock = clock
        )
    }

    override val gmailAccountController: GmailAccountController by lazy {
        GmailAccountController(
            authorizationGateway = gmailAuthorizationGateway,
            syncStateDao = database.gmailSyncStateDao(),
            syncEngine = gmailSyncEngine
        )
    }

    override val workerFactory: DeadlineHubWorkerFactory by lazy {
        DeadlineHubWorkerFactory(
            factories =
                mapOf(
                    GmailSyncWorker::class.java.name to
                        AssistedWorkerFactory { context, parameters ->
                            GmailSyncWorker(context, parameters)
                        },
                    CleanupWorker::class.java.name to
                        AssistedWorkerFactory { context, parameters ->
                            CleanupWorker(context, parameters)
                        }
                )
        )
    }

    companion object {
        fun create(context: Context): DefaultAppContainer =
            DefaultAppContainer(context.applicationContext)
    }
}
