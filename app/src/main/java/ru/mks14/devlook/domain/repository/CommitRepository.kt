package ru.mks14.devlook.domain.repository

import ru.mks14.devlook.domain.model.Commit

interface CommitRepository {
    suspend fun getCommit(owner: String, repo: String, sha: String): Result<Commit>
}
