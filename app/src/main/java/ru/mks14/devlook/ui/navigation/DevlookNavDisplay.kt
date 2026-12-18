package ru.mks14.devlook.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.ui.screen.home.homeScreen
import ru.mks14.devlook.ui.screen.issue.issueScreen
import ru.mks14.devlook.ui.screen.repo.content.contentScreen
import ru.mks14.devlook.ui.screen.repo.content.displayName
import ru.mks14.devlook.ui.screen.repo.repoScreen


@Composable
fun DevlookNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),

        transitionSpec = {
            slideInHorizontally(initialOffsetX = { it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { -it })
        },

        popTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        predictivePopTransitionSpec = {
            slideInHorizontally(initialOffsetX = { -it }) togetherWith
                    slideOutHorizontally(targetOffsetX = { it })
        },
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            homeScreen { repo ->
                backStack.add(
                    RepoRoute(
                        owner = repo.ownerLogin,
                        repoName = repo.name
                    )
                )
            }
            repoScreen(
                onBack = { backStack.removeLastOrNull() },
                onContent = { route, content ->
                    backStack.add(
                        ContentRoute(
                            owner = route.owner,
                            repoName = route.repoName,
                            sha = content.sha,
                            path = content.displayName(),
                            isFile = content is Content.Blob
                        )
                    )
                },
                onIssue = { route, issue ->
                    backStack.add(
                        IssueRoute(
                            owner = route.owner,
                            repoName = route.repoName,
                            issueNumber = issue.number
                        )
                    )
                }
            )
            issueScreen(onBack = { backStack.removeLastOrNull() })
            contentScreen(
                onBack = { backStack.removeLastOrNull() },
                onContent = { route, content ->
                    backStack.add(
                        ContentRoute(
                            owner = route.owner,
                            repoName = route.repoName,
                            sha = content.sha,
                            path = "${route.path}/${content.displayName()}",
                            isFile = content is Content.Blob
                        )
                    )
                }
            )
        }
    )
}
