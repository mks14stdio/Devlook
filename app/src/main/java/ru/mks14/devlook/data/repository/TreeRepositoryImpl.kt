package ru.mks14.devlook.data.repository

import ru.mks14.devlook.data.network.GithubApi
import ru.mks14.devlook.data.network.GithubErrorMapper
import ru.mks14.devlook.data.network.apiCall
import ru.mks14.devlook.data.network.dto.toDomain
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Resource
import ru.mks14.devlook.domain.repository.TreeRepository

class TreeRepositoryImpl(
    private val githubApi: GithubApi,
    private val errorMapper: GithubErrorMapper
) : TreeRepository {

    override suspend fun getTree(
        owner: String,
        repo: String,
        sha: String,
        recursive: Boolean
    ): Result<Content.Tree> = apiCall(errorMapper, Resource.Tree) {
        githubApi.getTree(
            owner = owner,
            repo = repo,
            sha = sha,
            recursive = if (recursive) "1" else null
        ).toDomain()
    }

    override suspend fun getBlob(
        owner: String,
        repo: String,
        sha: String
    ): Result<String> = apiCall(errorMapper, Resource.Blob) {
        githubApi.getBlob(
            owner = owner,
            repo = repo,
            sha = sha
        ).toDomain()
    }
}
