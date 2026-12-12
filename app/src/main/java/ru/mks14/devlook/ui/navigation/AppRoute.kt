package ru.mks14.devlook.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
sealed interface AppRoute : NavKey

@Serializable
data object AuthRoute : AppRoute
