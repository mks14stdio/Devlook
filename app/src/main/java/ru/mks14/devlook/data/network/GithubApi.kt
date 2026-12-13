package ru.mks14.devlook.data.network

import retrofit2.http.GET
import retrofit2.http.Query
import ru.mks14.devlook.data.network.dto.RepoDto
import ru.mks14.devlook.data.network.dto.UserDto

interface GithubApi {
    @GET("user/repos")
    suspend fun getUserRepos(
        @Query("visibility") visibility: String = "all",
        @Query("affiliation") affiliation: String = "owner",
        @Query("per_page") perPage: Int = 30,
        @Query("page") page: Int = 1
    ) : List<RepoDto>

    @GET("user")
    suspend fun getUser() : UserDto
}