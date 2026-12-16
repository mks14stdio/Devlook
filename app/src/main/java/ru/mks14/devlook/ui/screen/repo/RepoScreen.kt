package ru.mks14.devlook.ui.screen.repo

import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ForkRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.model.Commit
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.Label
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.ui.component.ErrorState
import ru.mks14.devlook.ui.component.IssueStateChip
import ru.mks14.devlook.ui.component.LabelChip
import ru.mks14.devlook.ui.navigation.RepoRoute
import ru.mks14.devlook.ui.theme.DevlookTheme
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


fun EntryProviderScope<NavKey>.repoScreen(
    onBack: () -> Unit,
    onContent: (RepoRoute, Content) -> Unit,
    onIssue: (RepoRoute, Issue) -> Unit
) {
    entry<RepoRoute> { repoRoute ->
        val viewModel: RepoViewModel = koinViewModel {
            parametersOf(repoRoute.owner, repoRoute.repoName)
        }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val issueCounts by viewModel.issueCounts.collectAsStateWithLifecycle()
        RepoScreen(
            state = state,
            issues = viewModel.issues.collectAsLazyPagingItems(),
            issueCounts = issueCounts,
            onBack = onBack,
            onBranchSelect = viewModel::selectBranch,
            onContentClick = { content -> onContent(repoRoute, content) },
            onIssueClick = { issue -> onIssue(repoRoute, issue) },
            onRetry = viewModel::retry,
            onLoadIssueCounts = viewModel::loadIssueCounts
        )
    }

}

@Composable
private fun RepoScreen(
    state: UIState,
    issues: LazyPagingItems<Issue>,
    modifier: Modifier = Modifier,
    issueCounts: IssueCounts? = null,
    onBack: () -> Unit = {},
    onBranchSelect: (Branch) -> Unit = {},
    onContentClick: (Content) -> Unit = {},
    onIssueClick: (Issue) -> Unit = {},
    onRetry: () -> Unit = {},
    onLoadIssueCounts: () -> Unit = {}
) {
    val context = LocalContext.current
    val repo = (state as? UIState.Success)?.repo
    val url = repo?.htmlUrl.orEmpty()
    val shareTitle = repo?.name.orEmpty()

    Scaffold(
        topBar = {
            TopApp(
                repo = repo,
                onBack = onBack,
                onOpenInBrowser = {
                    if (url.isNotBlank()) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }
                },
                onShare = {
                    if (url.isNotBlank()) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$shareTitle\n$url")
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

                is UIState.Success -> {
                    RepoContent(
                        state = state,
                        issues = issues,
                        issueCounts = issueCounts,
                        onBranchSelect = onBranchSelect,
                        onContentClick = onContentClick,
                        onIssueClick = onIssueClick,
                        onLoadIssueCounts = onLoadIssueCounts
                    )
                }
            }
        }
    }
}

enum class RepoTab(@StringRes val titleRes: Int) {
    Code(R.string.tab_code),
    Issues(R.string.tab_issues)
}

@Composable
private fun RepoContent(
    state: UIState.Success,
    issues: LazyPagingItems<Issue>,
    issueCounts: IssueCounts?,
    onBranchSelect: (Branch) -> Unit,
    onContentClick: (Content) -> Unit,
    onIssueClick: (Issue) -> Unit,
    onLoadIssueCounts: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(RepoTab.Code) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == RepoTab.Issues) onLoadIssueCounts()
    }

    Column(modifier = modifier.fillMaxSize()) {
        RepoInfo(
            repo = state.repo,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
        )

        PrimaryTabRow(
            selectedTabIndex = selectedTab.ordinal,
            modifier = Modifier.fillMaxWidth()
        ) {
            RepoTab.entries.forEach { tab ->
                Tab(
                    selected = tab == selectedTab,
                    onClick = { selectedTab = tab },
                    text = { Text(stringResource(tab.titleRes)) }
                )
            }
        }

        when (selectedTab) {
            RepoTab.Code -> CodeTab(
                state = state,
                onBranchSelect = onBranchSelect,
                onContentClick = onContentClick,
                modifier = Modifier.weight(1f)
            )

            RepoTab.Issues -> IssuesTab(
                issues = issues,
                issueCounts = issueCounts,
                onIssueClick = onIssueClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CodeTab(
    state: UIState.Success,
    onBranchSelect: (Branch) -> Unit,
    onContentClick: (Content) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        BranchBar(
            branches = state.reposBranches,
            selectedBranch = state.branch,
            onBranchSelect = onBranchSelect,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        CommitHeader(commit = state.commit)

        ContentList(
            files = state.tree.files,
            onContentClick = onContentClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun IssuesTab(
    issues: LazyPagingItems<Issue>,
    issueCounts: IssueCounts?,
    modifier: Modifier = Modifier,
    onIssueClick: (Issue) -> Unit = {}
) {
    val refresh = issues.loadState.refresh

    val countsText = issueCounts?.let { counts ->
        val open = pluralStringResource(
            R.plurals.issues_open_count,
            counts.openCount,
            counts.openCount
        )
        val closed = pluralStringResource(
            R.plurals.issues_closed_count,
            counts.closedCount,
            counts.closedCount
        )
        "$open · $closed"
    }

    when {
        refresh is LoadState.Loading && issues.itemCount == 0 -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        refresh is LoadState.Error && issues.itemCount == 0 -> {
            ErrorState(
                onRetry = issues::retry,
                modifier = modifier
            )
        }

        issues.itemCount == 0 -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.issues_empty),
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stickyHeader {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.tab_issues),
                            style = MaterialTheme.typography.titleLarge
                        )

                        countsText?.let { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(
                    count = issues.itemCount,
                    key = { index -> issues.peek(index)?.id ?: index }
                ) { index ->
                    issues[index]?.let { issue ->
                        IssueItem(issue = issue, onClick = onIssueClick)
                    }
                }

                when (issues.loadState.append) {
                    is LoadState.Loading -> item(key = "append_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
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
                            TextButton(onClick = issues::retry) {
                                Text(stringResource(R.string.bt_retry))
                            }
                        }
                    }

                    is LoadState.NotLoading -> Unit
                }
            }
        }
    }
}

@Composable
private fun IssueItem(
    issue: Issue,
    modifier: Modifier = Modifier,
    onClick: (Issue) -> Unit = {}
) {
    Box(
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp)
        ).clickable(onClick = { onClick(issue) })
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = issue.state.image(),
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = null
                )
                Text(
                    text = issue.title,
                    modifier = Modifier.weight(1.0f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    contentDescription = null
                )
            }

            Text(
                text = "#${issue.number} · ${issue.userLogin}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IssueStateChip(state = issue.state)

                Row(
                    modifier = Modifier.weight(1.0f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        modifier = Modifier.size(13.dp),
                        imageVector = Icons.AutoMirrored.Filled.Comment,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${issue.commentsCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
}

private fun Issue.State.image() = when (this) {
    Issue.State.Unknown -> Icons.Default.QuestionMark
    Issue.State.Open -> Icons.Outlined.Circle
    Issue.State.Closed -> Icons.Default.RemoveCircleOutline
}

@Composable
private fun RepoInfo(
    repo: Repo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repo.description?.let {
            Text(
                text = it,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repo.language?.let { language ->
                Text(
                    text = language,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatItem(
                icon = Icons.Default.StarBorder,
                text = repo.starsCount.toString()
            )
            StatItem(
                icon = Icons.Default.ForkRight,
                text = repo.forksCount.toString()
            )
        }
    }
}

@Composable
private fun BranchBar(
    branches: List<Branch>,
    selectedBranch: Branch,
    onBranchSelect: (Branch) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BranchSelector(
            branches = branches,
            selectedBranch = selectedBranch,
            onBranchSelect = onBranchSelect,
            modifier = Modifier.weight(2f)
        )
        Text(
            text = pluralStringResource(
                R.plurals.branches_count,
                branches.size,
                branches.size
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BranchSelector(
    branches: List<Branch>,
    selectedBranch: Branch,
    onBranchSelect: (Branch) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedBranch.name,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(stringResource(R.string.branch)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            branches.forEach { branch ->
                DropdownMenuItem(
                    text = { Text(branch.name) },
                    onClick = {
                        expanded = false
                        onBranchSelect(branch)
                    }
                )
            }
        }
    }
}

@Composable
private fun CommitHeader(
    commit: Commit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = commit.authorName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = commit.message,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = commit.shortSha,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RepoDropdownMenu(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopApp(
    modifier: Modifier = Modifier,
    repo: Repo? = null,
    onBack: () -> Unit = {},
    onOpenInBrowser: () -> Unit = {},
    onShare: () -> Unit = {}
) {
    MediumTopAppBar(
        title = {
            repo?.let { repo ->
                Column {
                    Text(
                        text = repo.name,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = repo.ownerLogin,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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
            RepoDropdownMenu(
                enabled = !repo?.htmlUrl.isNullOrBlank(),
                onOpenInBrowser = onOpenInBrowser,
                onShare = onShare
            )
        },
        modifier = modifier
    )
}


private const val PREVIEW_SHA = "8f3c2a1b9d4e5f6a7b8c9d0e1f2a3b4c5d6e7f80"

private val previewRepo = Repo(
    id = 1L,
    name = "devlook",
    description = "GitHub-клиент для просмотра репозиториев, веток и коммитов",
    isFork = false,
    isPrivate = false,
    ownerId = 14L,
    ownerLogin = "mks14",
    defaultBranch = "main",
    starsCount = 128L,
    language = "Kotlin",
    forksCount = 12L,
    htmlUrl = "https://github.com/mks14/Devlook"
)

private val previewBranches = listOf(
    Branch(name = "main", commitSha = PREVIEW_SHA),
    Branch(name = "feature/repo-screen", commitSha = "1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b")
)

private val previewCommit = Commit(
    authorName = "mks14",
    sha = PREVIEW_SHA,
    message = "Дополнил домен",
    treeSha = PREVIEW_SHA,
    shortSha = "8f3c2a1"
)

private val previewTree = Content.Tree(
    sha = PREVIEW_SHA,
    files = listOf(
        Content.SubDir(sha = PREVIEW_SHA, name = "app"),
        Content.SubDir(sha = PREVIEW_SHA, name = "gradle"),
        Content.Blob(sha = PREVIEW_SHA, name = "build.gradle.kts"),
        Content.Blob(sha = PREVIEW_SHA, name = "settings.gradle.kts"),
        Content.Blob(sha = PREVIEW_SHA, name = "README.md")
    )
)

@PreviewLightDark
@Composable
private fun RepoScreenPreview() {
    DevlookTheme {
        RepoScreen(
            state = UIState.Success(
                repo = previewRepo,
                reposBranches = previewBranches,
                branch = previewBranches.first(),
                tree = previewTree,
                commit = previewCommit
            ),
            issues = previewIssues()
        )
    }
}

@PreviewLightDark
@Composable
private fun RepoScreenFailPreview() {
    DevlookTheme {
        RepoScreen(
            state = UIState.Error,
            issues = previewIssues()
        )
    }
}

@Composable
private fun previewIssues(issues: List<Issue> = emptyList()): LazyPagingItems<Issue> {
    val flow = remember(issues) { flowOf(PagingData.from(issues)) }
    return flow.collectAsLazyPagingItems()
}

@OptIn(ExperimentalTime::class)
private val previewIssuesList = listOf(
    Issue(
        id = 101L,
        state = Issue.State.Open,
        number = 24,
        title = "Показать issues в отдельной вкладке",
        userLogin = "mks14",
        userAvatar = null,
        userId = 14L,
        body = null,
        labels = listOf(
            Label(id = 1L, name = "ui", color = 0xFF1D76DB, description = null),
            Label(id = 2L, name = "issues", color = 0xFF0E8A16, description = null),
            Label(id = 3L, name = "enhancement", color = 0xFFFBCA04, description = null)
        ),
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
        closedAt = null,
        commentsCount = 3,
        htmlUrl = "https://github.com/mks14/Devlook/issues/24"
    ),
    Issue(
        id = 102L,
        state = Issue.State.Open,
        number = 25,
        title = "Фильтровать pull request'ы из списка issues и не показывать их как обычные issue",
        userLogin = "octocat",
        userAvatar = null,
        userId = 583231L,
        body = null,
        labels = listOf(
            Label(id = 4L, name = "bug", color = 0xFFD73A4A, description = null)
        ),
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
        closedAt = null,
        commentsCount = 0,
        htmlUrl = "https://github.com/mks14/Devlook/issues/25"
    ),
    Issue(
        id = 103L,
        state = Issue.State.Closed,
        number = 18,
        title = "Пагинация списка репозиториев",
        userLogin = "mks14",
        userAvatar = null,
        userId = 14L,
        body = null,
        labels = emptyList(),
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
        closedAt = Instant.fromEpochMilliseconds(0),
        commentsCount = 7,
        htmlUrl = "https://github.com/mks14/Devlook/issues/18"
    )
)

@PreviewLightDark
@Composable
private fun IssuesTabPreview() {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            IssuesTab(
                issues = previewIssues(previewIssuesList),
                issueCounts = IssueCounts(openCount = 2, closedCount = 1),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IssuesTabEmptyPreview() {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            IssuesTab(
                issues = previewIssues(),
                issueCounts = IssueCounts(openCount = 0, closedCount = 0),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IssueItemPreview() {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column {
                previewIssuesList.forEach { issue ->
                    IssueItem(issue = issue)
                }
            }
        }
    }
}