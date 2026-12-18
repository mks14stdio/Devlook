package ru.mks14.devlook.ui.screen.issue

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.m3.Markdown
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.ui.component.toUserMessage
import ru.mks14.devlook.ui.theme.DevlookTheme
import ru.mks14.devlook.ui.util.convertHtmlImagesToMarkdown

const val MAX_COMMENT_LENGTH = 65_536

sealed interface CommentEditorTab {
    object Editor : CommentEditorTab
    object Preview : CommentEditorTab
}

sealed interface CommentEditorMode {
    data object Create : CommentEditorMode
    data class Edit(val commentId: Long) : CommentEditorMode
}

data class CommentEditorState(
    val mode: CommentEditorMode,
    val originalBody: String = "",
    val body: String = "",
    val selectedTab: CommentEditorTab = CommentEditorTab.Editor,
    val isSubmitting: Boolean = false,
    val error: ApiException? = null,
) {
    val isDirty: Boolean get() = body != originalBody
    val canSubmit: Boolean
        get() = body.isNotBlank() && body.length <= MAX_COMMENT_LENGTH && !isSubmitting
}

@Composable
fun IssueCommentEditor(
    commentEditorState: CommentEditorState,
    onBodyChange: (String) -> Unit,
    onTabSelect: (CommentEditorTab) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    fun requestCancel() {
        if (commentEditorState.isSubmitting) return
        if (commentEditorState.isDirty) {
            showDiscardDialog = true
        } else {
            onCancel()
        }
    }

    BackHandler {
        requestCancel()
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.comment_discard_title)) },
            text = { Text(stringResource(R.string.comment_discard_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onCancel()
                    }
                ) {
                    Text(stringResource(R.string.comment_discard_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.bt_cancel))
                }
            }
        )
    }

    val isEdit = commentEditorState.mode is CommentEditorMode.Edit

    Scaffold(
        modifier = modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.comment_edit_title else R.string.comment_new_title
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { requestCancel() },
                        enabled = !commentEditorState.isSubmitting
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.bt_close)
                        )
                    }
                },
                actions = {
                    if (commentEditorState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        TextButton(
                            onClick = onSubmit,
                            enabled = commentEditorState.canSubmit
                        ) {
                            Text(
                                stringResource(
                                    if (isEdit) R.string.comment_save else R.string.comment_send
                                )
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                PrimaryTabRow(
                    selectedTabIndex = if (commentEditorState.selectedTab == CommentEditorTab.Editor) {
                        0
                    } else {
                        1
                    }
                ) {
                    Tab(
                        selected = commentEditorState.selectedTab == CommentEditorTab.Editor,
                        onClick = { onTabSelect(CommentEditorTab.Editor) },
                        enabled = !commentEditorState.isSubmitting,
                        text = { Text(stringResource(R.string.comment_editor_tab)) }
                    )
                    Tab(
                        selected = commentEditorState.selectedTab == CommentEditorTab.Preview,
                        onClick = { onTabSelect(CommentEditorTab.Preview) },
                        enabled = !commentEditorState.isSubmitting,
                        text = { Text(stringResource(R.string.comment_preview_tab)) }
                    )
                }

                commentEditorState.error?.let { error ->
                    Text(
                        text = error.toUserMessage(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (commentEditorState.selectedTab) {
                        CommentEditorTab.Editor -> OutlinedTextField(
                            value = commentEditorState.body,
                            onValueChange = onBodyChange,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            enabled = !commentEditorState.isSubmitting,
                            placeholder = { Text(stringResource(R.string.comment_placeholder)) },
                            textStyle = MaterialTheme.typography.bodyMedium
                        )

                        CommentEditorTab.Preview -> CommentPreview(
                            body = commentEditorState.body
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
                ) {
                    if (commentEditorState.body.length > MAX_COMMENT_LENGTH) {
                        Text(
                            text = stringResource(
                                R.string.comment_too_long,
                                MAX_COMMENT_LENGTH
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = stringResource(
                                R.string.comment_char_count,
                                commentEditorState.body.length,
                                MAX_COMMENT_LENGTH
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentPreview(
    body: String,
    modifier: Modifier = Modifier
) {
    val preparedContent = remember(body) {
        body.convertHtmlImagesToMarkdown()
    }

    if (preparedContent.isBlank()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.comment_preview_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Markdown(
                content = preparedContent,
                imageTransformer = Coil3ImageTransformerImpl
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IssueCommentEditorPreview(
    @PreviewParameter(IssueCommentEditorPreviewParameterProvider::class)
    state: CommentEditorState
) {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            IssueCommentEditor(
                commentEditorState = state,
                onBodyChange = {},
                onTabSelect = {},
                onSubmit = {},
                onCancel = {}
            )
        }
    }
}
