package ru.mks14.devlook.domain.model

sealed class Content(open val sha: String) {
    data class Tree(
        override val sha: String, val files: List<Content>
    ) : Content(sha)
    data class SubDir(override val sha: String, val name: String) : Content(sha)
    data class Blob(override val sha: String, val name: String) : Content(sha)
}
