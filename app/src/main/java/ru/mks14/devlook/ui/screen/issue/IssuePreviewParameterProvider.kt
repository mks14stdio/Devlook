package ru.mks14.devlook.ui.screen.issue

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueComment
import ru.mks14.devlook.domain.model.Label
import ru.mks14.devlook.domain.model.Resource
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
private val previewIssue = Issue(
    id = 101L,
    state = Issue.State.Open,
    number = 24,
    title = "Показать issues в отдельной вкладке",
    userLogin = "mks14",
    userAvatar = null,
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

class IssueScreenPreviewParameterProvider :
    PreviewParameterProvider<IssueScreenPreviewParameterProvider.Params> {

    override val values: Sequence<Params> = sequenceOf(
        Params(
            state = UIState.Success("mks14", "Devlook", previewIssue),
            comments = previewComments
        ),
        Params(
            state = UIState.Success("mks14", "Devlook", previewIssue),
            comments = emptyList()
        ),
        Params(
            state = UIState.Success("mks14", "Devlook", previewClosedIssue),
            comments = emptyList()
        ),
        Params(
            state = UIState.Error(ApiException.NotFound(Resource.Issue)),
            comments = emptyList()
        )
    )

    data class Params(
        val state: UIState,
        val comments: List<IssueComment>
    )
}
