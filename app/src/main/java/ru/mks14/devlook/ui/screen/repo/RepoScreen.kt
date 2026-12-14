package ru.mks14.devlook.ui.screen.repo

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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.model.Commit
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.ui.navigation.RepoRoute
import ru.mks14.devlook.ui.theme.DevlookTheme



fun EntryProviderScope<NavKey>.repoScreen(
    onBack: () -> Unit,
    onContent: (RepoRoute, Content) -> Unit
) {
    entry<RepoRoute> { repoRoute ->
        val viewModel: RepoViewModel = koinViewModel {
            parametersOf(repoRoute.owner, repoRoute.repoName)
        }
        val state by viewModel.state.collectAsStateWithLifecycle()
        RepoScreen(
            state = state,
            onBack = onBack,
            onBranchSelect = viewModel::selectBranch,
            onContentClick = { content -> onContent(repoRoute, content) },
            onRetry = viewModel::retry
        )
    }

}

@Composable
private fun RepoScreen(
    state: UIState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onBranchSelect: (Branch) -> Unit = {},
    onContentClick: (Content) -> Unit = {},
    onRetry: () -> Unit = {}
) {

    Scaffold(
        topBar = {
            TopApp(repo = (state as? UIState.Success)?.repo, onBack = onBack)
        },
        modifier = modifier) {
        innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (state) {
                UIState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                UIState.Error -> Column(
                    modifier = Modifier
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
                is UIState.Success -> {
                    RepoContent(
                        state = state,
                        onBranchSelect = onBranchSelect,
                        onContentClick = onContentClick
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
    onBranchSelect: (Branch) -> Unit,
    onContentClick: (Content) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf(RepoTab.Code) }

    Column(modifier = modifier.fillMaxSize()) {
        RepoInfo(
            repo = state.repo,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)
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
            RepoTab.Issues -> IssuesPlaceholder(modifier = Modifier.weight(1f))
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
private fun IssuesPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.issues_placeholder),
            modifier = Modifier.padding(24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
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

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopApp(
    modifier: Modifier = Modifier,
    repo: Repo? = null,
    onBack: () -> Unit = {}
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
    forksCount = 12L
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
            )
        )
    }
}

@PreviewLightDark
@Composable
private fun RepoScreenFailPreview() {
    DevlookTheme {
        RepoScreen(
            state = UIState.Error
        )
    }
}