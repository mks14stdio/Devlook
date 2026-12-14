package ru.mks14.devlook.domain.model

import kotlin.time.ExperimentalTime
import kotlin.time.Instant


//NOTE: В github документации написано, что каждый pull request это issue. Но не каждый issue - pull request
@OptIn(ExperimentalTime::class)
data class Issue(
    val id: Long,
    val state: State,
    val number: Int,
    val title: String,
    val userLogin: String?,
    val userAvatar: String?,
    val userId: Long?,
    val body: String?,
    val labels: List<Label>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val closedAt: Instant?,
    val commentsCount: Int
) {
    enum class State {
        Unknown,
        Open,
        Closed
    }
}
