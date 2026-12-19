package ru.mks14.devlook.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.IssueCounts

interface IssueRepository {
    fun observerRepoIssue(
        owner: String,
        repo: String,
    ): Flow<PagingData<Issue>>

    suspend fun getIssueCounts(
        owner: String,
        repo: String,
    ): Result<IssueCounts>

    suspend fun getIssue(
        owner: String,
        repo: String,
        issueNumber: Int,
    ): Result<Issue>

    fun observerIssueComments(
        owner: String,
        repo: String,
        issueNumber: Int,
    ): Flow<PagingData<IssueComment>>

    suspend fun createComment(
        owner: String,
        repo: String,
        issueNumber: Int,
        body: String,
    ): Result<IssueComment>

    suspend fun updateComment(
        owner: String,
        repo: String,
        commentId: Long,
        body: String,
    ): Result<IssueComment>

    suspend fun deleteComment(
        owner: String,
        repo: String,
        commentId: Long,
    ): Result<Unit>
}
