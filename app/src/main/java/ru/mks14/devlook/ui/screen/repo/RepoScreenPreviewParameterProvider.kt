package ru.mks14.devlook.ui.screen.repo

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ru.mks14.devlook.domain.model.ApiException
import ru.mks14.devlook.domain.model.Branch
import ru.mks14.devlook.domain.model.Commit
import ru.mks14.devlook.domain.model.Content
import ru.mks14.devlook.domain.model.Issue
import ru.mks14.devlook.domain.model.IssueCounts
import ru.mks14.devlook.domain.model.Label
import ru.mks14.devlook.domain.model.Repo
import ru.mks14.devlook.domain.model.Resource
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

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

class RepoScreenPreviewParameterProvider :
    PreviewParameterProvider<RepoScreenPreviewParameterProvider.Params> {

    override val values: Sequence<Params> = sequenceOf(
        Params(
            state = UIState.Success(
                repo = previewRepo,
                reposBranches = previewBranches,
                branch = previewBranches.first(),
                tree = previewTree,
                commit = previewCommit
            ),
            issues = previewIssuesList
        ),
        Params(
            state = UIState.Error(ApiException.NotFound(Resource.Repo)),
            issues = emptyList()
        )
    )

    data class Params(
        val state: UIState,
        val issues: List<Issue>
    )
}

class IssuesTabPreviewParameterProvider :
    PreviewParameterProvider<IssuesTabPreviewParameterProvider.Params> {

    override val values: Sequence<Params> = sequenceOf(
        Params(
            issues = previewIssuesList,
            issueCounts = IssueCounts(openCount = 2, closedCount = 1)
        ),
        Params(
            issues = emptyList(),
            issueCounts = IssueCounts(openCount = 0, closedCount = 0)
        )
    )

    data class Params(
        val issues: List<Issue>,
        val issueCounts: IssueCounts?
    )
}

class IssueItemPreviewParameterProvider : PreviewParameterProvider<Issue> {
    override val values: Sequence<Issue> = previewIssuesList.asSequence()
}
