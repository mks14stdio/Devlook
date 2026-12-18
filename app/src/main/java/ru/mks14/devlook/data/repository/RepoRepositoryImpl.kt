package ru.mks14.devlook.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.RepoPagingSource
import ru.mks14.devlook.data.network.apiCall
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.domain.model.Resource
import ru.mks14.devlook.domain.repository.RepoRepository

class RepoRepositoryImpl(
    private val githubApi: GithubApi,
    private val errorMapper: GithubErrorMapper
) : RepoRepository {

    override fun observerUserRepo(): Flow<PagingData<Repo>> = Pager(
        config = PagingConfig(
            pageSize = GithubApi.PER_PAGE,
            prefetchDistance = GithubApi.PER_PAGE,
            enablePlaceholders = false,
        ),
        initialKey = 1,
        pagingSourceFactory = {
            RepoPagingSource(githubApi = githubApi, errorMapper = errorMapper)
        }
    ).flow

    override suspend fun getRepo(owner: String, repoName: String): Result<Repo> =
        apiCall(errorMapper, Resource.Repo) {
            githubApi.getRepo(owner = owner, repo = repoName).toDomain()
        }
}
