package ru.mks14.devlook.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
sealed interface AppRoute : NavKey

@Serializable
data object HomeRoute : AppRoute

data class RepoRoute(val owner: String, val repoName: String) : AppRoute