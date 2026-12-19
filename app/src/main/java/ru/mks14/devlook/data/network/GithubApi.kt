package ru.mks14.devlook.data.network

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import ru.mks14.devlook.data.network.dto.BlobDto
import ru.mks14.devlook.data.network.dto.BranchDto
import ru.mks14.devlook.data.network.dto.CommitDto
import ru.mks14.devlook.data.network.dto.IssueCommentDto
import ru.mks14.devlook.data.network.dto.IssueCommentRequestDto
import ru.mks14.devlook.data.network.dto.IssueDto
import ru.mks14.devlook.data.network.dto.RepoDto
import ru.mks14.devlook.data.network.dto.SearchIssuesDto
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

    @GET("repos/{owner}/{repo}/issues")
    suspend fun getRepoIssues(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("state") state: String = "all",
        @Query("per_page") perPage: Int = PER_PAGE,
        @Query("page") page: Int = 1,
    ): List<IssueDto>

    @GET("repos/{owner}/{repo}/issues/{issue_number}")
    suspend fun getIssue(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("issue_number") issueNumber: Int,
    ): IssueDto

    @GET("repos/{owner}/{repo}/issues/{issue_number}/comments")
    suspend fun getIssueComments(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("issue_number") issueNumber: Int,
        @Query("per_page") perPage: Int = PER_PAGE,
        @Query("page") page: Int = 1,
    ): List<IssueCommentDto>

    @POST("repos/{owner}/{repo}/issues/{issue_number}/comments")
    suspend fun createIssueComment(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("issue_number") issueNumber: Int,
        @Body request: IssueCommentRequestDto,
    ): IssueCommentDto

    @PATCH("repos/{owner}/{repo}/issues/comments/{comment_id}")
    suspend fun updateIssueComment(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("comment_id") commentId: Long,
        @Body request: IssueCommentRequestDto,
    ): IssueCommentDto

    @DELETE("repos/{owner}/{repo}/issues/comments/{comment_id}")
    suspend fun deleteIssueComment(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("comment_id") commentId: Long,
    )

    @GET("search/issues")
    suspend fun searchIssues(
        @Query("q") query: String,
        @Query("per_page") perPage: Int = 1,
    ): SearchIssuesDto

    @GET("user")
    suspend fun getUser(): UserDto
}