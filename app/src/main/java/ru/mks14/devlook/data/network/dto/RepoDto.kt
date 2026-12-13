package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
    @SerialName("forks_count")
    val forksCount: Long,
    @SerialName("default_branch")
    val defaultBranch: String
)
