package com.deadlinehub.app.core.model

/**
 * Typed error hierarchy for source adapter failures.
 */
sealed class SourceError(open val message: String, open val cause: Throwable? = null) {
    data class PermissionMissing(
        override val message: String = "Required permission is missing",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class AuthenticationRequired(
        override val message: String = "Authentication is required or has expired",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class RateLimited(
        override val message: String = "Source request was rate-limited",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class NetworkUnavailable(
        override val message: String = "Network is unavailable",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class ParseFailure(
        override val message: String = "Failed to parse source payload",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class UnsupportedPayload(
        override val message: String = "Payload format is not supported",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)

    data class Unknown(
        override val message: String = "An unknown error occurred",
        override val cause: Throwable? = null
    ) : SourceError(message, cause)
}
