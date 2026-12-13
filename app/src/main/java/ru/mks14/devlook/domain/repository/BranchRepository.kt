package ru.mks14.devlook.domain.repository

import ru.mks14.devlook.domain.model.Branch

interface BranchRepository {
    suspend fun getBranches(
        owner: String,
        repo: String,
        page: Int = 1
    ): Result<List<Branch>>
}
