package ru.mks14.devlook.domain.repository

import kotlinx.coroutines.flow.StateFlow
import ru.mks14.devlook.domain.model.Session

interface SessionRepository {
    val session: StateFlow<Session>
    suspend fun login(token: String): Result<Unit>
    suspend fun logout()
}
