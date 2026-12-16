package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.Repo

@Serializable
data class Owner(
    val id: Long,
    val login: String
)

@Serializable
data class RepoDto(
    val id: Long,
    val name: String,
    val description: String?,
    val language: String?,
    val fork: Boolean,
    @SerialName("private")
    val isPrivate: Boolean,
    @SerialName("stargazers_count")
    val stargazersCount: Long,
    val owner: Owner,
    @SerialName("forks_count")
    val forksCount: Long,
    @SerialName("default_branch")
    val defaultBranch: String,
    @SerialName("html_url")
    val htmlUrl: String = ""
)

fun RepoDto.toDomain(): Repo = Repo(
    id = id,
    name = name,
    ownerLogin = owner.login,
    description = description,
    isFork = fork,
    isPrivate = isPrivate,
    ownerId = owner.id,
    defaultBranch = defaultBranch,
    starsCount = stargazersCount,
    language = language,
    forksCount = forksCount,
    htmlUrl = htmlUrl
)