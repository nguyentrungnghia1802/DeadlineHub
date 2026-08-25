package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.RetentionPolicy
import com.deadlinehub.app.core.model.SourceError
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.core.time.AppClock
import com.deadlinehub.app.data.db.dao.GmailSyncStateDao
import com.deadlinehub.app.data.db.entity.GmailSyncStateEntity
import com.deadlinehub.app.data.source.notification.NotificationDeduplicator
import com.deadlinehub.app.domain.detector.DeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first

data class GmailSyncConfig(
    val firstSyncLookback: Duration = RetentionPolicy.RETENTION_DURATION,
    val overlap: Duration = Duration.ofMinutes(10)
)

sealed interface GmailSyncOutcome {
    data class Success(val scanned: Int, val accepted: Int, val completedAt: Instant) :
        GmailSyncOutcome

    data class RequiresAuthentication(val error: SourceError) : GmailSyncOutcome

    data class Retry(val error: SourceError) : GmailSyncOutcome

    data class Failure(val error: SourceError) : GmailSyncOutcome
}

class GmailSyncEngine(
    private val authorizationGateway: GmailAuthorizationGateway,
    private val apiClient: GmailApiClient,
    private val syncStateDao: GmailSyncStateDao,
    private val candidateRepository: CandidateRepository,
    private val deadlineDetector: DeadlineDetector,
    private val clock: AppClock,
    private val config: GmailSyncConfig = GmailSyncConfig()
) {
    suspend fun sync(): GmailSyncOutcome {
        val session = authorizationGateway.currentSession()
            ?: return GmailSyncOutcome.RequiresAuthentication(SourceError.AuthenticationRequired())
        val now = clock.now()
        if (session.expiresAt?.let { !now.isBefore(it) } == true) {
            return GmailSyncOutcome.RequiresAuthentication(SourceError.AuthenticationRequired())
        }
        val previous = syncStateDao.getState(session.accountId).first()
        val boundary =
            previous?.lastSuccessfulSyncAt?.minus(config.overlap)
                ?: now.minus(config.firstSyncLookback)
        val query = "after:${boundary.epochSecond}"

        var pageToken: String? = null
        var scanned = 0
        var accepted = 0
        while (true) {
            when (
                val pageResult = apiClient.listMessageIds(
                    session.accessToken,
                    query,
                    pageToken
                )
            ) {
                is GmailApiResult.Failure -> return pageResult.toOutcome()

                is GmailApiResult.Success -> {
                    for (messageId in pageResult.value.messageIds) {
                        scanned++
                        if (candidateRepository.findByExternalMessageId(
                                SourceType.GMAIL,
                                messageId
                            ) !=
                            null
                        ) {
                            continue
                        }
                        when (
                            val messageResult =
                                apiClient.getMessage(session.accessToken, messageId)
                        ) {
                            is GmailApiResult.Failure -> return messageResult.toOutcome()

                            is GmailApiResult.Success -> {
                                val normalized =
                                    GmailMimeParser.parse(messageResult.value).toNormalized(now)
                                if (NotificationDeduplicator.isDuplicate(
                                        normalized,
                                        candidateRepository
                                    )
                                ) {
                                    continue
                                }
                                val detection = deadlineDetector.detect(normalized.rawText)
                                if (!detection.accepted) continue
                                val candidate =
                                    CandidateMessage(
                                        sourceType = SourceType.GMAIL,
                                        sourcePackage = normalized.sourcePackage,
                                        externalMessageId = normalized.externalMessageId,
                                        sender = normalized.sender,
                                        conversation = normalized.conversation,
                                        messageTimestamp = normalized.sentAt,
                                        capturedAt = normalized.capturedAt,
                                        rawText = normalized.rawText,
                                        contentHash = normalized.payloadFingerprint,
                                        deadlineScore = detection.score,
                                        detectorVersion = detection.detectorVersion,
                                        matchedSignalIds = detection.matchedSignalIds,
                                        strongRuleId = detection.strongRuleId,
                                        expiresAt = RetentionPolicy.computeExpiry(
                                            normalized.capturedAt
                                        )
                                    )
                                candidateRepository.saveCandidate(candidate)
                                accepted++
                            }
                        }
                    }
                    pageToken = pageResult.value.nextPageToken
                    if (pageToken == null) break
                }
            }
        }

        syncStateDao.upsert(
            GmailSyncStateEntity(
                accountId = session.accountId,
                authenticated = true,
                lastSuccessfulSyncAt = now,
                queryBoundary = boundary.toString()
            )
        )
        return GmailSyncOutcome.Success(scanned, accepted, now)
    }

    private fun GmailApiResult.Failure.toOutcome(): GmailSyncOutcome = when (error) {
        is SourceError.AuthenticationRequired -> GmailSyncOutcome.RequiresAuthentication(error)

        is SourceError.NetworkUnavailable,
        is SourceError.RateLimited -> GmailSyncOutcome.Retry(error)

        else -> GmailSyncOutcome.Failure(error)
    }
}
