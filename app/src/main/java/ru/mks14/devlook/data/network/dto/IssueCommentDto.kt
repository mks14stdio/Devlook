package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.IssueComment

@Serializable
data class IssueCommentDto(
    val id: Long,
    val body: String? = null,
    val user: IssueUser? = null,
)

fun IssueCommentDto.toDomain(): IssueComment = IssueComment(
    id = id,
    body = body.orEmpty(),
    userLogin = user?.login,
    userAvatar = user?.avatarUrl,
)
