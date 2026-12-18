package ru.mks14.devlook.ui.screen.repo

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ForkRight
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.ui.component.ActionsDropdownMenu
import ru.mks14.devlook.ui.component.ErrorState
import ru.mks14.devlook.ui.navigation.RepoRoute
import ru.mks14.devlook.ui.theme.DevlookTheme
import ru.mks14.devlook.ui.util.previewPagingItems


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
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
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

                is UIState.Error -> ErrorState(error = state.error, onRetry = onRetry)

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
private fun TopApp(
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
            ActionsDropdownMenu(
                enabled = !repo?.htmlUrl.isNullOrBlank(),
                onOpenInBrowser = onOpenInBrowser,
                onShare = onShare
            )
        },
        modifier = modifier
    )
}

@PreviewLightDark
@Composable
private fun RepoScreenPreview(
    @PreviewParameter(RepoScreenPreviewParameterProvider::class)
    params: RepoScreenPreviewParameterProvider.Params
) {
    DevlookTheme {
        RepoScreen(
            state = params.state,
            issues = previewPagingItems(params.issues)
        )
    }
}