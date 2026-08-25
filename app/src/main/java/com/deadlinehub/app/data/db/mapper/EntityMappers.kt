package com.deadlinehub.app.data.db.mapper

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceStatus
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.db.entity.CandidateMessageEntity
import com.deadlinehub.app.data.db.entity.SourceStateEntity

fun CandidateMessageEntity.toDomainModel(): CandidateMessage = CandidateMessage(
    id = id,
    sourceType = runCatching {
        SourceType.valueOf(sourceType)
    }.getOrDefault(SourceType.UNKNOWN),
    sourcePackage = sourcePackage,
    externalMessageId = externalMessageId,
    notificationKey = notificationKey,
    sender = sender,
    conversation = conversation,
    messageTimestamp = messageTimestamp,
    capturedAt = capturedAt,
    rawText = rawText,
    contentHash = contentHash,
    deadlineScore = deadlineScore,
    detectorVersion = detectorVersion,
    matchedSignalIds = matchedSignalIds,
    strongRuleId = strongRuleId,
    expiresAt = expiresAt
)

fun CandidateMessage.toEntity(): CandidateMessageEntity = CandidateMessageEntity(
    id = id,
    sourceType = sourceType.name,
    sourcePackage = sourcePackage,
    externalMessageId = externalMessageId,
    notificationKey = notificationKey,
    sender = sender,
    conversation = conversation,
    messageTimestamp = messageTimestamp,
    capturedAt = capturedAt,
    rawText = rawText,
    contentHash = contentHash,
    deadlineScore = deadlineScore,
    detectorVersion = detectorVersion,
    matchedSignalIds = matchedSignalIds,
    strongRuleId = strongRuleId,
    expiresAt = expiresAt
)

fun SourceStateEntity.toDomainModel(): SourceStatus = SourceStatus(
    sourceType = runCatching {
        SourceType.valueOf(sourceType)
    }.getOrDefault(SourceType.UNKNOWN),
    isEnabled = isEnabled,
    lastContentUpdateAt = lastContentUpdateAt,
    lastSuccessfulSyncAt = lastSuccessfulSyncAt,
    lastFailedSyncAt = lastFailedSyncAt,
    lastErrorCode = lastErrorCode
)

fun SourceStatus.toEntity(): SourceStateEntity = SourceStateEntity(
    sourceType = sourceType.name,
    isEnabled = isEnabled,
    lastContentUpdateAt = lastContentUpdateAt,
    lastSuccessfulSyncAt = lastSuccessfulSyncAt,
    lastFailedSyncAt = lastFailedSyncAt,
    lastErrorCode = lastErrorCode
)
