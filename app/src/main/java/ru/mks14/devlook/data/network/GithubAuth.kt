package ru.mks14.devlook.data.network

import retrofit2.http.GET
import retrofit2.http.Header
import ru.mks14.devlook.data.network.dto.AuthDto

interface GithubAuth {
    @GET("user")
    suspend fun user(
        @Header("Authorization") authorization: String,
    ): AuthDto
}