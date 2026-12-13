package ru.mks14.devlook.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import ru.mks14.devlook.data.network.dto.BlobDto
import ru.mks14.devlook.data.network.dto.BranchDto
import ru.mks14.devlook.data.network.dto.CommitDto
import ru.mks14.devlook.data.network.dto.RepoDto
import ru.mks14.devlook.data.network.dto.TreeDto
import ru.mks14.devlook.data.network.dto.UserDto

interface GithubApi {

    companion object {
        const val PER_PAGE = 30
    }

    @GET("user/repos")
    suspend fun getUserRepos(
        @Query("visibility") visibility: String = "all",
        @Query("affiliation") affiliation: String = "owner",
        @Query("per_page") perPage: Int = 30,
        @Query("page") page: Int = 1
    ): List<RepoDto>

    @GET("repos/{owner}/{repo}")
    suspend fun getRepo(@Path("owner") owner: String, @Path("repo") repo: String): RepoDto

    @GET("repos/{owner}/{repo}/branches")
    suspend fun getRepoBranches(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("protected") protected: Boolean = false,
        @Query("per_page") perPage: Int = 30,
        @Query("page") page: Int = 1
    ): List<BranchDto>

    @GET("repos/{owner}/{repo}/git/trees/{sha}")
    suspend fun getTree(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("sha") sha: String,
        @Query("recursive") recursive: String? = null
    ): TreeDto

    @GET("repos/{owner}/{repo}/git/blobs/{sha}")
    suspend fun getBlob(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("sha") sha: String,
    ): BlobDto

    @GET("/repos/{owner}/{repo}/commits/{sha}")
    suspend fun getCommit(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("sha") sha: String,
    ): CommitDto

    @GET("user")
    suspend fun getUser(): UserDto
}