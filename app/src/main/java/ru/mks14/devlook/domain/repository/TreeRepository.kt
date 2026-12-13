package ru.mks14.devlook.domain.repository

import ru.mks14.devlook.domain.model.Content

interface TreeRepository {
    suspend fun getTree(
        owner: String,
        repo: String,
        sha: String,
        recursive: Boolean = false
    ): Result<Content.Tree>
}
