package ru.mks14.devlook.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mks14.devlook.data.network.GithubAuth
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.TokenProvider
import ru.mks14.devlook.data.network.apiCall
import ru.mks14.devlook.data.session.TokenStore
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Resource
import ru.mks14.devlook.domain.model.Session
import ru.mks14.devlook.domain.repository.SessionRepository

class SessionRepositoryImpl(
    private val tokenStore: TokenStore,
    private val githubAuth: GithubAuth,
    private val errorMapper: GithubErrorMapper,
    scope: CoroutineScope
) : SessionRepository, TokenProvider {

    private val _token = MutableStateFlow<String?>(null)
    private val _session = MutableStateFlow<Session>(Session.Unknown)

    override val session: StateFlow<Session> = _session.asStateFlow()

    init {
        scope.launch {
            tokenStore.observeToken().collect { storedToken ->
                _token.value = storedToken
                if (_session.value is Session.Unknown) {
                    _session.value = storedToken.toSession()
                }
            }
        }
    }

    override fun token(): String? = _token.value

    override suspend fun login(token: String): Result<Unit> {
        val normalized = token.trim()
        if (normalized.isEmpty()) {
            return Result.failure(ApiException.Validation())
        }

        return apiCall(errorMapper, Resource.User) {
            githubAuth.user("Bearer $normalized")

            tokenStore.saveToken(normalized)
            _token.value = normalized
            _session.value = Session.Authenticated()
        }
    }

    override suspend fun logout() {
        tokenStore.clearToken()
        _token.value = null
        _session.value = Session.Unauthenticated
    }

    private fun String?.toSession(): Session =
        if (isNullOrBlank()) Session.Unauthenticated else Session.Authenticated()
}
