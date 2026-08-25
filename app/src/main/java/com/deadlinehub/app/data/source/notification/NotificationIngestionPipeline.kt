package com.deadlinehub.app.data.source.notification

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.RetentionPolicy
import com.deadlinehub.app.core.time.AppClock
import com.deadlinehub.app.domain.detector.DeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository

/**
 * End-to-end processing pipeline for incoming notification data.
 *
 * Extracts normalized messages, filters duplicates against the repository,
 * runs the deadline detector, applies the 72h retention policy, and persists accepted candidates.
 */
class NotificationIngestionPipeline(
    private val candidateRepository: CandidateRepository,
    private val deadlineDetector: DeadlineDetector,
    private val clock: AppClock
) {
    suspend fun processNotification(data: RawNotificationData): List<CandidateMessage> {
        val normalizedMessages = GenericNotificationExtractor.extract(data)
        if (normalizedMessages.isEmpty()) return emptyList()

        val savedCandidates = mutableListOf<CandidateMessage>()

        for (message in normalizedMessages) {
            // 1. Deduplication check
            if (NotificationDeduplicator.isDuplicate(message, candidateRepository)) {
                continue
            }

            // 2. Deadline detection
            val detectionResult = deadlineDetector.detect(message.rawText)
            if (!detectionResult.accepted) {
                continue
            }

            // 3. Construct CandidateMessage with 72-hour retention
            val candidate =
                CandidateMessage(
                    id = 0,
                    sourceType = message.sourceType,
                    sourcePackage = message.sourcePackage,
                    externalMessageId = message.externalMessageId,
                    notificationKey = message.notificationKey,
                    sender = message.sender,
                    conversation = message.conversation,
                    messageTimestamp = message.sentAt,
                    capturedAt = message.capturedAt,
                    rawText = message.rawText,
                    contentHash = message.payloadFingerprint,
                    deadlineScore = detectionResult.score,
                    detectorVersion = detectionResult.detectorVersion,
                    matchedSignalIds = detectionResult.matchedSignalIds,
                    strongRuleId = detectionResult.strongRuleId,
                    expiresAt = RetentionPolicy.computeExpiry(message.capturedAt)
                )

            val newId = candidateRepository.saveCandidate(candidate)
            savedCandidates.add(candidate.copy(id = newId))
        }

        return savedCandidates
    }
}
