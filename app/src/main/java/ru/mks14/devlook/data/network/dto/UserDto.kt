package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.User

@Serializable
data class UserDto(
    @SerialName("avatar_url")
    val avatarUrl: String,
    val id: Long,
    val login: String,
    val name: String?,
    @SerialName("public_repos")
    val publicRepos: Int,
)

fun UserDto.toDomain(): User = User(
    id = id,
    login = login,
    avatarUrl = avatarUrl,
    displayName = name ?: login,
    repos = publicRepos
)