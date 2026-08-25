package com.deadlinehub.app.data.source.gmail

import com.deadlinehub.app.core.model.SourceError
import java.time.Instant

const val GMAIL_READONLY_SCOPE = "https://www.googleapis.com/auth/gmail.readonly"

data class GmailAuthSession(
    val accountId: String,
    val accountEmail: String?,
    val accessToken: String,
    val expiresAt: Instant?
)

sealed interface GmailAuthResult {
    data class Connected(val session: GmailAuthSession) : GmailAuthResult

    data class Failed(val error: SourceError) : GmailAuthResult
}

interface GmailAuthorizationGateway {
    val requestedScopes: Set<String>
        get() = setOf(GMAIL_READONLY_SCOPE)

    suspend fun currentSession(): GmailAuthSession?

    suspend fun connect(): GmailAuthResult

    suspend fun disconnect(accountId: String)
}

/**
 * Safe default until the app owner supplies an OAuth client and an Android authorization
 * implementation. It keeps the product usable for notification sources and makes the seam
 * explicit for tests, without embedding a client secret or pretending an account is connected.
 */
class UnconfiguredGmailAuthorizationGateway : GmailAuthorizationGateway {
    override suspend fun currentSession(): GmailAuthSession? = null

    override suspend fun connect(): GmailAuthResult = GmailAuthResult.Failed(
        SourceError.AuthenticationRequired(
            "Gmail OAuth is not configured for this build"
        )
    )

    override suspend fun disconnect(accountId: String) = Unit
}
