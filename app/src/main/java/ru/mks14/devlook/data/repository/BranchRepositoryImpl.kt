package ru.mks14.devlook.data.repository

import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.repository.BranchRepository

class BranchRepositoryImpl(
    private val githubApi: GithubApi
) : BranchRepository {

    override suspend fun getBranches(
        owner: String,
        repo: String,
        page: Int
    ): Result<List<Branch>> = runCatching {
        githubApi.getRepoBranches(
            owner = owner,
            repo = repo,
            perPage = GithubApi.PER_PAGE,
            page = page
        ).map { it.toDomain() }
    }
}
