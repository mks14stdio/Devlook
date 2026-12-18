package ru.mks14.devlook.data.network

import kotlinx.coroutines.CancellationException
import ru.mks14.devlook.domain.model.Resource

suspend fun <T> apiCall(
    errorMapper: GithubErrorMapper,
    resource: Resource = Resource.Unknown,
    block: suspend () -> T
): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(errorMapper.map(e, resource))
}
