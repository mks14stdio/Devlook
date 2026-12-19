package ru.mks14.devlook.ui.screen.issue

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.ui.component.ActionsDropdownMenu
import ru.mks14.devlook.ui.component.ErrorState
import ru.mks14.devlook.ui.component.toUserMessage
import ru.mks14.devlook.ui.navigation.IssueRoute
import ru.mks14.devlook.ui.theme.DevlookTheme
import ru.mks14.devlook.ui.util.previewPagingItems


fun EntryProviderScope<NavKey>.issueScreen(onBack: () -> Unit) {
    entry<IssueRoute> { issueRoute ->
        val viewModel: IssueViewModel = koinViewModel {
            parametersOf(issueRoute.owner, issueRoute.repoName, issueRoute.issueNumber)
        }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
        val editorState by viewModel.editorState.collectAsStateWithLifecycle()
        val addedComments by viewModel.addedComments.collectAsStateWithLifecycle()
        val updatedComments by viewModel.updatedComments.collectAsStateWithLifecycle()
        val deletedCommentIds by viewModel.deletedCommentIds.collectAsStateWithLifecycle()
        val pendingDelete by viewModel.pendingDelete.collectAsStateWithLifecycle()
        val isDeleting by viewModel.isDeleting.collectAsStateWithLifecycle()
        val deleteEvent by viewModel.deleteEvent.collectAsStateWithLifecycle()
        val comments = viewModel.comments.collectAsLazyPagingItems()

        IssueScreen(
            state = state,
            comments = comments,
            editorState = editorState,
            addedComments = addedComments,
            updatedComments = updatedComments,
            deletedCommentIds = deletedCommentIds,
            pendingDelete = pendingDelete,
            isDeleting = isDeleting,
            deleteEvent = deleteEvent,
            isRefreshing = isRefreshing,
            onRefresh = {
                viewModel.refresh()
                comments.refresh()
            },
            onBack = onBack,
            onRetry = viewModel::retry,
            onNewComment = viewModel::openNewComment,
            onEditComment = viewModel::openEditComment,
            onDeleteComment = viewModel::requestDeleteComment,
            onCancelDeleteComment = viewModel::cancelDeleteComment,
            onConfirmDeleteComment = viewModel::confirmDeleteComment,
            onDeleteEventConsumed = viewModel::consumeDeleteEvent,
            onCommentBodyChange = viewModel::updateCommentDraft,
            onEditorTabSelect = viewModel::selectEditorTab,
            onEditorSubmit = viewModel::submitComment,
            onEditorDismiss = viewModel::dismissEditor
        )
    }
}


@Composable
internal fun IssueScreen(
    state: UIState,
    comments: LazyPagingItems<IssueComment>,
    modifier: Modifier = Modifier,
    editorState: CommentEditorState? = null,
    addedComments: List<IssueComment> = emptyList(),
    updatedComments: Map<Long, IssueComment> = emptyMap(),
    deletedCommentIds: Set<Long> = emptySet(),
    pendingDelete: IssueComment? = null,
    isDeleting: Boolean = false,
    deleteEvent: CommentDeleteEvent? = null,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {},
    onNewComment: () -> Unit = {},
    onEditComment: (IssueComment) -> Unit = {},
    onDeleteComment: (IssueComment) -> Unit = {},
    onCancelDeleteComment: () -> Unit = {},
    onConfirmDeleteComment: () -> Unit = {},
    onDeleteEventConsumed: () -> Unit = {},
    onCommentBodyChange: (String) -> Unit = {},
    onEditorTabSelect: (CommentEditorTab) -> Unit = {},
    onEditorSubmit: () -> Unit = {},
    onEditorDismiss: () -> Unit = {},
) {
    if (editorState != null) {
        IssueCommentEditor(
            commentEditorState = editorState,
            onBodyChange = onCommentBodyChange,
            onTabSelect = onEditorTabSelect,
            onSubmit = onEditorSubmit,
            onCancel = onEditorDismiss,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val issue = (state as? UIState.Success)?.issue
    val shareTitle = issue?.let { "#${it.number} ${it.title}" }.orEmpty()
    val url = issue?.htmlUrl.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.comment_deleted)
    val deleteEventMessage = when (val event = deleteEvent) {
        null -> null
        CommentDeleteEvent.Deleted -> deletedMessage
        is CommentDeleteEvent.Error -> event.error.toUserMessage()
    }

    LaunchedEffect(deleteEvent) {
        deleteEventMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onDeleteEventConsumed()
        }
    }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = onCancelDeleteComment,
            title = { Text(stringResource(R.string.comment_delete_title)) },
            text = { Text(stringResource(R.string.comment_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDeleteComment,
                    enabled = !isDeleting
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.comment_delete_confirm),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelDeleteComment,
                    enabled = !isDeleting
                ) {
                    Text(stringResource(R.string.bt_cancel))
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            IssueTopBar(state = state, onBack = onBack, onOpenInBrowser = {
                if (url.isNotBlank()) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                }
            }, onShare = {
                if (url.isNotBlank()) {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "$shareTitle\n$url".trim())
                    }
                    context.startActivity(Intent.createChooser(intent, shareTitle))
                }
            })
        }, modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (state) {
                UIState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                is UIState.Error -> ErrorState(error = state.error, onRetry = onRetry)

                is UIState.Success -> IssueContent(
                    userLogin = state.ownerLogin,
                    repoName = state.repoName,
                    issue = state.issue,
                    comments = comments,
                    addedComments = addedComments,
                    updatedComments = updatedComments,
                    deletedCommentIds = deletedCommentIds,
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    onNewComment = onNewComment,
                    onEditComment = onEditComment,
                    onDeleteComment = onDeleteComment
                )
            }
        }
    }
}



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
            Text(text = issue?.number?.let { stringResource(R.string.issue_number, it) }
                ?: stringResource(R.string.tab_issues),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = stringResource(R.string.bt_back)
                )
            }
        }, actions = {
            ActionsDropdownMenu(
                enabled = !issue?.htmlUrl.isNullOrBlank(),
                onOpenInBrowser = onOpenInBrowser,
                onShare = onShare
            )
        }, modifier = modifier
    )
}

@PreviewLightDark
@Composable
private fun IssueScreenPreview(
    @PreviewParameter(IssueScreenPreviewParameterProvider::class)
    params: IssueScreenPreviewParameterProvider.Params
) {
    DevlookTheme {
        IssueScreen(
            state = params.state,
            comments = previewPagingItems(params.comments)
        )
    }
}