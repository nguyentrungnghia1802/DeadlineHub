package com.deadlinehub.app.feature.inbox

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModelTest {
    @Test
    fun `new repository ordering is reflected in content state`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val groups = MutableStateFlow<List<SourceGroup>>(emptyList())
            val viewModel = InboxViewModel(FakeCandidateRepository(groups), FixedAccessReader(true))

            groups.value = listOf(sourceGroup(SourceType.ZALO, "2026-08-26T10:00:00Z"))
            assertEquals(
                listOf(SourceType.ZALO),
                (viewModel.uiState.value as InboxUiState.Content).groups.map { it.sourceType }
            )

            groups.value = listOf(
                sourceGroup(SourceType.GMAIL, "2026-08-26T11:00:00Z"),
                sourceGroup(SourceType.ZALO, "2026-08-26T10:00:00Z")
            )
            assertEquals(
                listOf(SourceType.GMAIL, SourceType.ZALO),
                (viewModel.uiState.value as InboxUiState.Content).groups.map { it.sourceType }
            )
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FixedAccessReader(private val granted: Boolean) : NotificationAccessStateReader {
        override fun isGranted(): Boolean = granted
    }

    private class FakeCandidateRepository(private val groups: Flow<List<SourceGroup>>) :
        CandidateRepository {
        override fun getSourceGroups(): Flow<List<SourceGroup>> = groups

        override fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>> =
            MutableStateFlow(emptyList())

        override suspend fun saveCandidate(candidate: CandidateMessage): Long = 1

        override suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long> =
            candidates.indices.map { it.toLong() + 1 }

        override suspend fun findByContentHash(contentHash: String): CandidateMessage? = null

        override suspend fun findByExternalMessageId(
            sourceType: SourceType,
            externalMessageId: String
        ): CandidateMessage? = null

        override suspend fun findByNotificationKey(
            sourceType: SourceType,
            notificationKey: String
        ): CandidateMessage? = null

        override suspend fun deleteExpiredCandidates(): Int = 0

        override suspend fun deleteCandidateById(id: Long): Boolean = false
    }

    private fun sourceGroup(sourceType: SourceType, timestamp: String): SourceGroup {
        val instant = Instant.parse(timestamp)
        val candidate = CandidateMessage(
            sourceType = sourceType,
            capturedAt = instant,
            rawText = "Submit by tomorrow",
            contentHash = "hash-${sourceType.name}-$timestamp",
            deadlineScore = 5,
            detectorVersion = "rules-1.0.0",
            expiresAt = instant.plusSeconds(72 * 60 * 60)
        )
        return SourceGroup(sourceType, instant, listOf(candidate))
    }
}
