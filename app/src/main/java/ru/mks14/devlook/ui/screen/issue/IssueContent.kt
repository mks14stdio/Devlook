package ru.mks14.devlook.ui.screen.issue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import coil3.compose.AsyncImage
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.m3.Markdown
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.ui.component.toUserMessage
import ru.mks14.devlook.ui.util.convertHtmlImagesToMarkdown
import ru.mks14.devlook.ui.util.linkifyGitHubIssues

@Composable
internal fun IssueContent(
    userLogin: String,
    repoName: String,
    issue: Issue,
    comments: LazyPagingItems<IssueComment>,
    modifier: Modifier = Modifier,
    addedComments: List<IssueComment> = emptyList(),
    updatedComments: Map<Long, IssueComment> = emptyMap(),
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onNewComment: () -> Unit = {},
    onEditComment: (IssueComment) -> Unit = {}
) {
    val addedCommentIds = remember(addedComments) {
        addedComments.mapTo(HashSet()) { it.id }
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.comments_count,
                            issue.commentsCount,
                            issue.commentsCount
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onNewComment) {
                        Text(stringResource(R.string.comment_new_action))
                    }
                }
            }

            if (comments.itemCount == 0 && addedComments.isEmpty()) {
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
                    if (comment.id !in addedCommentIds) {
                        val displayedComment = updatedComments[comment.id] ?: comment
                        CommentItem(
                            comment = displayedComment,
                            owner = userLogin,
                            repo = repoName,
                            onEdit = { onEditComment(displayedComment) }
                        )
                    }
                }
            }

            items(
                items = addedComments,
                key = { "local_${it.id}" }
            ) { comment ->
                val displayedComment = updatedComments[comment.id] ?: comment
                CommentItem(
                    comment = displayedComment,
                    owner = userLogin,
                    repo = repoName,
                    onEdit = { onEditComment(displayedComment) }
                )
            }

            when (val append = comments.loadState.append) {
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
                            text = append.error.toApiException().toUserMessage(),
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
                    text = refresh.error.toApiException().toUserMessage(),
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
    owner: String,
    repo: String,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null
) {
    val preparedContent = remember(comment.body, owner, repo) {
        comment.body.convertHtmlImagesToMarkdown().linkifyGitHubIssues(owner, repo)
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
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = comment.userLogin ?: stringResource(R.string.issue_author_unknown),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            if (onEdit != null) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.comment_edit),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Markdown(
            content = preparedContent,
            imageTransformer = Coil3ImageTransformerImpl
        )
    }
}

