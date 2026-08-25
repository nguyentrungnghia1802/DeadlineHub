package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.SourceError
import com.deadlinehub.app.data.db.dao.GmailSyncStateDao
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

enum class GmailConnectionStatus {
    DISCONNECTED,
    CONNECTED,
    AUTHENTICATION_REQUIRED,
    SYNCING,
    ERROR
}

data class GmailConnectionState(
    val status: GmailConnectionStatus = GmailConnectionStatus.DISCONNECTED,
    val accountEmail: String? = null,
    val accountId: String? = null,
    val lastSuccessfulSyncAt: Instant? = null,
    val errorMessage: String? = null
)

class GmailAccountController(
    private val authorizationGateway: GmailAuthorizationGateway,
    private val syncStateDao: GmailSyncStateDao,
    private val syncEngine: GmailSyncEngine
) {
    private val _state = MutableStateFlow(GmailConnectionState())
    val state: StateFlow<GmailConnectionState> = _state.asStateFlow()

    suspend fun refresh() {
        val session = authorizationGateway.currentSession()
        if (session == null) {
            _state.value = GmailConnectionState()
            return
        }
        val persisted = syncStateDao.getState(session.accountId).first()
        _state.value =
            GmailConnectionState(
                status = GmailConnectionStatus.CONNECTED,
                accountEmail = session.accountEmail,
                accountId = session.accountId,
                lastSuccessfulSyncAt = persisted?.lastSuccessfulSyncAt
            )
    }

    suspend fun connect() {
        when (val result = authorizationGateway.connect()) {
            is GmailAuthResult.Connected -> {
                _state.value =
                    GmailConnectionState(
                        status = GmailConnectionStatus.CONNECTED,
                        accountEmail = result.session.accountEmail,
                        accountId = result.session.accountId
                    )
                refresh()
            }

            is GmailAuthResult.Failed -> _state.value = result.error.toState()
        }
    }

    suspend fun disconnect() {
        val accountId = _state.value.accountId ?: authorizationGateway.currentSession()?.accountId
        if (accountId != null) {
            authorizationGateway.disconnect(accountId)
            syncStateDao.delete(accountId)
        }
        _state.value = GmailConnectionState()
    }

    suspend fun syncNow(): GmailSyncOutcome {
        _state.value =
            _state.value.copy(status = GmailConnectionStatus.SYNCING, errorMessage = null)
        return syncEngine.sync().also { outcome ->
            when (outcome) {
                is GmailSyncOutcome.Success ->
                    _state.value = _state.value.copy(
                        status = GmailConnectionStatus.CONNECTED,
                        lastSuccessfulSyncAt = outcome.completedAt,
                        errorMessage = null
                    )

                is GmailSyncOutcome.RequiresAuthentication -> _state.value = outcome.error.toState()

                is GmailSyncOutcome.Retry -> _state.value = outcome.error.toState()

                is GmailSyncOutcome.Failure -> _state.value = outcome.error.toState()
            }
        }
    }

    fun markSyncQueued() {
        if (_state.value.status == GmailConnectionStatus.CONNECTED) {
            _state.value = _state.value.copy(status = GmailConnectionStatus.SYNCING)
        }
    }

    private fun SourceError.toState(): GmailConnectionState = GmailConnectionState(
        status =
            if (this is SourceError.AuthenticationRequired) {
                GmailConnectionStatus.AUTHENTICATION_REQUIRED
            } else {
                GmailConnectionStatus.ERROR
            },
        accountEmail = _state.value.accountEmail,
        accountId = _state.value.accountId,
        lastSuccessfulSyncAt = _state.value.lastSuccessfulSyncAt,
        errorMessage = message
    )
}
