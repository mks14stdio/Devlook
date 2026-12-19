package ru.mks14.devlook.ui.screen.issue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mikepenz.markdown.coil3.Coil3ImageTransformerImpl
import com.mikepenz.markdown.m3.Markdown
import ru.mks14.devlook.R
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.ui.component.IssueStateChip
import ru.mks14.devlook.ui.component.LabelChip
import ru.mks14.devlook.ui.util.convertHtmlImagesToMarkdown
import ru.mks14.devlook.ui.util.linkifyGitHubIssues
import ru.mks14.devlook.ui.util.relativeTime
import kotlin.time.ExperimentalTime

@Composable
internal fun IssueHeader(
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            issue.userAvatar?.let { avatar ->
                AsyncImage(
                    model = avatar,
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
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
            val issueBody = remember(issue.body, userLogin, repoName) {
                body.convertHtmlImagesToMarkdown().linkifyGitHubIssues(userLogin, repoName)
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
            Issue.StateReason.Duplicate ->  stringResource(
                R.string.issue_closed_ago_reason,
                time,
                stringResource(R.string.issue_closed_duplicate)
            )
            Issue.StateReason.Reopened ->  stringResource(
                R.string.issue_closed_ago_reason,
                time,
                stringResource(R.string.issue_closed_reopened)
            )
        }
    }

    Text(
        text = listOfNotNull(created, updated, closed).joinToString(" · "),
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
