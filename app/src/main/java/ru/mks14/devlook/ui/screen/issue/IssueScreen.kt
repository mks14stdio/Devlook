package ru.mks14.devlook.ui.screen.issue

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.m3.Markdown
import kotlinx.coroutines.flow.flowOf
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.Label
import ru.mks14.devlook.ui.component.ErrorState
import ru.mks14.devlook.ui.component.IssueStateChip
import ru.mks14.devlook.ui.component.LabelChip
import ru.mks14.devlook.ui.navigation.IssueRoute
import ru.mks14.devlook.ui.theme.DevlookTheme
import kotlin.time.Clock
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

@SuppressLint("UseKtx")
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
    val context = LocalContext.current
    val issue = (state as? UIState.Success)?.issue
    val shareTitle = issue?.let { "#${it.number} ${it.title}" }.orEmpty()
    val url = issue?.htmlUrl.orEmpty()

    Scaffold(
        topBar = {
            IssueTopBar(
                state = state,
                onBack = onBack,
                onOpenInBrowser = {
                    if (url.isNotBlank()) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    }
                },
                onShare = {
                    if (url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$shareTitle\n$url".trim())
                        }
                        context.startActivity(Intent.createChooser(intent, shareTitle))
                    }
                }
            )
        },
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

        Row(modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically) {

            issue.userAvatar?.let {
                avatar ->
                AsyncImage(
                    model = avatar,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp).clip(CircleShape)
                )
                Spacer(Modifier.width(8.dp))
            }

            issue.userLogin?.let { login ->
                Text(
                    text = login,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        IssueDates(issue = issue)

        issue.body?.takeIf { it.isNotBlank() }?.let { body ->
            val issueBody = remember(issue.body) {
                body.convertHtmlImagesToMarkdown()
            }
            Markdown(
                content = issueBody,
                imageTransformer = Coil3ImageTransformerImpl
            )
        }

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

@OptIn(ExperimentalTime::class)
@Composable
private fun IssueDates(
    issue: Issue,
    modifier: Modifier = Modifier
) {
    val created = stringResource(
        R.string.issue_created_ago,
        relativeTime(issue.createdAt)
    )
    val updated = if (issue.updatedAt > issue.createdAt) {
        stringResource(R.string.issue_updated_ago, relativeTime(issue.updatedAt))
    } else {
        null
    }
    val closed = issue.closedAt?.let { closedAt ->
        val time = relativeTime(closedAt)
        when (issue.stateReason) {
            Issue.StateReason.Completed -> stringResource(
                R.string.issue_closed_ago_reason,
                time,
                stringResource(R.string.issue_closed_completed)
            )

            Issue.StateReason.NotPlanned -> stringResource(
                R.string.issue_closed_ago_reason,
                time,
                stringResource(R.string.issue_closed_not_planned)
            )

            Issue.StateReason.Unknown -> stringResource(R.string.issue_closed_ago, time)
        }
    }

    Text(
        text = listOfNotNull(created, updated, closed).joinToString(" · "),
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private const val MINUTES_IN_DAY = 60L * 24

@OptIn(ExperimentalTime::class)
@Composable
private fun relativeTime(
    instant: Instant,
    now: Instant = Clock.System.now()
): String {
    val minutes = (now - instant).inWholeMinutes
    return when {
        minutes < 1L -> stringResource(R.string.relative_just_now)
        minutes < 60L -> pluralStringResource(
            R.plurals.relative_minutes,
            minutes.toInt(),
            minutes
        )

        minutes < MINUTES_IN_DAY -> {
            val hours = minutes / 60
            pluralStringResource(R.plurals.relative_hours, hours.toInt(), hours)
        }

        minutes < MINUTES_IN_DAY * 30 -> {
            val days = minutes / MINUTES_IN_DAY
            pluralStringResource(R.plurals.relative_days, days.toInt(), days)
        }

        minutes < MINUTES_IN_DAY * 365 -> {
            val months = minutes / (MINUTES_IN_DAY * 30)
            pluralStringResource(R.plurals.relative_months, months.toInt(), months)
        }

        else -> {
            val years = minutes / (MINUTES_IN_DAY * 365)
            pluralStringResource(R.plurals.relative_years, years.toInt(), years)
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
    val preparedContent = remember(comment.body) {
        comment.body.convertHtmlImagesToMarkdown()
    }


    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = comment.userAvatar,
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = comment.userLogin ?: stringResource(R.string.issue_author_unknown),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Markdown(
            content = preparedContent,
            imageTransformer = Coil3ImageTransformerImpl
        )
    }
}

@Composable
private fun IssueDropdownMenu(
    enabled: Boolean,
    onOpenInBrowser: () -> Unit,
    onShare: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = !expanded }, enabled = enabled) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = stringResource(R.string.more_options)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.open_in_browser)) },
                onClick = {
                    expanded = false
                    onOpenInBrowser()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.share)) },
                onClick = {
                    expanded = false
                    onShare()
                }
            )
        }
    }
}

private val imgTagRegex = Regex(
    pattern = """<img\b[^>]*?\bsrc\s*=\s*["']([^"']+)["'][^>]*?/?>""",
    options = setOf(RegexOption.IGNORE_CASE)
)

fun String.convertHtmlImagesToMarkdown(): String {
    return imgTagRegex.replace(this) { matchResult ->
        val imageUrl = matchResult.groupValues[1]
        "\n\n![]($imageUrl)\n\n"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IssueTopBar(
    state: UIState,
    onBack: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val issue = (state as? UIState.Success)?.issue

    TopAppBar(
        title = {
            Text(
                text = issue?.number?.let { stringResource(R.string.issue_number, it) }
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
        actions = {
            IssueDropdownMenu(
                enabled = !issue?.htmlUrl.isNullOrBlank(),
                onOpenInBrowser = onOpenInBrowser,
                onShare = onShare
            )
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
    userAvatar = "https://google.com",
    userId = 14L,
    body = "Нужно вынести список issues на отдельный таб и показывать счётчики " +
            "открытых и закрытых issue в заголовке.",
    labels = listOf(
        Label(id = 1L, name = "ui", color = 0xFF1D76DB, description = null),
        Label(id = 2L, name = "issues", color = 0xFF0E8A16, description = null)
    ),
    createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000),
    updatedAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 2L * 60 * 60 * 1000),
    closedAt = null,
    commentsCount = 2,
    htmlUrl = "https://github.com/mks14/Devlook/issues/24"
)

@OptIn(ExperimentalTime::class)
private val previewClosedIssue = previewIssue.copy(
    id = 102L,
    state = Issue.State.Closed,
    stateReason = Issue.StateReason.NotPlanned,
    number = 18,
    title = "Добавить фильтр по меткам в списке issues",
    createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 40L * 24 * 60 * 60 * 1000),
    updatedAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 35L * 24 * 60 * 60 * 1000),
    closedAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000),
    commentsCount = 0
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
private fun IssueScreenClosedPreview() {
    DevlookTheme {
        IssueScreen(
            state = UIState.Success("mks14", "Devlook", previewClosedIssue),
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
