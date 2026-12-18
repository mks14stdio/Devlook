package ru.mks14.devlook.domain.model

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

sealed class ApiException(
    message: String? = null,
    cause: Throwable? = null
) : Exception(message, cause) {

    data object Unauthorized : ApiException()

    data class Forbidden(
        val serverMessage: String? = null
    ) : ApiException(serverMessage)

    data class NotFound(
        val resource: Resource = Resource.Unknown
    ) : ApiException()

    @OptIn(ExperimentalTime::class)
    data class RateLimited(
        val scope: RateLimitScope = RateLimitScope.Core,
        val resetAt: Instant? = null,
        val retryAfterSeconds: Long? = null,
        val isSecondary: Boolean = false
    ) : ApiException()

    data class Validation(
        val serverMessage: String? = null
    ) : ApiException(serverMessage)

    data class Server(
        val statusCode: Int,
        val requestId: String? = null
    ) : ApiException()

    data class Network(
        val kind: NetworkErrorKind,
        val original: Throwable? = null
    ) : ApiException(cause = original)

    data class Unexpected(
        val serverMessage: String? = null,
        val original: Throwable? = null
    ) : ApiException(serverMessage, original)
}

enum class Resource { Repo, Issue, Branch, Commit, Tree, Blob, User, Search, Unknown }
enum class RateLimitScope { Core, Search }
enum class NetworkErrorKind { NoConnection, Timeout, Unknown }

fun Throwable.toApiException(): ApiException = when (this) {
    is ApiException -> this
    else -> ApiException.Unexpected(original = this)
}