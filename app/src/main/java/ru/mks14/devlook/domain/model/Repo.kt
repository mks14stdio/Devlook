package ru.mks14.devlook.domain.model

data class Repo(
    val id: Long,
    val name: String,
    val description: String?,
    val isFork: Boolean,
    val isPrivate: Boolean,
    val ownerId: Long,
    val ownerLogin: String,
    val defaultBranch: String,
    val starsCount: Long,
    val language: String?,
    val forksCount: Long,
    val htmlUrl: String,
)