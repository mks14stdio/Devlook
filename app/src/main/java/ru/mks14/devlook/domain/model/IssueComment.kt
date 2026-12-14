package ru.mks14.devlook.domain.model


//NOTE: В github документации написано, что каждый pull request это issue. Но не каждый issue - pull request
data class IssueComment(
    val id: Long,
    val body: String,
    val userLogin: String?,
    val userAvatar: String?,
)
