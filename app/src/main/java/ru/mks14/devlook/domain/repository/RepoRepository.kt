package ru.mks14.devlook.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.domain.model.Repo

interface RepoRepository {
    fun observerUserRepo() : Flow<PagingData<Repo>>
    suspend fun getRepo(owner: String, repoName: String): Result<Repo>
}