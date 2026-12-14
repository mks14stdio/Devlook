package ru.mks14.devlook.ui.screen.issue

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.Label
import ru.mks14.devlook.ui.component.LabelChip
import ru.mks14.devlook.ui.navigation.IssueRoute
import ru.mks14.devlook.ui.theme.DevlookTheme
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


fun EntryProviderScope<NavKey>.issueScreen(onBack: () -> Unit) {
    entry<IssueRoute> { issueRoute ->
        val viewModel: IssueViewModel = koinViewModel {
            parametersOf(issueRoute.owner, issueRoute.repoName, issueRoute.issueNumber)
        }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
        val comments = viewModel.comments.collectAsLazyPagingItems()

        IssueScreen(
            state = state,
            comments = comments,
            isRefreshing = isRefreshing,
            onRefresh = {
                viewModel.refresh()
                comments.refresh()
            },
            onBack = onBack,
            onRetry = viewModel::retry
        )
    }
}

@Composable
private fun IssueScreen(
    state: UIState,
    comments: LazyPagingItems<IssueComment>,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = { IssueTopBar(state = state, onBack = onBack) },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (state) {
                UIState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                UIState.Error -> ErrorState(onRetry = onRetry)

                is UIState.Success -> IssueContent(
                    userLogin = state.ownerLogin,
                    repoName = state.repoName,
                    issue = state.issue,
                    comments = comments,
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh
                )
            }
        }
    }
}

@Composable
private fun IssueContent(
    userLogin: String,
    repoName: String,
    issue: Issue,
    comments: LazyPagingItems<IssueComment>,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing || comments.loadState.refresh is LoadState.Loading,
        onRefresh = onRefresh
    ) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "issue_header") {
                IssueHeader(
                    userLogin = userLogin,
                    repoName = repoName,
                    issue = issue
                )
            }

            item(key = "comments_title") {
                Text(
                    text = pluralStringResource(
                        R.plurals.comments_count,
                        issue.commentsCount,
                        issue.commentsCount
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (comments.itemCount == 0) {
                item(key = "comments_placeholder") {
                    CommentsPlaceholder(
                        refresh = comments.loadState.refresh,
                        onRetry = comments::retry
                    )
                }
            }

            items(
                count = comments.itemCount,
                key = { index -> comments.peek(index)?.id ?: index }
            ) { index ->
                comments[index]?.let { comment ->
                    CommentItem(comment = comment)
                }
            }

            when (comments.loadState.append) {
                is LoadState.Loading -> item(key = "append_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }

                is LoadState.Error -> item(key = "append_error") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.error_load),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        TextButton(onClick = comments::retry) {
                            Text(stringResource(R.string.bt_retry))
                        }
                    }
                }

                is LoadState.NotLoading -> Unit
            }
        }
    }
}

@Composable
private fun IssueHeader(
    userLogin: String,
    repoName: String,
    issue: Issue,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$userLogin / $repoName",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            IssueStateChip(state = issue.state)
        }

        Text(
            text = issue.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        issue.userLogin?.let { login ->
            Text(
                text = login,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = issue.body?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.issue_no_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (issue.labels.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                issue.labels.forEach { label ->
                    LabelChip(label = label)
                }
            }
        }
    }
}

@Composable
private fun CommentsPlaceholder(
    refresh: LoadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        when (refresh) {
            is LoadState.Loading -> CircularProgressIndicator()

            is LoadState.Error -> Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.error_load),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.bt_retry))
                }
            }

            is LoadState.NotLoading -> Text(
                text = stringResource(R.string.comments_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CommentItem(
    comment: IssueComment,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = comment.userLogin ?: stringResource(R.string.issue_author_unknown),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = comment.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun IssueStateChip(
    state: Issue.State,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = stringResource(state.titleRes()),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@StringRes
private fun Issue.State.titleRes(): Int = when (this) {
    Issue.State.Open -> R.string.issue_open
    Issue.State.Closed -> R.string.issue_closed
    Issue.State.Unknown -> R.string.issue_unknown
}

@Composable
private fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_load),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry) {
            Text(stringResource(R.string.bt_retry))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IssueTopBar(
    state: UIState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val issueNumber = (state as? UIState.Success)?.issue?.number

    TopAppBar(
        title = {
            Text(
                text = issueNumber?.let { stringResource(R.string.issue_number, it) }
                    ?: stringResource(R.string.tab_issues),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = stringResource(R.string.bt_back)
                )
            }
        },
        modifier = modifier
    )
}


@OptIn(ExperimentalTime::class)
private val previewIssue = Issue(
    id = 101L,
    state = Issue.State.Open,
    number = 24,
    title = "Показать issues в отдельной вкладке",
    userLogin = "mks14",
    userAvatar = null,
    userId = 14L,
    body = "Нужно вынести список issues на отдельный таб и показывать счётчики " +
            "открытых и закрытых issue в заголовке.",
    labels = listOf(
        Label(id = 1L, name = "ui", color = 0xFF1D76DB, description = null),
        Label(id = 2L, name = "issues", color = 0xFF0E8A16, description = null)
    ),
    createdAt = Instant.fromEpochMilliseconds(0),
    updatedAt = Instant.fromEpochMilliseconds(0),
    closedAt = null,
    commentsCount = 2
)

private val previewComments = listOf(
    IssueComment(
        id = 1L,
        body = "Счётчики можно брать из Search API — там есть total_count.",
        userLogin = "octocat",
        userAvatar = null
    ),
    IssueComment(
        id = 2L,
        body = "Согласен, только не забываем про фильтр pull request'ов и лимит 30 запросов в минуту.",
        userLogin = "mks14",
        userAvatar = null
    )
)

@Composable
private fun previewComments(items: List<IssueComment> = previewComments): LazyPagingItems<IssueComment> {
    val flow = remember(items) { flowOf(PagingData.from(items)) }
    return flow.collectAsLazyPagingItems()
}

@PreviewLightDark
@Composable
private fun IssueScreenPreview() {
    DevlookTheme {
        IssueScreen(
            state = UIState.Success("mks14", "Devlook", previewIssue),
            comments = previewComments()
        )
    }
}

@PreviewLightDark
@Composable
private fun IssueScreenEmptyCommentsPreview() {
    DevlookTheme {
        IssueScreen(
            state = UIState.Success("mks14", "Devlook", previewIssue),
            comments = previewComments(emptyList())
        )
    }
}

@PreviewLightDark
@Composable
private fun IssueScreenErrorPreview() {
    DevlookTheme {
        IssueScreen(
            state = UIState.Error,
            comments = previewComments(emptyList())
        )
    }
}
