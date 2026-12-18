package ru.mks14.devlook.data.repository

import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.apiCall
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Commit
import ru.mks14.devlook.domain.model.Resource
import ru.mks14.devlook.domain.repository.CommitRepository

class CommitRepositoryImpl(
    private val githubApi: GithubApi,
    private val errorMapper: GithubErrorMapper
) : CommitRepository {

    override suspend fun getCommit(owner: String, repo: String, sha: String): Result<Commit> =
        apiCall(errorMapper, Resource.Commit) {
            githubApi.getCommit(owner = owner, repo = repo, sha = sha).toDomain()
        }
}
