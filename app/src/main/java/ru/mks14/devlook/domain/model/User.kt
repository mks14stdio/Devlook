package ru.mks14.devlook.domain.model

data class User(
    val id: Long,
    val login: String,
    val avatarUrl: String,
    val displayName: String,
    val repos: Int
)
