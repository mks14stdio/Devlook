package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("avatar_url")
    val avatarUrl: String,
    val bio: String?,
    val blog: String?,
    val company: String?,
    val email: String?,
    val followers: Int,
    val following: Int,
    val id: Int,
    val login: String,
    val name: String?,
    @SerialName("public_gists")
    val publicGists: Int,
    @SerialName("public_repos")
    val publicRepos: Int,
)