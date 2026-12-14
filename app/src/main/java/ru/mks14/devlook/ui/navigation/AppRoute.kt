package ru.mks14.devlook.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
sealed interface AppRoute : NavKey

@Serializable
data object HomeRoute : AppRoute

@Serializable
data class RepoRoute(val owner: String, val repoName: String) : AppRoute

@Serializable
data class ContentRoute(
    val owner: String,
    val repoName: String,
    val sha: String,
    val path: String,
    val isFile: Boolean
) : AppRoute

@Serializable
data class IssueRoute(
    val owner: String,
    val repoName: String,
    val issueNumber: Int
) : AppRoute