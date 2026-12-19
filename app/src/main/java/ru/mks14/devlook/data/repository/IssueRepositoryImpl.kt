package ru.mks14.devlook.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.IssueCommentsPagingSource
import ru.mks14.devlook.data.network.IssuePagingSource
import ru.mks14.devlook.data.network.apiCall
import ru.mks14.devlook.data.network.dto.IssueCommentRequestDto
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.Resource
import ru.mks14.devlook.domain.repository.IssueRepository

class IssueRepositoryImpl(
    private val githubApi: GithubApi,
    private val errorMapper: GithubErrorMapper
) : IssueRepository {

    override fun observerRepoIssue(
        owner: String,
        repo: String,
    ): Flow<PagingData<Issue>> = Pager(
        config = PagingConfig(
            pageSize = GithubApi.PER_PAGE,
            prefetchDistance = GithubApi.PER_PAGE,
            enablePlaceholders = false,
        ),
        initialKey = 1,
        pagingSourceFactory = {
            IssuePagingSource(
                githubApi = githubApi,
                errorMapper = errorMapper,
                owner = owner,
                repo = repo
            )
        }
    ).flow

    override suspend fun getIssueCounts(
        owner: String,
        repo: String,
    ): Result<IssueCounts> = apiCall(errorMapper, Resource.Search) {
        coroutineScope {
            val open = async {
                githubApi.searchIssues(query = countsQuery(owner, repo, "open"))
            }
            val closed = async {
                githubApi.searchIssues(query = countsQuery(owner, repo, "closed"))
            }

            IssueCounts(
                openCount = open.await().totalCount,
                closedCount = closed.await().totalCount,
            )
        }
    }

    // repo:owner/name + is:issue — иначе поиск учитывает и pull request'ы
    private fun countsQuery(owner: String, repo: String, state: String): String =
        "repo:$owner/$repo is:issue state:$state"

    override suspend fun getIssue(
        owner: String,
        repo: String,
        issueNumber: Int,
    ): Result<Issue> = apiCall(errorMapper, Resource.Issue) {
        githubApi.getIssue(
            owner = owner,
            repo = repo,
            issueNumber = issueNumber
        ).toDomain()
    }

    override fun observerIssueComments(
        owner: String,
        repo: String,
        issueNumber: Int,
    ): Flow<PagingData<IssueComment>> = Pager(
        config = PagingConfig(
            pageSize = GithubApi.PER_PAGE,
            prefetchDistance = GithubApi.PER_PAGE,
            enablePlaceholders = false,
        ),
        initialKey = 1,
        pagingSourceFactory = {
            IssueCommentsPagingSource(
                githubApi = githubApi,
                errorMapper = errorMapper,
                owner = owner,
                repo = repo,
                issueNumber = issueNumber
            )
        }
    ).flow

    override suspend fun createComment(
        owner: String,
        repo: String,
        issueNumber: Int,
        body: String,
    ): Result<IssueComment> = apiCall(errorMapper, Resource.Issue) {
        githubApi.createIssueComment(
            owner = owner,
            repo = repo,
            issueNumber = issueNumber,
            request = IssueCommentRequestDto(body = body)
        ).toDomain()
    }

    override suspend fun updateComment(
        owner: String,
        repo: String,
        commentId: Long,
        body: String,
    ): Result<IssueComment> = apiCall(errorMapper, Resource.Issue) {
        githubApi.updateIssueComment(
            owner = owner,
            repo = repo,
            commentId = commentId,
            request = IssueCommentRequestDto(body = body)
        ).toDomain()
    }

    override suspend fun deleteComment(
        owner: String,
        repo: String,
        commentId: Long,
    ): Result<Unit> = apiCall(errorMapper, Resource.Issue) {
        githubApi.deleteIssueComment(
            owner = owner,
            repo = repo,
            commentId = commentId
        )
    }
}
