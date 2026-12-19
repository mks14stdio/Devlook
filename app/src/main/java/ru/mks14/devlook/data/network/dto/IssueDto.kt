package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
 import kotlinx.serialization.json.JsonElement
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.Label
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data class IssueUser(
    val login: String,
    val id: Long,
    @SerialName("avatar_url") val avatarUrl: String,
)

@Serializable
data class IssueLabelDto(
    val id: Long,
    val name: String,
    val color: String,
    val description: String?
)

@Serializable
data class IssueDto(
    val id: Long,
    val number: Int,
    val state: String,
    val title: String,
    val body: String? = null,
    val user: IssueUser? = null,
    val labels: List<IssueLabelDto> = emptyList(),
    @SerialName("comments") val commentsCount: Int = 0,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("closed_at") val closedAt: String? = null,
    @SerialName("state_reason") val stateReason: String? = null,
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("pull_request")
    val pullRequest: JsonElement? = null
)


@OptIn(ExperimentalTime::class)
fun IssueDto.toDomain(): Issue = Issue(
    id = id,
    state = state.toIssueState(),
    stateReason = stateReason.toStateReason(),
    number = number,
    title = title,
    userLogin = user?.login,
    userAvatar = user?.avatarUrl,
    userId = user?.id,
    body = body,
    labels = labels.map { it.toDomain() },
    createdAt = Instant.parse(createdAt),
    updatedAt = Instant.parse(updatedAt),
    closedAt = closedAt?.let(Instant::parse),
    commentsCount = commentsCount,
    htmlUrl = htmlUrl,
)

fun IssueLabelDto.toDomain(): Label = Label(
    id = id,
    name = name,
    description = description,
    color = 0xFF000000 or color.toLong(16)
)

private fun String.toIssueState(): Issue.State = when (this) {
    "open" -> Issue.State.Open
    "closed" -> Issue.State.Closed
    else -> Issue.State.Unknown
}

private fun String?.toStateReason(): Issue.StateReason = when (this) {
    "duplicate" -> Issue.StateReason.Duplicate
    "reopened" -> Issue.StateReason.Reopened
    "completed" -> Issue.StateReason.Completed
    "not_planned" -> Issue.StateReason.NotPlanned
    else -> Issue.StateReason.Unknown
}
