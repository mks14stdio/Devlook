package ru.mks14.devlook.data.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.NetworkErrorKind
import ru.mks14.devlook.domain.model.RateLimitScope
import ru.mks14.devlook.domain.model.Resource
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


class GithubErrorMapper(private val json: Json) {

    fun map(throwable: Throwable, resource: Resource = Resource.Unknown): ApiException {
        if (throwable is CancellationException) throw throwable

        return when (throwable) {
            is HttpException -> mapHttp(throwable, resource)
            is SocketTimeoutException -> ApiException.Network(NetworkErrorKind.Timeout, throwable)
            is IOException -> ApiException.Network(NetworkErrorKind.NoConnection, throwable)
            else -> ApiException.Unexpected(original = throwable)
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun mapHttp(e: HttpException, resource: Resource): ApiException {
        val response = e.response()
        val code = response?.code() ?: 0
        val headers = response?.headers()
        val body = runCatching { response?.errorBody()?.string() }
            .getOrNull()
            ?.let(::parseBody)

        val remaining = headers?.get("X-RateLimit-Remaining")?.toIntOrNull()
        val retryAfter = headers?.get("Retry-After")?.toLongOrNull()
        val resetAt = headers?.get("X-RateLimit-Reset")?.toLongOrNull()
            ?.let(Instant::fromEpochSeconds)
        val rateLimitResource = headers?.get("X-RateLimit-Resource")
        val isRateLimited = code == 429 ||
            (code == 403 && (
                remaining == 0 ||
                    retryAfter != null ||
                    body?.message?.contains("rate limit", ignoreCase = true) == true
                ))

        return when {
            code == 401 -> ApiException.Unauthorized

            isRateLimited -> ApiException.RateLimited(
                scope = if (rateLimitResource == "search") {
                    RateLimitScope.Search
                } else {
                    RateLimitScope.Core
                },
                resetAt = resetAt,
                retryAfterSeconds = retryAfter,
                isSecondary = retryAfter != null && (remaining == null || remaining > 0)
            )

            code == 403 -> ApiException.Forbidden(body?.message)
            code == 404 -> ApiException.NotFound(resource)
            code == 422 -> ApiException.Validation(body?.message)
            code in 500..599 -> ApiException.Server(
                statusCode = code,
                requestId = headers?.get("X-GitHub-Request-Id")
            )
            else -> ApiException.Unexpected(body?.message, e)
        }
    }

    private fun parseBody(raw: String): GitHubErrorBody? =
        runCatching { json.decodeFromString(GitHubErrorBody.serializer(), raw) }.getOrNull()
}

@Serializable
private data class GitHubErrorBody(
    val message: String? = null,
    @SerialName("documentation_url")
    val documentationUrl: String? = null,
)
