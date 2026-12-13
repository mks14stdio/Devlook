package ru.mks14.devlook.data.network.dto

import kotlinx.serialization.Serializable
import ru.mks14.devlook.domain.model.Content

@Serializable
data class NodeDto(
    val sha: String,
    val path: String,
    val type: String,
)

@Serializable
data class TreeDto(
    val sha: String,
    val tree: List<NodeDto>
)

fun TreeDto.toDomain() = Content.Tree(
    sha = sha,
    files = tree.mapNotNull { it.toDomain() }
)

fun NodeDto.toDomain(): Content? = when (type) {
    "blob" -> Content.Blob(sha = sha, name = path)
    "tree" -> Content.SubDir(sha = sha, name = path)
    else -> null
}