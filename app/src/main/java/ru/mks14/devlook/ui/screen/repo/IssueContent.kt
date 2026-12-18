package ru.mks14.devlook.ui.screen.repo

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
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.toApiException
import ru.mks14.devlook.ui.component.ErrorState
import ru.mks14.devlook.ui.component.IssueStateChip
import ru.mks14.devlook.ui.component.LabelChip
import ru.mks14.devlook.ui.component.toUserMessage
import ru.mks14.devlook.ui.theme.DevlookTheme
import ru.mks14.devlook.ui.util.previewPagingItems

@Composable
internal fun IssuesTab(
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
                error = refresh.error.toApiException(),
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

                when (val append = issues.loadState.append) {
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
                        AppendError(
                            error = append.error.toApiException(),
                            onRetry = issues::retry
                        )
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
        modifier = modifier
            .border(
                1.dp,
                MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp)
            )
            .clickable(onClick = { onClick(issue) })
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
private fun AppendError(
    error: ApiException,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = error.toUserMessage(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.bt_retry))
        }
    }
}

@PreviewLightDark
@Composable
private fun IssuesTabPreview(
    @PreviewParameter(IssuesTabPreviewParameterProvider::class)
    params: IssuesTabPreviewParameterProvider.Params
) {
    DevlookTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            IssuesTab(
                issues = previewPagingItems(params.issues),
                issueCounts = params.issueCounts,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IssueItemPreview(
    @PreviewParameter(IssueItemPreviewParameterProvider::class)
    issue: Issue
) {
    DevlookTheme {
        Surface {
            IssueItem(issue = issue)
        }
    }
}