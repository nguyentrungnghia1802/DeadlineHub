package com.deadlinehub.app.domain.repository

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository contract for managing candidate messages and source groups.
 */
interface CandidateRepository {
    fun getSourceGroups(): Flow<List<SourceGroup>>

    fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>>

    suspend fun saveCandidate(candidate: CandidateMessage): Long

    suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long>

    suspend fun findByContentHash(contentHash: String): CandidateMessage?

    suspend fun findByExternalMessageId(
        sourceType: SourceType,
        externalMessageId: String
    ): CandidateMessage?

    suspend fun findByNotificationKey(
        sourceType: SourceType,
        notificationKey: String
    ): CandidateMessage?

    suspend fun deleteExpiredCandidates(): Int

    suspend fun deleteCandidateById(id: Long): Boolean
}
