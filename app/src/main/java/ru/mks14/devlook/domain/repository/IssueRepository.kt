package ru.mks14.devlook.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.domain.model.Issue

interface IssueRepository {
    fun observerRepoIssue(
        owner: String,
        repo: String,
    ): Flow<PagingData<Issue>>
}
