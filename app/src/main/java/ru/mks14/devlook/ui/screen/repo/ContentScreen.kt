package ru.mks14.devlook.ui.screen.repo

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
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
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.ui.navigation.ContentRoute
import ru.mks14.devlook.ui.theme.DevlookTheme

fun EntryProviderScope<NavKey>.contentScreen(
    onBack: () -> Unit,
    onContent: (ContentRoute, Content) -> Unit
) {
    entry<ContentRoute> { contentRoute ->
        val viewModel: ContentViewModel = koinViewModel {
            parametersOf(
                contentRoute.owner,
                contentRoute.repoName,
                contentRoute.sha,
                contentRoute.isFile
            )
        }
        val state by viewModel.state.collectAsStateWithLifecycle()

        ContentScreen(
            state = state,
            path = contentRoute.path,
            onBack = onBack,
            onContentClick = { content -> onContent(contentRoute, content) },
            onRetry = viewModel::retry
        )
    }
}

@Composable
private fun ContentScreen(
    state: ContentUIState,
    path: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onContentClick: (Content) -> Unit = {},
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = { ContentTopAppBar(path = path, onBack = onBack) },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (state) {
                ContentUIState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                ContentUIState.Error -> ErrorState(onRetry = onRetry)

                ContentUIState.NotViewable -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.content_not_viewable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                is ContentUIState.Success -> ContentList(
                    files = state.tree.files,
                    onContentClick = onContentClick
                )

                is ContentUIState.SuccessBlob -> {
                    val horizontalScrollState = rememberScrollState()

                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .horizontalScroll(horizontalScrollState)
                        ) {
                            itemsIndexed(
                                items = state.data,
                                key = { index, _ -> index }
                            ) { index, line ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        modifier = Modifier
                                            .widthIn(min = 40.dp)
                                            .padding(end = 12.dp),
                                        textAlign = TextAlign.End,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = line,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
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
private fun ContentTopAppBar(
    path: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = path,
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

private val previewContentTree = Content.Tree(
    sha = "8f3c2a1b9d4e5f6a7b8c9d0e1f2a3b4c5d6e7f80",
    files = listOf(
        Content.SubDir(sha = "1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b", name = "main"),
        Content.SubDir(sha = "2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c", name = "test"),
        Content.Blob(sha = "3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d", name = "build.gradle.kts"),
        Content.Blob(sha = "4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e", name = "README.md")
    )
)

@PreviewLightDark
@Composable
private fun ContentScreenPreview() {
    DevlookTheme {
        ContentScreen(
            state = ContentUIState.Success(previewContentTree),
            path = "app/src"
        )
    }
}

@PreviewLightDark
@Composable
private fun ContentFilePreview() {
    DevlookTheme {
        ContentScreen(
            state = ContentUIState.NotViewable,
            path = "app/src/main/AndroidManifest.xml"
        )
    }
}
