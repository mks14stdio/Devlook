package ru.mks14.devlook.data.session

import kotlinx.coroutines.flow.Flow

interface TokenStore {
    fun observeToken(): Flow<String?>
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}
