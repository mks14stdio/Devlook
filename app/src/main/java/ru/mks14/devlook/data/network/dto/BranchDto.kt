package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.Branch

@Serializable
data class BranchCommitDto(
    val sha: String
)
@Serializable
data class BranchDto(
    val name: String,
    val commit: BranchCommitDto
)

fun BranchDto.toDomain(): Branch = Branch(
    name = name,
    commitSha = commit.sha
)