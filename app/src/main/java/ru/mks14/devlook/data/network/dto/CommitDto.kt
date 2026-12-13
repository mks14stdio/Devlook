package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.Commit

@Serializable
data class CommitDto(
    val sha: String,
    val commit: CommitDetailsDto,
    val author: GitUserDto? = null
)

fun CommitDto.toDomain() = Commit(
    authorName = author?.login ?: commit.author.name,
    sha = sha,
    message = commit.message,
    treeSha = commit.tree.sha,
    shortSha = sha.take(7)
)

@Serializable
data class ShortTreeDto(
    val sha: String
)

@Serializable
data class CommitDetailsDto(
    val message: String,
    val tree: ShortTreeDto,
    val author: GitAuthorDto,
)

@Serializable
data class GitAuthorDto(
    val name: String,
    val date: String
)

@Serializable
data class GitUserDto(
    val login: String,
    @SerialName("avatar_url") val avatarUrl: String,
)