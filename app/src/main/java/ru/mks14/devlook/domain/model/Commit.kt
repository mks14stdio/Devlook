package ru.mks14.devlook.domain.model

data class Commit(
    val authorName: String,
    val sha: String,
    val message: String,
    val treeSha: String,
    val shortSha: String
)
