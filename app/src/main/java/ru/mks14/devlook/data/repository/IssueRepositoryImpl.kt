 package ru.mks14.devlook.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.IssuePagingSource
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.repository.IssueRepository

class IssueRepositoryImpl(
    private val githubApi: GithubApi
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
            IssuePagingSource(githubApi = githubApi, owner = owner, repo = repo)
        }
    ).flow
}
