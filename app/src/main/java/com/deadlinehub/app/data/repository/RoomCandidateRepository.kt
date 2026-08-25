package com.deadlinehub.app.data.repository

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.core.time.AppClock
import com.deadlinehub.app.data.db.dao.CandidateMessageDao
import com.deadlinehub.app.data.db.mapper.toDomainModel
import com.deadlinehub.app.data.db.mapper.toEntity
import com.deadlinehub.app.domain.repository.CandidateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomCandidateRepository(
    private val candidateMessageDao: CandidateMessageDao,
    private val clock: AppClock
) : CandidateRepository {
    override fun getSourceGroups(): Flow<List<SourceGroup>> {
        val now = clock.now()
        return combine(
            candidateMessageDao.getSourceOrder(now),
            candidateMessageDao.getUnexpiredMessages(now)
        ) { sourceOrders, allMessages ->
            val messagesBySource =
                allMessages
                    .map { it.toDomainModel() }
                    .groupBy { it.sourceType }

            sourceOrders.mapNotNull { orderRow ->
                val sourceType =
                    runCatching { SourceType.valueOf(orderRow.sourceType) }
                        .getOrDefault(SourceType.UNKNOWN)
                val messages = messagesBySource[sourceType]
                if (!messages.isNullOrEmpty()) {
                    SourceGroup(
                        sourceType = sourceType,
                        lastContentUpdateAt = orderRow.lastContentUpdateAt,
                        messages = messages
                    )
                } else {
                    null
                }
            }
        }
    }

    override fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>> =
        candidateMessageDao.getUnexpiredMessagesForSource(sourceType.name, clock.now())
            .map { entities -> entities.map { it.toDomainModel() } }

    override suspend fun saveCandidate(candidate: CandidateMessage): Long {
        val entity = candidate.toEntity()
        return candidateMessageDao.insert(entity)
    }

    override suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long> {
        val entities = candidates.map { it.toEntity() }
        return candidateMessageDao.insertAll(entities)
    }

    override suspend fun findByContentHash(contentHash: String): CandidateMessage? =
        candidateMessageDao.findByContentHash(contentHash)?.toDomainModel()

    override suspend fun findByExternalMessageId(
        sourceType: SourceType,
        externalMessageId: String
    ): CandidateMessage? = candidateMessageDao.findByExternalMessageId(
        sourceType.name,
        externalMessageId
    )?.toDomainModel()

    override suspend fun findByNotificationKey(
        sourceType: SourceType,
        notificationKey: String
    ): CandidateMessage? =
        candidateMessageDao.findByNotificationKey(sourceType.name, notificationKey)?.toDomainModel()

    override suspend fun deleteExpiredCandidates(): Int =
        candidateMessageDao.deleteExpired(clock.now())

    override suspend fun deleteCandidateById(id: Long): Boolean =
        candidateMessageDao.deleteById(id) > 0
}
