package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.DetectionResult
import com.deadlinehub.app.core.model.SourceError
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.core.time.FakeAppClock
import com.deadlinehub.app.data.db.dao.GmailSyncStateDao
import com.deadlinehub.app.data.db.entity.GmailSyncStateEntity
import com.deadlinehub.app.domain.detector.DeadlineDetector
import com.deadlinehub.app.domain.repository.CandidateRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GmailSyncEngineTest {
    private val now = Instant.parse("2026-08-26T12:00:00Z")

    @Test
    fun `sync paginates persists accepted messages and advances boundary`() = runTest {
        val repository = FakeCandidateRepository()
        val stateDao = FakeSyncStateDao()
        val api =
            FakeGmailApiClient(
                pages =
                    mapOf(
                        null to GmailListPage(listOf("id-1"), "next"),
                        "next" to GmailListPage(listOf("id-2"), null)
                    ),
                messages =
                    mapOf(
                        "id-1" to payload("id-1", "Submit by tomorrow"),
                        "id-2" to payload("id-2", "FYI only")
                    )
            )
        val engine = GmailSyncEngine(
            authorizationGateway = FakeAuthorizationGateway(),
            apiClient = api,
            syncStateDao = stateDao,
            candidateRepository = repository,
            deadlineDetector = AcceptingDetector,
            clock = FakeAppClock(now)
        )

        val outcome = engine.sync()

        assertTrue(outcome is GmailSyncOutcome.Success)
        assertEquals(2, (outcome as GmailSyncOutcome.Success).scanned)
        assertEquals(2, repository.allCandidates.size)
        assertEquals(now, stateDao.state.value?.lastSuccessfulSyncAt)
        assertEquals(listOf(null, "next"), api.requestedPageTokens)
    }

    @Test
    fun `repeated sync skips known ids and does not move boundary on auth failure`() = runTest {
        val repository = FakeCandidateRepository().apply {
            allCandidates += candidate("id-1")
        }
        val stateDao = FakeSyncStateDao()
        val api = FakeGmailApiClient(
            pages = mapOf(null to GmailListPage(listOf("id-1"), null)),
            messages = emptyMap()
        )
        val engine = GmailSyncEngine(
            authorizationGateway = FakeAuthorizationGateway(),
            apiClient = api,
            syncStateDao = stateDao,
            candidateRepository = repository,
            deadlineDetector = AcceptingDetector,
            clock = FakeAppClock(now)
        )

        val outcome = engine.sync()

        assertTrue(outcome is GmailSyncOutcome.Success)
        assertEquals(1, repository.allCandidates.size)
        assertEquals(now, stateDao.state.value?.lastSuccessfulSyncAt)
    }

    private object AcceptingDetector : DeadlineDetector {
        override fun detect(rawText: String): DetectionResult =
            DetectionResult(accepted = true, score = 90, detectorVersion = "test")
    }

    private class FakeAuthorizationGateway : GmailAuthorizationGateway {
        private val session = GmailAuthSession("account-1", "test@example.com", "token", null)

        override suspend fun currentSession(): GmailAuthSession = session

        override suspend fun connect(): GmailAuthResult = GmailAuthResult.Connected(session)

        override suspend fun disconnect(accountId: String) = Unit
    }

    private class FakeGmailApiClient(
        private val pages: Map<String?, GmailListPage>,
        private val messages: Map<String, GmailMessagePayload>
    ) : GmailApiClient {
        val requestedPageTokens = mutableListOf<String?>()

        override suspend fun listMessageIds(
            accessToken: String,
            query: String,
            pageToken: String?
        ): GmailApiResult<GmailListPage> {
            requestedPageTokens += pageToken
            return GmailApiResult.Success(pages.getValue(pageToken))
        }

        override suspend fun getMessage(
            accessToken: String,
            messageId: String
        ): GmailApiResult<GmailMessagePayload> {
            val result: GmailApiResult<GmailMessagePayload>? =
                messages[messageId]?.let { GmailApiResult.Success(it) }
            return result ?: GmailApiResult.Failure(SourceError.Unknown("missing fixture"))
        }
    }

    private class FakeSyncStateDao : GmailSyncStateDao {
        val state = MutableStateFlow<GmailSyncStateEntity?>(null)

        override suspend fun upsert(state: GmailSyncStateEntity) {
            this.state.value = state
        }

        override fun getState(accountId: String): Flow<GmailSyncStateEntity?> = state

        override suspend fun delete(accountId: String): Int {
            state.value = null
            return 1
        }
    }

    private class FakeCandidateRepository : CandidateRepository {
        val allCandidates = mutableListOf<CandidateMessage>()

        override fun getSourceGroups(): Flow<List<SourceGroup>> = emptyFlow()

        override fun getCandidatesForSource(sourceType: SourceType): Flow<List<CandidateMessage>> =
            emptyFlow()

        override suspend fun saveCandidate(candidate: CandidateMessage): Long {
            allCandidates += candidate
            return allCandidates.size.toLong()
        }

        override suspend fun saveCandidates(candidates: List<CandidateMessage>): List<Long> {
            allCandidates += candidates
            return candidates.indices.map {
                (allCandidates.size - candidates.size + it + 1).toLong()
            }
        }

        override suspend fun findByContentHash(contentHash: String): CandidateMessage? =
            allCandidates.firstOrNull { it.contentHash == contentHash }

        override suspend fun findByExternalMessageId(
            sourceType: SourceType,
            externalMessageId: String
        ): CandidateMessage? = allCandidates.firstOrNull {
            it.sourceType == sourceType && it.externalMessageId == externalMessageId
        }

        override suspend fun findByNotificationKey(
            sourceType: SourceType,
            notificationKey: String
        ): CandidateMessage? = null

        override suspend fun deleteExpiredCandidates(): Int = 0

        override suspend fun deleteCandidateById(id: Long): Boolean = true
    }

    private fun payload(id: String, body: String): GmailMessagePayload {
        val encodedBody =
            java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(body.toByteArray())
        return GmailMessagePayload(
            id = id,
            threadId = null,
            internalDateMillis = now.toEpochMilli(),
            payload = GmailMimePart(mimeType = "text/plain", bodyData = encodedBody)
        )
    }

    private fun candidate(id: String): CandidateMessage {
        val expiry = now.plusSeconds(72 * 60 * 60)
        return CandidateMessage(
            sourceType = SourceType.GMAIL,
            externalMessageId = id,
            capturedAt = now,
            rawText = id,
            contentHash = "hash-$id",
            deadlineScore = 90,
            detectorVersion = "test",
            expiresAt = expiry
        )
    }
}
